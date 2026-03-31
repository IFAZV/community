package com.nowcoder.community.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 本身不具有属性，仅作标记
 */

@Target(ElementType.METHOD)//在方法上使用此注解
@Retention(RetentionPolicy.RUNTIME)//程序运行时有效
public @interface LoginRequired {



}
