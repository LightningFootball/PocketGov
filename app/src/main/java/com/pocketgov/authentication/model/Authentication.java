package com.pocketgov.authentication.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketgov.storage.model.StorageRequest;
import com.pocketgov.storage.model.OperationType;
import com.pocketgov.storage.model.StorageResponse;
import com.pocketgov.storage.model.StorageType;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.lang.reflect.Type;
import com.fasterxml.jackson.core.type.TypeReference;

/**
 * This class is used to authenticate the validation of input username and password, then
 * authenticate user's identity.
 *
 * If at least one of the elements is empty, then the function isEmpty() returns false.
 * If the username has been stored in the database, then the function checkUsername() returns true.
 * If the password is correct with this username, then the function authenticate() returns true.
 *
 * Example: Input Username: comp2100@anu.edu.au Password: comp2100
 * The first step is to check whether one element is empty, if isEmpty() returns false, then come to:
 * The second step is to check the username, if checkUsername() returns true, then come to:
 * The third step is to match the entered password against the stored one, if authenticate() returns
 * true, then the user can log in successfully.
 *
 * @author Ying Chang
 */
public class Authentication {
    //TODO：read the file to get data.

    //The list contains all usernames fom database.
    private List<String> usernames = new ArrayList<>(Arrays.asList("comp2100@anu.edu.au", "comp6442@anu.edu.au"));
    //The list contains all passwords from database.
    private List<String> passwords = new ArrayList<>(Arrays.asList("comp2100", "comp6442"));
    private List<User> userList = new ArrayList<>();
    // 全局变量存储当前已登录的用户
    private static User loggedUser;
    Type userListType = new TypeReference<List<User>>() {}.getType();


    /**
     * Construct a new Authentication and initialize login information from database.
     */
    public Authentication(){
        //initializeAccountDB();
        userList = new ArrayList<>();
        createUserList();
    }



    // Create a list of User objects
    // JUST for TEST!!
    public void createUserList() {
        for (int i = 0; i < usernames.size(); i++) {
            String username = usernames.get(i);
            String password = passwords.get(i);

            // Create the credentials (hashed password here should be done properly)
            Credential credentials = Credential.createWithPlainTextPassword(username, password);

            // Generate a random UUID for the photo (or use a real one if available)
            UUID photoUuid = UUID.randomUUID();
            String photoUrl = "https://example.com/photo/" + username; // Mocked photo URL
            String nickname = "User" + (i + 1); // Sample nickname

            // Create a User object and add it to the list
            User user = new User(credentials, nickname, photoUrl, photoUuid);
            userList.add(user);
        }
    }

    /**
     * Read all users' information from file: userData.json
     * the output type is List<User>
     */
    public List<User> getUserList(){
        // The path of file
        String filePath = "userData.json";
        UUID uuid = UUID.randomUUID();
        String message = "Read operation successful";

        // read data from file
        userList = loadUsersFromFile(filePath);

        // check if the reading was successful
        if (userList != null) {
            StorageRequest<List<User>> request = new StorageRequest.Builder<List<User>>()
                    // operationType: read
                    .operationType(OperationType.READ)
                    .storageType(StorageType.STRUCTURED)
                    .uuid(null)
                    .data(userList)
                    .classType(userListType)
                    .build();

            // Create a storage service instance and process the request.
            StorageResponse<List<User>> response = StorageResponse.successRead(message,userList,uuid);

            return userList;
        } else {
            System.out.println("Failed to load users from file.");
            return null;
        }
    }

    /**
     * Read a list of User data from a file.
     * Assumes the file is in JSON format and contains information for multiple users.
     *
     * @param filePath the path of user information file
     * @return User information list
     */
    public static List<User> loadUsersFromFile(String filePath) {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // Change the file content into UserList
            return objectMapper.readValue(new File(filePath),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, User.class));
        } catch (IOException e) {
            e.printStackTrace();
            // read failed
            return null;
        }
    }


    /**
     * Check whether the input is empty or one element is empty.
     *
     * @param username the entered username
     * @param password the password password
     * @return if one element entered is empty, return true;
     * else,return false.
     */
    public boolean isEmpty(String username,String password){
        if(username == null || password == null){
            return true;
        }else{
            return false;
        }
    }


    /**
     * check the existence of the entered username, and define the logged user
     * @param username the entered username
     *
     */
    public boolean findLoggedUser(String username){
        //check usernames in the user list
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                // redefine the loggedUser by matching the username
                loggedUser = user;
                return true;
            }
        }
        return false;
    }

    /**
     * Authenticate the user by verifying the provided username and password with the information
     * stored in the database.
     * This function needs to call findLoggedUser at first.
     * @param username the entered username
     * @param password the entered password
     * @return if the username and the password match with each other, return true; if not, return false.
     */
    public boolean authenticate(String username, String password){
        User userInfo = getLoggedUser();
        // Match the entered password with the stored hashed password
        if(userInfo != null && userInfo.getCredentials().checkPassword(password)){
            return true;
        }else{
            return false;
        }
    }

    /**
     * return the current logging user
     * @return loggedUser
     */
    public static User getLoggedUser() {
        return loggedUser;
    }

    /**
     * get the nickname of the logged user
     * @return the nickname
     */
    public String getLoggedUserNickname(){
        if(loggedUser != null){
            return loggedUser.getNickname();
        }
        return null;
    }


    /**
     * get the photoUrl of the successfully logging user
     * @return photoUrl of the current user
     */
    public String getLoggedUserPhotoUrl() {
        if (loggedUser != null) {
            return loggedUser.getPhotoUrl();
        }
        return null;
    }


    /**
     * get the UUID for the user's profile photo of the successfully logging user
     * @return UUID
     */
    public UUID getLoggedUserUuid() {
        if (loggedUser != null) {
            return loggedUser.getPhotoUuid(); // 返回头像 UUID
        }
        return null;
    }


    /**
     * check whether the user has logged in
     * @return true-yes; false-no
     */
    public boolean isUserLoggedIn() {
        //if the loggedUser is not null, the user has logged in
        return loggedUser != null;
    }


    /**
     * clear the user information when logging out
     */
    public void logout() {
        loggedUser = null;
    }
}

