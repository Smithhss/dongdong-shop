# 第十阶段：Redis 与短信验证码流程

> 目标：彻底搞懂 Redis 是什么、为什么用、验证码的完整存取流程

---

## 1. Redis 是什么？用大白话解释

```
MySQL（硬盘数据库）：
  数据永久保存在硬盘上
  读写速度：毫秒级（较慢）
  适合：用户信息、商品数据等需要永久存储的数据

Redis（内存数据库）：
  数据存在内存（RAM）里
  读写速度：微秒级（极快，比MySQL快100倍以上）
  支持：设置过期时间（TTL）
  适合：临时数据、缓存、验证码、Session等
```

**类比：**
```
MySQL = 抽屉柜（永久存放文件）
Redis = 便利贴（临时记事，5分钟后自动消失）
```

---

## 2. 项目里 Redis 用在哪里？

```
shop-sms-service（短信服务）：
  存验证码 → key = "register:手机号"
             value = "123456:时间戳"
             TTL = 5分钟（5分钟后自动过期）

shop-user-service（用户服务）：
  读验证码 → 从 Redis 取出，比对用户输入
  注册成功 → 删除 Redis 里的验证码（避免重复使用）
```

---

## 3. 验证码 Key 的设计

### Key 格式

```java
// AppConstants.java
String REGISTER_KEY = "register:%s";
// %s 是占位符，使用时替换为手机号

// 使用：
String key = String.format(AppConstants.REGISTER_KEY, phone);
// 例：phone = "13800138000"
// key = "register:13800138000"
```

### 为什么这样设计 Key？

```
简单存法（不好）：
  key = "13800138000"    → 容易和其他业务的 key 冲突

加业务前缀（好）：
  key = "register:13800138000"   → 注册验证码
  key = "login:13800138000"      → 登录验证码（如果有）
  key = "findpwd:13800138000"    → 找回密码验证码

一眼就知道这个 key 是哪个业务的，不会冲突
```

### Value 格式

```
value = "验证码:时间戳"
例：  "638492:1716729600000"

为什么不只存验证码？
→ 需要判断"1分钟内是否重复发送"
→ 存时间戳就能计算距上次发送过了多久
→ 不需要额外存一个"发送时间"的 key
```

---

## 4. 发送验证码完整流程（SmsServiceImpl）

```java
@Override
public void phoneCode(String phone) {
    // ① key = "register:13800138000"
    String key = String.format(AppConstants.REGISTER_KEY, phone);
    
    // ② 从 Redis 读取旧验证码（如果有）
    Object o = redisTemplate.opsForValue().get(key);
    
    String code = "";
    
    if (o != null) {
        // ③ 之前发过，还没过期（5分钟TTL还在）
        String value = o.toString();           // "638492:1716729600000"
        String time = value.split(":")[1];     // "1716729600000"（发送时间戳）
        code = value.split(":")[0];            // "638492"（旧验证码）
        
        // ④ 判断是否超过1分钟
        long elapsed = System.currentTimeMillis() - Long.parseLong(time);
        if (elapsed < 60000) {  // 60000毫秒 = 1分钟
            // 1分钟内不允许重复发送
            throw new BusinessException(AppConstantsEnum.PHONE_CODE_REPEAT);
        }
        // 超过1分钟了，允许重新发（继续往下走）
    }
    
    // ⑤ 生成新的6位随机验证码
    code = VerifyCodeUtils.generateNumberCode();
    
    // ⑥ 模拟发短信（实际项目对接阿里云短信SDK）
    System.out.println("您的验证码为：" + code + "，请在五分钟内使用");
    
    // ⑦ 存入 Redis，TTL = 5分钟
    redisTemplate.opsForValue().set(
        key,                              // "register:13800138000"
        code + ":" + System.currentTimeMillis(), // "638492:1716729600000"
        5,                                // 过期时间
        TimeUnit.MINUTES                  // 时间单位：分钟
    );
}
```

### 流程图

```
用户点击"获取验证码"
        │
        │ POST /sms/sendCode {"phone":"13800138000"}
        │
        ▼
SmsServiceImpl.phoneCode()
        │
        │ key = "register:13800138000"
        │ Redis.get(key)
        │
        ├── Redis 有值（5分钟内发过）
        │       │
        │       │ 取出时间戳，计算距离发送过了多久
        │       │
        │       ├── 小于1分钟 → 抛异常：一分钟内不允许重复获取
        │       │
        │       └── 超过1分钟 → 允许重发，继续↓
        │
        └── Redis 无值（没发过，或5分钟已过期）→ 继续↓
                │
                ▼
        生成6位随机验证码
                │
                ▼
        发送短信（目前是打印到控制台）
                │
                ▼
        Redis.set("register:13800138000", "638492:时间戳", 5分钟)
                │
                ▼
        返回 Result.success()
        前端提示：验证码已发送
```

---

## 5. 用户注册流程（UserServiceImpl）

```java
@Override
public void register(UserRegisterDto userRegisterDto) {
    // ① 参数非空校验
    // （省略，见代码）
    
    // ② 两次密码是否一致
    if (!Objects.equals(password, repassword)) {
        throw new BusinessException("两次密码不一致");
    }
    
    // ③ 检查用户名/手机号是否已存在
    TbUser user = userMapper.queryByPhoneOrUsername(phone, username);
    if (user != null) {
        throw new BusinessException("用户已存在");
    }
    
    // ④ 从 Redis 取验证码（key = "register:手机号"）
    String key = String.format(AppConstants.REGISTER_KEY, phone);
    Object o = redisTemplate.opsForValue().get(key);
    
    if (o == null) {
        // Redis 里没有 → 验证码已过期（5分钟TTL到了）
        throw new BusinessException(AppConstantsEnum.PHONE_CODE_EMPTY);
    }
    
    // ⑤ 比对验证码
    String dbCode = o.toString().split(":")[0]; // 取出 "638492"
    if (!Objects.equals(code, dbCode)) {
        throw new BusinessException("验证码输入错误");
    }
    
    // ⑥ 密码加盐加密
    String salt = ShiroUtils.generateSalt(16);  // 生成16位随机盐
    String encryptedPassword = ShiroUtils.encryptPassword("md5", password, salt, 7);
    // MD5加密7次：MD5(MD5(MD5(MD5(MD5(MD5(MD5(密码+盐)))))))
    
    // ⑦ 保存用户
    TbUser tbUser = new TbUser();
    tbUser.setUsername(username);
    tbUser.setPassword(encryptedPassword);
    tbUser.setSalt(salt);
    tbUser.setPhone(phone);
    tbUser.setCreated(new Date());
    userMapper.insertSelective(tbUser);
    
    // ⑧ 删除 Redis 里的验证码（用过了，不能再用）
    redisTemplate.delete(key);
}
```

### 完整注册时序图

```
用户填写注册表单
        │
        │ POST /user/register
        │ {username, phone, password, repassword, code}
        │ 走前台网关（/user/** 在前台网关路由）
        │
        ▼
前台网关 UserLoginFilter
        │ /user/register 不在需要拦截的路径里，直接放行
        │
        ▼
shop-user-service UserController.register()
        │
        ▼
UserServiceImpl.register()
        │
        ├─ 参数空校验 → 失败 → 抛异常
        ├─ 两次密码比对 → 不一致 → 抛异常
        ├─ 查数据库：用户名/手机号是否已存在 → 存在 → 抛异常
        │
        │ Redis.get("register:13800138000")
        ├─ null（验证码过期）→ 抛异常
        │
        │ 验证码比对
        ├─ 不匹配 → 抛异常
        │
        │ 生成盐值 + 密码加密
        │ INSERT INTO tb_user
        │ Redis.delete("register:13800138000")
        │
        ▼
    返回 Result.success()
    注册成功！
```

---

## 6. 前台网关的拦截逻辑（与后台网关的关键区别）

这是非常重要的一个区别，原来的文档没有讲清楚：

### 后台网关（shop-gateway-service）：白名单模式

```java
// 白名单：只有这些路径不需要 token
String[] arr = {"/sso/**", "/oss/**", "/pay/**", "/seller/sellerRegister"};

for (String s : arr) {
    if (antPathMatcher.match(s, uri)) {
        return chain.filter(exchange);  // 在白名单，放行
    }
}
// 不在白名单 → 验证 token
```

**逻辑：除了登录/注册，其他全部需要 token（保守策略）**

---

### 前台网关（shop-front-gateway-service）：黑名单模式

```java
// 黑名单：只有这些路径需要 token
String[] arr = {"/cart/**", "/order/**", "/pay/**"};

for (String s : arr) {
    if (!antPathMatcher.match(s, uri)) {  // 注意：!match，不在黑名单就放行
        return chain.filter(exchange);    // 不在黑名单，直接放行
    }
}
// 在黑名单（购物车/订单/支付）→ 验证 token
```

**逻辑：只有涉及个人数据的操作才需要 token（宽松策略）**

---

### 为什么两个网关策略相反？

```
后台网关（运营商/商家）：
  涉及商品审核、财务操作，安全要求高
  策略：默认拦截，白名单放行
  → 万一漏了某个接口没加白名单，最坏结果：需要登录才能访问（能接受）

前台网关（普通用户）：
  用户浏览商品不需要登录，只有下单/购物车需要登录
  策略：默认放行，黑名单拦截
  → 绝大部分页面无需登录，只有敏感操作要登录
```

---

## 7. Redis 使用注意事项

### Key 命名规范

```
格式：业务:子业务:标识符
例：
  register:13800138000    ← 注册验证码
  login:13800138000       ← 登录验证码
  cart:userId:101         ← 用户购物车
  session:userId:101      ← 用户Session
```

### 不要在 Redis 里存敏感数据

```
❌ 不应该存在 Redis：
  密码（明文或密文）
  银行卡号
  身份证号

✅ 适合存在 Redis：
  验证码（临时，有过期时间）
  用户Session/Token（有过期时间）
  商品列表缓存（降低数据库压力）
  计数器（点击量、评论数）
```

### TTL（过期时间）的设计

```
验证码：5分钟（项目里的设置）
  → 太短用户来不及填，太长验证码被滥用

用户 Session：30天（JWT里设置的，不在Redis里）

商品缓存：1小时
  → 商品信息不常变，缓存减少数据库压力
  → 1小时后自动刷新，确保数据不太旧
```

---

## 小结

```
Redis 在本项目的两大用途：

1. 防刷：1分钟内不能重复发验证码
   → Redis.get(key) 检查时间戳

2. 验证码存取：
   发送时 → Redis.set(key, "code:时间戳", 5分钟)
   注册时 → Redis.get(key) 取出比对
   注册后 → Redis.delete(key) 删除，防止重用

两个网关的核心区别：
   后台网关 → 白名单（默认拦截，登录接口放行）
   前台网关 → 黑名单（默认放行，购物车/订单拦截）
```
