# 第六阶段：前端如何调用后端 API

> 目标：搞清楚前端（Vue/React）如何发请求、如何传 token、如何处理响应

---

## 1. 前端技术栈（假设使用 Vue3 + Axios）

本项目没有包含前端代码，但根据后端接口设计，前端通常这样搭建：

```
Vue3 项目结构
├── src/
│   ├── api/           ← 所有API调用函数
│   │   ├── auth.js    ← 登录相关
│   │   ├── goods.js   ← 商品相关
│   │   └── seller.js  ← 商家相关
│   ├── utils/
│   │   └── request.js ← Axios封装（自动带token、统一错误处理）
│   ├── views/         ← 页面组件
│   └── router/        ← 路由
```

---

## 2. Axios 封装（最重要的基础）

### 为什么要封装 Axios？

```javascript
// ❌ 不封装，每个请求都要重复写
axios.post('http://localhost:10010/goods/queryPage', data, {
    headers: {
        'token': localStorage.getItem('token'),
        'Content-Type': 'application/json'
    }
}).then(res => {
    if(res.data.code === '200') {
        // 处理成功
    } else if(res.data.code === '-1006') {
        // 跳转到登录页
    }
    // ...
})
```

```javascript
// ✅ 封装后，每个请求只需要关心业务
const result = await queryGoodsPage(params)
```

### 完整的 Axios 封装（src/utils/request.js）

```javascript
import axios from 'axios'
import router from '../router'

// 创建 Axios 实例
const request = axios.create({
    baseURL: 'http://localhost:10010',  // 后台网关地址
    timeout: 10000                       // 超时时间
})

// 请求拦截器（每次请求前自动执行）
request.interceptors.request.use(
    config => {
        // 自动从 localStorage 取 token，加到请求头
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['token'] = token
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器（每次收到响应后自动执行）
request.interceptors.response.use(
    response => {
        const res = response.data
        
        // 成功
        if (res.code === '200') {
            return res.data  // 直接返回data，不需要每次都写 res.data
        }
        
        // token过期
        if (res.code === '-1006') {
            localStorage.removeItem('token')  // 清除过期token
            router.push('/login')             // 跳转到登录页
            return Promise.reject(new Error(res.message))
        }
        
        // 其他业务错误
        alert(res.message)  // 弹出错误提示（实际项目用 ElMessage.error）
        return Promise.reject(new Error(res.message))
    },
    error => {
        alert('网络错误，请稍后重试')
        return Promise.reject(error)
    }
)

export default request
```

---

## 3. 登录流程（前端视角）

### 商家登录代码（src/api/auth.js）

```javascript
import request from '../utils/request'

// 商家登录
export function sellerLogin(username, password) {
    return request.post('/sso/sellerLogin', {
        username: username,
        password: password
    })
}
```

### 登录页面（src/views/Login.vue）

```vue
<template>
  <div class="login-container">
    <form @submit.prevent="handleLogin">
      <input v-model="form.username" placeholder="用户名" />
      <input v-model="form.password" type="password" placeholder="密码" />
      <button type="submit">登录</button>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { sellerLogin } from '../api/auth'

const router = useRouter()
const form = ref({ username: '', password: '' })

async function handleLogin() {
    try {
        // sellerLogin 返回的就是 token 字符串（Axios拦截器已经取出 data 字段）
        const token = await sellerLogin(form.value.username, form.value.password)
        
        // 保存 token
        localStorage.setItem('token', token)
        
        // 跳转到首页
        router.push('/home')
    } catch (error) {
        // 错误已在拦截器里 alert 过了
    }
}
</script>
```

### 完整登录时序图

```
用户点击"登录"按钮
        │
        │ 前端 handleLogin()
        │
        ▼
    sellerLogin(username, password)
        │
        │ Axios请求拦截器
        │ （这时没有token，不加token头）
        │
        │ POST http://localhost:10010/sso/sellerLogin
        │ Body: {"username":"seller1","password":"123456"}
        │
        ▼
    后台网关 LoginFilter
        │
        │ 路径 /sso/sellerLogin 在白名单 /sso/**
        │ 直接放行，不检查token
        │
        ▼
    SSO服务 LoginController.SellerLogin()
        │
        │ 1. 参数非空校验
        │ 2. 封装 LoginUsernamePasswordToken(username, password, SELLER)
        │ 3. subject.login(token) 触发 Shiro
        │
        ▼
    LoginRealm.doGetAuthenticationInfo()
        │
        │ Feign 调用 /seller/queryByUsername?username=seller1
        │
        ▼
    shop-seller-service 查询数据库
        │ 返回 TbSeller{password:"加密密码", salt:"盐值"}
        │
        ▼
    Shiro 自动比对密码
        │
        │ 密码正确 ✓
        │
        ▼
    生成 JWT Token
    JwtUtil.createJwt(sellerId, sellerInfoJson, "sellerRole")
        │
        ▼
    返回 HTTP响应
    {"code":"200","message":"success","data":"eyJhbGci..."}
        │
        ▼
    Axios响应拦截器
        │ code==="200" → return res.data（即token字符串）
        │
        ▼
    handleLogin() 收到 token
    localStorage.setItem('token', token)
    router.push('/home')
        │
        ▼
    用户看到商家后台首页 ✅
```

---

## 4. 查询商品列表（带 token 的请求）

### API函数（src/api/goods.js）

```javascript
import request from '../utils/request'

// 分页查询商品
export function queryGoodsPage(pageNum, pageSize, filters = {}) {
    return request.post('/goods/queryPage', {
        pageNum: pageNum,
        pageSize: pageSize,
        param: filters
    })
}

// 删除商品
export function deleteGoods(id) {
    return request.delete(`/goods/delete/${id}`)
}

// 商品上架
export function goodsUp(id) {
    return request.post('/goods/up', { id: id })
}
```

### 商品列表页面（src/views/GoodsList.vue）

```vue
<template>
  <div>
    <!-- 查询条件 -->
    <input v-model="searchForm.goodsName" placeholder="商品名称" />
    <select v-model="searchForm.auditStatus">
      <option value="">全部</option>
      <option value="0">待审核</option>
      <option value="1">审核通过</option>
      <option value="2">审核驳回</option>
    </select>
    <button @click="loadList">查询</button>
    
    <!-- 商品列表 -->
    <table>
      <tr v-for="item in goodsList" :key="item.id">
        <td>{{ item.goodsName }}</td>
        <td>{{ item.auditStatus === '0' ? '待审核' : '已审核' }}</td>
        <td>
          <button @click="handleUp(item.id)">上架</button>
          <button @click="handleDelete(item.id)">删除</button>
        </td>
      </tr>
    </table>
    
    <!-- 分页 -->
    <button @click="changePage(currentPage - 1)">上一页</button>
    <span>第 {{ currentPage }} 页</span>
    <button @click="changePage(currentPage + 1)">下一页</button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { queryGoodsPage, deleteGoods, goodsUp } from '../api/goods'

const goodsList = ref([])
const currentPage = ref(1)
const total = ref(0)
const searchForm = ref({ goodsName: '', auditStatus: '' })

// 加载数据
async function loadList() {
    // queryGoodsPage 返回的已经是 data 字段（{total, list}）
    const result = await queryGoodsPage(currentPage.value, 10, searchForm.value)
    goodsList.value = result.list
    total.value = result.total
}

// 上架
async function handleUp(id) {
    await goodsUp(id)
    alert('上架成功')
    loadList()  // 刷新列表
}

// 删除
async function handleDelete(id) {
    if (!confirm('确定删除？')) return
    await deleteGoods(id)
    alert('删除成功')
    loadList()
}

// 翻页
function changePage(page) {
    currentPage.value = page
    loadList()
}

// 页面加载时自动查询
onMounted(() => loadList())
</script>
```

---

## 5. 带 token 请求的时序图

```
用户打开商品列表页
        │
        │ onMounted() → loadList()
        │
        ▼
    queryGoodsPage(1, 10, {})
        │
        │ Axios请求拦截器
        │ token = localStorage.getItem('token')  ← 取出登录时保存的token
        │ config.headers['token'] = token
        │
        │ POST http://localhost:10010/goods/queryPage
        │ Headers: { token: "eyJhbGci..." }
        │ Body: {"pageNum":1,"pageSize":10,"param":{}}
        │
        ▼
    后台网关 LoginFilter
        │
        │ 路径 /goods/queryPage 不在白名单
        │ 取出请求头 token = "eyJhbGci..."
        │ JwtUtil.parseJwt(token)  ← 验证token
        │ 验证成功，放行
        │
        ▼
    路由匹配：/goods/** → shop-goods-service
        │
        ▼
    shop-goods-service GoodsController.queryPage()
        │
        │ 调用 GoodsServiceImpl.queryPage()
        │ PageHelper 分页
        │ 查询数据库
        │
        ▼
    返回 JSON
    {"code":"200","message":"success","data":{"total":50,"list":[...]}}
        │
        ▼
    Axios响应拦截器
        │ code==="200" → return res.data（即 {total:50, list:[...]}）
        │
        ▼
    loadList() 收到数据
    goodsList.value = result.list   ← Vue 自动更新页面
    total.value = result.total
```

---

## 6. 上传图片（文件上传）

```javascript
// 前端上传图片
async function uploadImage(file) {
    const formData = new FormData()
    formData.append('file', file)  // 'file' 是后端接收的参数名
    
    const imageUrl = await request.post('/oss/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'  // 文件上传必须指定这个
        }
    })
    return imageUrl  // 返回阿里云OSS的图片URL
}

// 在商品表单里使用
async function handleImageChange(event) {
    const file = event.target.files[0]
    const url = await uploadImage(file)
    goodsForm.value.smallPic = url  // 把URL保存到表单
}
```

---

## 7. 路由守卫（没有登录不让进页面）

```javascript
// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        { path: '/login', component: () => import('../views/Login.vue') },
        { path: '/home', component: () => import('../views/Home.vue'), meta: { requiresAuth: true } },
        { path: '/goods', component: () => import('../views/GoodsList.vue'), meta: { requiresAuth: true } },
    ]
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
    // 需要登录的页面
    if (to.meta.requiresAuth) {
        const token = localStorage.getItem('token')
        if (!token) {
            // 没有token，跳转到登录页
            next('/login')
        } else {
            next()  // 有token，放行
        }
    } else {
        next()  // 不需要登录的页面直接放行
    }
})
```

---

## 8. 完整的前后端联调流程图

```
┌─────────────────────────────────────────────────────────────────┐
│                       完整联调流程                               │
│                                                                   │
│  ┌─────────────┐                                                  │
│  │  浏览器     │                                                  │
│  │  Vue 前端   │                                                  │
│  │             │  ① 点击登录                                      │
│  │  ┌────────┐ │ ──────────────────────────────────────────────→ │
│  │  │localStorage│ ← ② 保存token                                 │
│  │  │ token  │ │                                                  │
│  │  └────────┘ │  ③ 每次请求自动带 token（Axios 拦截器）          │
│  │  Axios      │ ──────────────────────────────────────────────→ │
│  │  拦截器     │                                                  │
│  └─────────────┘                                                  │
│         │                  ┌──────────────────────────────────┐  │
│         │                  │     后台网关 :10010               │  │
│         └──────────────→   │     LoginFilter                  │  │
│                            │     ├ 白名单? → 放行              │  │
│                            │     └ 非白名单? → 验证token       │  │
│                            │     路由转发                      │  │
│                            └─────────────┬────────────────────┘  │
│                                          │                        │
│          ┌───────────────────────────────┼──────────────┐        │
│          │               │               │              │        │
│          ▼               ▼               ▼              ▼        │
│     ┌────────┐      ┌────────┐      ┌────────┐    ┌────────┐    │
│     │  SSO   │      │  商品  │      │  商家  │    │  OSS   │    │
│     │  :8084 │      │  :8081 │      │  :8083 │    │  :8085 │    │
│     └────┬───┘      └────┬───┘      └────────┘    └────────┘    │
│          │ Feign          │ Feign                                  │
│          │                └──→ OSS服务（删图片）                   │
│    ┌─────┴──────┐                                                  │
│    │商家服务    │                                                  │
│    │:8083       │                                                  │
│    └─────┬──────┘                                                  │
│          │                                                         │
│          ▼                                                         │
│    ┌──────────────────────────┐                                    │
│    │     MySQL :3306          │                                    │
│    │     ddshop 数据库        │                                    │
│    └──────────────────────────┘                                    │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 9. 常见错误处理

| 错误码 | 前端应该做什么 |
|--------|--------------|
| -1003 | 提示"用户名或密码不能为空" |
| -1004 | 提示"用户不存在" |
| -1005 | 提示"密码错误" |
| -1006 | 清除token，跳转到登录页 |
| -1007 | 提示"两次密码不一致" |
| -1008 | 提示"该用户名已被注册" |
| -1009 | 提示"文件上传失败，请重试" |
| -1011 | 提示"商品审核未通过，无法上架" |

---

## 小结

前端调用后端的三个关键点：

```
1. Axios 封装
   → 请求拦截器：自动带 token
   → 响应拦截器：统一处理 code，提取 data

2. Token 管理
   → 登录成功后 localStorage.setItem('token', token)
   → 每次请求 Axios 自动加到 Header
   → 过期后清除 token，跳转登录页

3. 路由守卫
   → 需要登录的页面，没有 token 就跳转登录
```

**下一步：** 阅读 [07-学习路线与阶段规划.md](./07-学习路线与阶段规划.md)
