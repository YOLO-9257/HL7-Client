package com.hl7.client.infrastructure.factory;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 适配器类型注解
 * 用于标记适配器类型，支持自动注册
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdapterType {
    
    /**
     * 适配器支持的连接类型
     * 
     * @return 连接类型数组
     */
    String[] value();
    
    /**
     * 适配器优先级，数值越小优先级越高
     * 
     * @return 优先级
     */
    int priority() default 100;
    
    /**
     * 适配器描述
     * 
     * @return 描述信息
     */
    String description() default "";
}
