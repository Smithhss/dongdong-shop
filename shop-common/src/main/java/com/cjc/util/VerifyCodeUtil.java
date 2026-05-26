package com.cjc.util;

import java.util.Random;

/**
 * 纯数字验证码生成工具类
 */
public class VerifyCodeUtil {

    // 数字字符池
    private static final String NUMBER_POOL = "0123456789";

    // 随机对象（全局单例，线程安全）
    private static final Random RANDOM = new Random();

    /**
     * 生成默认 4 位纯数字验证码
     */
    public static String generateCode() {
        return generateCode(4);
    }

    /**
     * 生成指定长度的纯数字验证码
     * @param length 验证码长度
     */
    public static String generateCode(int length) {
        if (length < 1) {
            throw new IllegalArgumentException("验证码长度必须大于0");
        }

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            // 随机从数字池中取一个字符
            int index = RANDOM.nextInt(NUMBER_POOL.length());
            sb.append(NUMBER_POOL.charAt(index));
        }
        return sb.toString();
    }

    // 测试
    public static void main(String[] args) {
        // 生成 4 位验证码
        System.out.println("4位验证码：" + generateCode());

        // 生成 6 位验证码
        System.out.println("6位验证码：" + generateCode(6));
    }
}