package com.hl7.client.infrastructure.validation;

import cn.hutool.core.util.StrUtil;
import com.hl7.client.infrastructure.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;

/**
 * 输入验证工具类
 *
 * <p>提供常用的输入验证方法，用于验证各种类型的输入数据。
 * 所有验证方法在验证失败时都会抛出{@link ValidationException}异常。</p>
 *
 * <h3>使用示例：</h3>
 * <pre>{@code
 * // 验证字符串不为空
 * ValidationUtil.validateNotNullOrEmpty(username, "用户名");
 *
 * // 验证字符串长度
 * ValidationUtil.validateStringLength(password, 6, 20, "密码");
 *
 * // 验证数值范围
 * ValidationUtil.validateNumericRange(port, 1, 65535, "端口号");
 *
 * // 验证IP地址格式
 * ValidationUtil.validateIpAddress("192.168.1.1", "服务器地址");
 * }</pre>
 *
 * @author HL7-Client
 * @version 1.0
 * @since 1.0
 */
@Slf4j
public class ValidationUtil {



    /**
     * 验证对象不为null
     *
     * @param value 要验证的值
     * @param fieldName 字段名称
     * @throws ValidationException 如果值为null
     */
    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            log.warn("验证失败: 字段 '{}' 为null", fieldName);
            throw new ValidationException(fieldName, null, String.format("字段 '%s' 不能为空", fieldName));
        }
    }

    /**
     * 验证字符串不为null且不为空
     *
     * @param value 要验证的字符串
     * @param fieldName 字段名称
     * @throws ValidationException 如果字符串为null或空
     */
    public static void validateNotNullOrEmpty(String value, String fieldName) {
        if (value == null) {
            log.warn("验证失败: 字段 '{}' 为null", fieldName);
            throw new ValidationException(fieldName, null, String.format("字段 '%s' 不能为空", fieldName));
        }
        if (value.isEmpty()) {
            log.warn("验证失败: 字段 '{}' 为空字符串", fieldName);
            throw new ValidationException(fieldName, "", String.format("字段 '%s' 不能为空字符串", fieldName));
        }
    }

    /**
     * 验证字符串不为null、不为空且不为空白
     *
     * @param value 要验证的字符串
     * @param fieldName 字段名称
     * @throws ValidationException 如果字符串为null、空或空白
     */
    public static void validateNotBlank(String value, String fieldName) {
        validateNotNullOrEmpty(value, fieldName);
        if (StrUtil.isBlank(value)) {
            log.warn("验证失败: 字段 '{}' 为空白字符串", fieldName);
            throw new ValidationException(fieldName, value, String.format("字段 '%s' 不能为空白字符串", fieldName));
        }
    }

    /**
     * 验证字符串长度
     *
     * @param value 要验证的字符串
     * @param maxLength 最大长度
     * @param fieldName 字段名称
     * @throws ValidationException 如果字符串长度超过限制
     */
    public static void validateStringLength(String value, int maxLength, String fieldName) {
        validateNotNull(value, fieldName);
        if (value.length() > maxLength) {
            log.warn("验证失败: 字段 '{}' 长度 {} 超过最大限制 {}", fieldName, value.length(), maxLength);
            throw new ValidationException(fieldName, value.length(),
                String.format("字段 '%s' 长度 %d 超过最大限制 %d", fieldName, value.length(), maxLength));
        }
    }

    /**
     * 验证字符串长度范围
     *
     * @param value 要验证的字符串
     * @param minLength 最小长度
     * @param maxLength 最大长度
     * @param fieldName 字段名称
     * @throws ValidationException 如果字符串长度不在范围内
     */
    public static void validateStringLength(String value, int minLength, int maxLength, String fieldName) {
        validateNotNull(value, fieldName);
        int length = value.length();
        if (length < minLength || length > maxLength) {
            log.warn("验证失败: 字段 '{}' 长度 {} 不在范围 [{}, {}] 内", fieldName, length, minLength, maxLength);
            throw new ValidationException(fieldName, length,
                String.format("字段 '%s' 长度 %d 不在有效范围 [%d, %d] 内", fieldName, length, minLength, maxLength));
        }
    }

    /**
     * 验证数值范围
     *
     * @param value 要验证的值
     * @param min 最小值
     * @param max 最大值
     * @param fieldName 字段名称
     * @throws ValidationException 如果值不在范围内
     */
    public static void validateNumericRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            log.warn("验证失败: 字段 '{}' 值 {} 不在范围 [{}, {}] 内", fieldName, value, min, max);
            throw new ValidationException(fieldName, value,
                String.format("字段 '%s' 值 %s 不在有效范围 [%s, %s] 内", fieldName, value, min, max));
        }
    }

    /**
     * 验证长整型数值范围
     *
     * @param value 要验证的值
     * @param min 最小值
     * @param max 最大值
     * @param fieldName 字段名称
     * @throws ValidationException 如果值不在范围内
     */
    public static void validateNumericRange(long value, long min, long max, String fieldName) {
        if (value < min || value > max) {
            log.warn("验证失败: 字段 '{}' 值 {} 不在范围 [{}, {}] 内", fieldName, value, min, max);
            throw new ValidationException(fieldName, value,
                String.format("字段 '%s' 值 %s 不在有效范围 [%s, %s] 内", fieldName, value, min, max));
        }
    }


}
