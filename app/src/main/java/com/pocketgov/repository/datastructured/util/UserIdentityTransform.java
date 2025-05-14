package com.pocketgov.repository.datastructured.util;

import com.pocketgov.authentication.model.UserIdentity;
import org.simpleframework.xml.transform.Transform;

/**
 * XML Transformer for UserIdentity enum
 * Handles serialization and deserialization of UserIdentity enum values
 * 
 * @author Zerun Li @u8014096
 */
public class UserIdentityTransform implements Transform<UserIdentity> {
    
    /**
     * Convert string to UserIdentity enum
     *
     * @param value String representation of a UserIdentity
     * @return UserIdentity enum value
     * @throws Exception If conversion fails
     */
    @Override
    public UserIdentity read(String value) throws Exception {
        return UserIdentity.fromValue(value);
    }
    
    /**
     * Convert UserIdentity enum to string
     *
     * @param value UserIdentity enum to convert
     * @return String representation of the UserIdentity
     * @throws Exception If conversion fails
     */
    @Override
    public String write(UserIdentity value) throws Exception {
        return value.name();
    }
} 