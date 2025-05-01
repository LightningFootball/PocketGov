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

/**
 *
 * @author Ying Chang
 */
public class UserInfo {
    public static List<User> users = new ArrayList<>();
    private final File userFile = new File("users.json");

    public void addUser(User user) {
        users.add(user);
    }

    public List<User> getAllUsers() {
        return users;
    }

    //TODO: return logged user's information


}
