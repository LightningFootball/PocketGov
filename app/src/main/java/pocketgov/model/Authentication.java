package pocketgov.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private List<String> usernames = new ArrayList<>("comp2100@anu.edu.au","comp6442@anu.edu.au");
    //The list contains all passwords from database.
    private List<String> passwords = new ArrayList<>("comp2100","comp6442");
    //The map of login information stores the mapping from usernames to passwords.
    private Map<String,String> accountDatabase;

    /**
     * Construct a new Authentication and initialize login information from database.
     */
    public Authentication(){
        accountDatabase = new HashMap<>();
        initializeAccountDB();
    }

    /**
     * initialize login information from database.
     */
    public void initializeAccountDB(){
        //The size of usernames list.
        int size = usernames.size();
        //Assume that the size of usernames list and passwords list are same, then load data to accountDatabase.
        for(int i = 0; i < size; i++){
            accountDatabase.put(usernames.get(i),passwords.get(i));
        }
    }

    /**
     * Check whether the input is empty or one element is empty.
     * @param accessInfo the user login info containing the username.
     * @return if the accessInfo is all empty or one element in it is empty, return true;
     * else,return false.
     */
    public boolean isEmpty(AccessInfo accessInfo){
        if(accessInfo == null || accessInfo.getUsername() == null || accessInfo.getPassword() == null){
            return true;
        }else{
            return false;
        }
    }

    /**
     * Check whether the username is valid or not
     * @param accessInfo the user login info containing the username.
     * @return if the username exists in the database, return true; if not, return false.
     */
    public boolean checkUsername(AccessInfo accessInfo){
        String username = accessInfo.getUsername();
        return accountDatabase.containsKey(username);
    }

    /**
     * Authenticate the user by verifying the provided username and password with the information
     * stored in the database.
     * @param accessInfo Object containing the user's input username and password.
     * @return if the username and the password match with each other, return true; if not, return false.
     */
    public boolean authenticate(AccessInfo accessInfo){
        String username = accessInfo.getUsername();
        String password = accessInfo.getPassword();
        //Get the stored password of the user, according to the userName.
        String correctPassword = accountDatabase.get(username);
        //if the password matches, return true; if not, return false.
        if(password.equals(correctPassword)){
            return true;
        }else{
            return false;
        }
    }

    /**
     * Set usernames list from the database.
     * @param usernames all usernames stored in the database.
     */
    public void setUsernames(List<String> usernames) {
        this.usernames = usernames;
    }

    /**
     * Set passwords list from the database.
     * @param passwords all correct passwords stored in the database.
     */
    public void setPasswords(List<String> passwords) {
        this.passwords = passwords;
    }
    public User showUserInfo(String username) {
        for (User user : UserInfo.users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}

