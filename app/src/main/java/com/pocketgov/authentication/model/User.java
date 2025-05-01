package com.pocketgov.authentication.model;

import java.util.List;

/**
 *
 * @author Ying Chang
 */
public class User {
    //定义一个用户 存储信息，昵称，头像，相关文件。
    //username
    private String username;

    //password
    private String password;

    // 用户昵称
    private String nickname;

    // 用户头像 URL
    private String photo;

    // 用户相关文件列表
    private List<String> files;

    public User() {
    }

    public User(String username, String password, String nickname, String photo, List<String> files) {
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.photo = photo;
        this.files = files;
    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhoto() {
        return photo;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setPassword(String password){
        this.password = password;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }
}
