package com.senzhi.common;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 口令工具：SHA-256(salt + 明文) 转十六进制，salt 为 16 字节随机值。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public final class PasswordUtil {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    /** 密保答案专用固定盐：与口令盐分离，改口令不会让密保答案失效。 */
    private static final String SECRET_ANSWER_SALT = "5enzh1#secret#2026120";

    private PasswordUtil() {
    }

    /** 生成 16 字节随机盐，十六进制 32 位。 */
    public static String randomSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    /** 计算口令摘要。 */
    public static String hash(String salt, String rawPassword) {
        String text = (salt == null ? "" : salt) + (rawPassword == null ? "" : rawPassword);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest(text.getBytes("UTF-8")));
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "口令加密算法不可用");
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "口令编码失败");
        }
    }

    /** 校验口令。 */
    public static boolean matches(String salt, String rawPassword, String storedHash) {
        return hash(salt, rawPassword).equalsIgnoreCase(storedHash);
    }

    /** 计算密保答案摘要：去空格、忽略大小写，使用独立固定盐，长度固定 64 位。 */
    public static String hashSecret(String rawAnswer) {
        String text = rawAnswer == null ? "" : rawAnswer.trim();
        return hash(SECRET_ANSWER_SALT, text.toLowerCase());
    }

    /** 校验密保答案。 */
    public static boolean matchesSecret(String rawAnswer, String storedHash) {
        if (storedHash == null || storedHash.length() == 0) {
            return false;
        }
        return hashSecret(rawAnswer).equalsIgnoreCase(storedHash);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            sb.append(HEX[v >>> 4]).append(HEX[v & 0x0F]);
        }
        return sb.toString();
    }
}
