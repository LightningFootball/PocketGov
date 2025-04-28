package com.pocketgov.authentication.model;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class UserInfo {
    public static final List<User> users = new ArrayList<>();
    private final File userFile = new File("users.json");

    public void addUser(User user) {
        users.add(user);
    }

    public List<User> getAllUsers() {
        return users;
    }

    public void saveToFile() throws IOException, JSONException {
        JSONArray jsonArray = new JSONArray();

        for (User user : users) {
            JSONObject obj = new JSONObject();
            obj.put("username", user.getUsername());
            obj.put("password", user.getPassword());
            obj.put("nickname", user.getNickname());
            obj.put("avatarUrl", user.getAvatarUrl());
            obj.put("filePath", user.getFilePath());
            jsonArray.put(obj);
        }

        try (FileOutputStream fos = new FileOutputStream(userFile)) {
            fos.write(jsonArray.toString(4).getBytes(StandardCharsets.UTF_8)); // 缩进 4 格
        }
    }

    public void loadFromFile() throws IOException, JSONException {
        if (!userFile.exists()) return;

        String content = new String(java.nio.file.Files.readAllBytes(userFile.toPath()), StandardCharsets.UTF_8);
        JSONArray jsonArray = new JSONArray(content);
        users.clear();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            User user = new User(
                    obj.getString("username"),
                    obj.getString("password"),
                    obj.getString("nickname"),
                    obj.getString("avatarUrl"),
                    obj.getString("filePath")
            );
            users.add(user);
        }
    }

}
