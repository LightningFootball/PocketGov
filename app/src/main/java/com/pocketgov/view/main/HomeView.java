package com.pocketgov.view.main;

//public class HomeView {
//}

import java.util.List;

public interface HomeView {
    void showUserAvatar(String url);
//    void showQuickActions(List<ActionEntry> entries);
    void showNotifications(List<String> messages);
//    void showServiceList(List<ServiceItem> services);
    void showUnreadMessageCount(int count);
}