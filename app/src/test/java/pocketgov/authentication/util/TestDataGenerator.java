package pocketgov.authentication.util;

import com.pocketgov.authentication.model.Credential;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 为测试生成示例数据的工具类
 */
public class TestDataGenerator {
    
    /**
     * 创建一个测试用户
     * 
     * @param username 用户名
     * @param password 密码（明文）
     * @return 创建的用户对象
     */
    public static User createTestUser(String username, String password) {
        Credential credential = Credential.createWithPlainTextPassword(username, password);
        String nickname = "测试用户" + username;
        String photoUrl = "https://example.com/photos/" + username + ".jpg";
        UUID photoUuid = UUID.randomUUID();
        
        return new User(credential, nickname, photoUrl, photoUuid, UserIdentity.CITIZEN);
    }
    
    /**
     * 创建一个包含多个测试用户的列表
     * 
     * @return 测试用户列表
     */
    public static List<User> createTestUserList() {
        List<User> users = new ArrayList<>();
        
        // 添加一些测试用户
        users.add(createTestUser("test1", "password1"));
        users.add(createTestUser("test2", "password2"));
        users.add(createTestUser("admin", "admin123"));
        users.add(createTestUser("gov_employee", "gov123"));
        
        // 设置政府员工身份
        User govUser = users.get(3);
        govUser.setUserIdentity(UserIdentity.GOVERNMENT_EMPLOYEE);
        
        return users;
    }
} 