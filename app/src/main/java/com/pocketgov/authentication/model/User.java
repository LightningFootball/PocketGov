package com.pocketgov.authentication.model;

import java.util.List;
import java.util.UUID;

/**
 *
 * @author Ying Chang
 * @author Zerun Li
 */
public class User {
    //定义一个用户 存储信息，昵称，头像，相关文件。
    //username
    private String username;

    //password
    private String password;

    // 用户昵称
    private String nickname;

    // 用户头像 URL，可以是直接 URL 或缓存 URL，后续可优化
    private String photoUrl;

    // 用户头像UUID
    private UUID photoUuid;

    public User() {
    }

    public User(String username, String password, String nickname, String photo, UUID photoUuid) {
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.photoUrl = photoUrl;
        this.photoUuid = photoUuid;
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

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setPassword(String password){
        this.password = password;
    }



    public void setFiles(List<String> files) {
        this.files = files;
    }
}
