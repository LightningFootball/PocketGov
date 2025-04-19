package pocketgov.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Authentication {
    //The list contains all usernames fom database.
    private List<String> usernames;
    //The list contains all passwords from database.
    private List<String> passwords;
    //The map of login information stores the mapping from usernames to passwords.
    private Map<String,String> accountDatabase;
    class AccessInfo {
        //The username from input.
        private String username;
        //The password from input.
        private String password;

        /**
         * Construct a user's access information object
         * @param username the username from input.
         * @param password the password from input.
         */
        public AccessInfo(String username, String password){
            this.username = username;
            this.password = password;
        }

        /**
         * Get the username
         * @return the username from input
         */
        public String getUsername(){
            return username;
        }

        /**
         * Get the password
         * @return the password from input
         */
        public String getPassword(){
            return password;
        }
    }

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
        int size = usernames.size();
        for(int i = 0; i < size; i++){
            accountDatabase.put(usernames.get(i),passwords.get(i));
        }
    }
/*    public boolean authenticate(LoginInfo loginInfo){

    }*/
}

