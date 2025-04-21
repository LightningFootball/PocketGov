package com.pocketgov.model;

/**
 *
 * @author Ying Chang
 */
public class User {
    private String username;
    private String password;
    private String nickname;
    private String avatarUrl;
    private String filePath;

    public User(String username,String password,String nickname, String avatarUrl, String filePath) {
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.filePath = filePath;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNickname() {
        return nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public static void initializeUserInfo() {
        try {
            UserInfo userInfo = new UserInfo();

            User user1 = new User("alice", "123456", "Alice", "https://img.com/a.png", "/files/alice");
            User user2 = new User("bob", "abcdef", "Bob", "https://img.com/b.png", "/files/bob");

            userInfo.addUser(user1);
            userInfo.addUser(user2);

            userInfo.saveToFile();

            System.out.println("stored in users.json");
        } catch (Exception e) {
            System.err.println("failed" + e.getMessage());
        }
    }


}
