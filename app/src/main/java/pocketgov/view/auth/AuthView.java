package pocketgov.view.auth;

//public class AuthView {
//
//}

public interface AuthView {
    void showLoading();
    void hideLoading();
////////////////////////////////////////
    void showLoginSuccess();
    void showRegisterSuccess();
    void showIdentityVerificationResult(boolean passed);
    void showError(String message);
    void navigateToHome();
}
