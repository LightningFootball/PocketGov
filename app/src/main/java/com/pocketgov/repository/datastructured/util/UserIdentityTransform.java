package com.pocketgov.repository.datastructured.util;

import com.pocketgov.authentication.model.UserIdentity;
import org.simpleframework.xml.transform.Transform;

/**
 * SimpleXML转换器用于处理UserIdentity枚举的序列化和反序列化
 */
public class UserIdentityTransform implements Transform<UserIdentity> {
    
    @Override
    public UserIdentity read(String value) throws Exception {
        return UserIdentity.fromValue(value);
    }
    
    @Override
    public String write(UserIdentity value) throws Exception {
        return value.name();
    }
} 