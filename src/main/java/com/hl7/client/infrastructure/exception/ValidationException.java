package com.hl7.client.infrastructure.exception;

/**
 * 输入验证异常
 * 当输入数据不符合预期格式或规则时抛出
 */
public class ValidationException extends RuntimeException {

    private final String fieldName;
    private final Object rejectedValue;

    public ValidationException(String fieldName, Object rejectedValue, String message) {
        super(message);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    public ValidationException(String fieldName, Object rejectedValue, String message, Throwable cause) {
        super(message, cause);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    public ValidationException(String code, String fieldName, Object rejectedValue, String message) {
        super(message);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    public ValidationException(String code, String fieldName, Object rejectedValue, String message, Throwable cause) {
        super(message, cause);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    /**
     * 获取验证失败的字段名
     *
     * @return 字段名
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * 获取被拒绝的值
     *
     * @return 被拒绝的值
     */
    public Object getRejectedValue() {
        return rejectedValue;
    }

    @Override
    public String toString() {
        return String.format("ValidationException: %s - 字段: %s, 值: %s",
                getMessage(), fieldName, rejectedValue);
    }
}
