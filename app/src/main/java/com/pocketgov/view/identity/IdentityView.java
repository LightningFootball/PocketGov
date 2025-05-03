package com.pocketgov.view.identity;

//public class IdentityView {
//}

import com.pocketgov.passport.model.PassportInfo;

import java.util.List;

public interface IdentityView {
//    void showIDStatus(String status, String expiryDate);
//    void showIdentityInfo(IdentityDetail info);
//    void showUpdateForm(IDUpdateForm form);
//    void showUploadResult(boolean success);
//    void showSuccessMessage();
//    void showError(String msg);
    void showUserList(List<PassportInfo> userList);
    void showPageNumber(int pageNumber);
    String getSearchKeyword();
}