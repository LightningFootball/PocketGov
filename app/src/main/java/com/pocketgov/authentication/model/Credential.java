package com.pocketgov.authentication.model;

import com.pocketgov.authentication.utils.PasswordUtil;

import java.io.Serializable;
import java.util.Objects;

// 添加SimpleXML所需的注解
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

/**
 * Represents user credential (username and hashed password).
 * This class is immutable. Use the static factory method to create instances.
 *
 * @author Zerun Li
 */
@Root(name = "credential")
public class Credential implements Serializable {

    // Fields are no longer final to support SimpleXML serialization
    @Element(name = "username", required = true)
    private String username;
    
    // Stores the HASHED password
    @Element(name = "hashedPassword", required = true)
    private String hashedPassword;

    /**
     * 空构造函数，供SimpleXML使用
     * 注意：不要直接使用此构造函数！请使用createWithPlainTextPassword方法
     */
    public Credential() {
        // 仅供SimpleXML使用
        this.username = "";
        this.hashedPassword = "";
    }
    
    // Private constructor taking the final state (hashed password)
    private Credential(String username, String hashedPassword) {
        this.username = Objects.requireNonNull(username, "Username cannot be null");
        this.hashedPassword = Objects.requireNonNull(hashedPassword, "Hashed password cannot be null");
        if (username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty or whitespace");
        }
    }

    /**
     * Creates a Credentials instance from a username and a plain text password.
     * The password will be securely hashed before storage.
     *
     * @param username The username.
     * @param plainTextPassword The plain text password to be hashed.
     * @return A new Credentials instance.
     * @throws NullPointerException if username or plainTextPassword is null.
     * @throws IllegalArgumentException if username or plainTextPassword is empty/blank.
     */
    public static Credential createWithPlainTextPassword(String username, String plainTextPassword) {
        Objects.requireNonNull(username, "Username cannot be null");
        Objects.requireNonNull(plainTextPassword, "Password cannot be null");
        if (username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty or whitespace");
        }
        if (plainTextPassword.isEmpty()) { // Check specifically for empty password
            throw new IllegalArgumentException("Password cannot be empty");
        }

        String hashedPassword = PasswordUtil.hashPassword(plainTextPassword);

        return new Credential(username, hashedPassword);
    }

    // --- Getters ---

    public String getUsername() {
        return username;
    }

    /**
     * 获取哈希密码
     * @return 哈希密码
     */
    public String getHashedPassword() {
        return hashedPassword;
    }
    
    /**
     * 设置用户名 - 仅供SimpleXML使用
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * 设置哈希密码 - 仅供SimpleXML使用
     * @param hashedPassword 哈希密码
     */
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    // --- Functionality ---

    /**
     * Checks if the provided plain text password matches the stored hashed password.
     *
     * @param plainTextPassword The plain text password to check.
     * @return true if the password matches, false otherwise.
     */
    public boolean checkPassword(String plainTextPassword) {
        if (plainTextPassword == null) {
            return false;
        }
        return PasswordUtil.checkPassword(plainTextPassword, this.hashedPassword);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credential that = (Credential) o;
        return Objects.equals(username, that.username) &&
                Objects.equals(hashedPassword, that.hashedPassword);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, hashedPassword);
    }

    @Override
    public String toString() {
        return "Credentials{" +
                "username='" + username + '\'' +
                // Avoid logging the hash unless necessary for specific debugging
                ", hashedPassword='[PROTECTED]" +
                '}';
    }
}