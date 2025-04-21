package com.pocketgov.view.identity;

//public class IdentityView {
//}

public interface IdentityView {
    void showIDStatus(String status, String expiryDate);
//    void showIdentityInfo(IdentityDetail info);
//    void showUpdateForm(IDUpdateForm form);
    void showUploadResult(boolean success);
    void showSuccessMessage();
    void showError(String msg);
}