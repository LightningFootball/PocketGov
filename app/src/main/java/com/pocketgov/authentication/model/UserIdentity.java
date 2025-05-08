package com.pocketgov.authentication.model;

/**
 * Enum representing the identity of a user.
 */
public enum UserIdentity {
    /**
     * Represents a government employee.
     */
    GOVERNMENT_EMPLOYEE,

    /**
     * Represents a regular citizen.
     */
    CITIZEN;
    
    /**
     * 将字符串转换为UserIdentity枚举
     * 由SimpleXML框架调用
     * 
     * @param value 字符串值
     * @return 对应的UserIdentity枚举，默认为CITIZEN
     */
    public static UserIdentity fromValue(String value) {
        if (value == null) {
            return CITIZEN;
        }
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            return CITIZEN;
        }
    }
}