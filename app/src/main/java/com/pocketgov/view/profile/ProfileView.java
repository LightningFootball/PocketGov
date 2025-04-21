package com.pocketgov.view.profile;

//public class ProfileView {
//}

public interface ProfileView {
    void showUserInfo(String name, String email);
    void showNotificationSettings(boolean enabled);
    void showSecurityOptions(boolean twoFactorEnabled);
    void onLogout();
    void showError(String msg);
}
