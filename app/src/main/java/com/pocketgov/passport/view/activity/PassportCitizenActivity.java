package com.pocketgov.passport.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * PassportCitizenActivity displays passport information for regular citizens.
 * Citizens can view their own passport and request a new one if needed.
 *
 * @author Zerun Li @u8014096
 */
public class PassportCitizenActivity extends AppCompatActivity implements PassportContract.View {

    private static final String TAG = "PassportCitizenActivity";
    
    private TextView passportNumberView;
    private TextView passportFullNameView;
    private TextView passportNationalityView;
    private TextView passportDobView;
    private TextView passportIssueDateView;
    private TextView passportExpiryDateView;
    private TextView passportStatusView;
    private MaterialButton requestPassportButton;
    private ProgressBar progressBar;
    
    private PassportContract.Presenter passportPresenter;
    private User currentUser;
    private PassportInfo currentPassport;
    
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passport_citizen);
        
        // Get current user from Intent
        currentUser = (User) getIntent().getSerializableExtra("user");
        if (currentUser == null) {
            Log.e(TAG, "User data not provided to activity");
            finish();
            return;
        }
        
        // Initialize UI components
        initializeViews();
        
        // Initialize presenter
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        passportPresenter = new PassportPresenter(storagePresenter, this);
        
        // Load passport data
        showLoading();
        passportPresenter.loadPassports();
        displayPassport();
        progressBar.setVisibility(View.GONE);

        
        // Setup request button listener
        requestPassportButton.setOnClickListener(v -> handlePassportRequest());
    }
    
    /**
     * Initializes all the view components
     */
    private void initializeViews() {
        passportNumberView = findViewById(R.id.passport_number);
        passportFullNameView = findViewById(R.id.passport_full_name);
        passportNationalityView = findViewById(R.id.passport_nationality);
        passportDobView = findViewById(R.id.passport_dob);
        passportIssueDateView = findViewById(R.id.passport_issue_date);
        passportExpiryDateView = findViewById(R.id.passport_expiry_date);
        passportStatusView = findViewById(R.id.passport_status);
        requestPassportButton = findViewById(R.id.btn_request_passport);
        progressBar = findViewById(R.id.progressBar);
    }
    
    /**
     * Displays the user's passport information or shows "No passport found" if none exists
     */
    private void displayPassport() {
        List<PassportInfo> allPassports = passportPresenter.getAllPassports();

        if(currentPassport != null) {
            refreshPassportView();
            return;
        }
        
        // Find passport for current user
        currentPassport = null;
        for (PassportInfo passport : allPassports) {
            if (passport.getPersonalIdentityNumber().equals(currentUser.getPersonalIdentityNumber())) {
                currentPassport = passport;
                break;
            }
        }
        
        if (currentPassport != null) {
            refreshPassportView();
        } else {
            // No passport found
            passportNumberView.setText("-");
            passportFullNameView.setText("-");
            passportNationalityView.setText("-");
            passportDobView.setText("-");
            passportIssueDateView.setText("-");
            passportExpiryDateView.setText("-");
            passportStatusView.setText(R.string.passport_not_found);
            passportStatusView.setTextColor(getResources().getColor(android.R.color.darker_gray, null));
        }
    }

    private void refreshPassportView() {
        passportNumberView.setText(currentPassport.getPassportNumber());
        passportFullNameView.setText(String.format("%s %s", currentPassport.getFirstName(), currentPassport.getLastName()));
        passportNationalityView.setText(currentPassport.getNationality());
        passportDobView.setText(currentPassport.getDateOfBirth());
        passportIssueDateView.setText(currentPassport.getIssueDate());
        passportExpiryDateView.setText(currentPassport.getExpiryDate());

        // Check if passport is expired
        boolean isExpired = isPassportExpired(currentPassport.getExpiryDate());
        if (isExpired) {
            passportStatusView.setText(R.string.passport_expired);
            passportStatusView.setTextColor(getResources().getColor(android.R.color.holo_red_dark, null));
        } else {
            passportStatusView.setText(R.string.passport_valid);
            passportStatusView.setTextColor(getResources().getColor(android.R.color.holo_green_dark, null));
        }
    }
    
    /**
     * Handles passport renewal request
     * Checks if user's passport has expired before allowing renewal
     */
    private void handlePassportRequest() {
        if (currentPassport == null) {
            // User has no passport, allow them to request one
            showPassportApplicationSuccessDialog();
            return;
        }
        
        // Check if passport is expired
        boolean isExpired = isPassportExpired(currentPassport.getExpiryDate());
        if (isExpired) {
            requestNewPassport();
            displayPassport();
            showPassportApplicationSuccessDialog();
        } else {
            showPassportNotNeededDialog();
        }
    }

    private void requestNewPassport() {
        currentPassport.setIssueDate(LocalDate.now().format(dateFormatter));
        currentPassport.setExpiryDate(LocalDate.now().plusYears(10).format(dateFormatter));
        // Do not actually update the passport, just simulate the update
        // passportPresenter.updatePassport(currentPassport);
        displayPassport();
        showUpdateSuccess();
    }
    
    /**
     * Checks if a passport is expired based on its expiry date
     * 
     * @param expiryDateStr The passport expiry date string in ISO format (yyyy-MM-dd)
     * @return true if passport is expired, false otherwise
     */
    private boolean isPassportExpired(String expiryDateStr) {
        try {
            LocalDate expiryDate = LocalDate.parse(expiryDateStr, dateFormatter);
            LocalDate today = LocalDate.now();
            return today.isAfter(expiryDate);
        } catch (DateTimeParseException e) {
            Log.e(TAG, "Error parsing expiry date: " + expiryDateStr, e);
            return false; // Default to not expired if date format is invalid
        }
    }
    
    /**
     * Shows a dialog informing the user their passport application was successful
     */
    private void showPassportApplicationSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.request_new_passport)
                .setMessage(R.string.passport_application_success)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }
    
    /**
     * Shows a dialog informing the user they don't need a new passport
     */
    private void showPassportNotNeededDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.request_new_passport)
                .setMessage(R.string.passport_application_not_needed)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (passportPresenter != null) {
            passportPresenter.detachView();
        }
    }
    
    // PassportContract.View implementation methods
    
    @Override
    public void displayPassportsInfo(List<PassportInfo> passports) {
        // We handle this in refreshPassportDisplay() instead
        progressBar.setVisibility(View.GONE);
        displayPassport();
    }

    @Override
    public void showUpdateSuccess() {
        Toast.makeText(this, "Update successful", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showUpdateFailure(String message) {
        Toast.makeText(this, "Update failed: " + message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showDeleteSuccess() {
        Toast.makeText(this, "Delete successful", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showDeleteFailure(String message) {
        Toast.makeText(this, "Delete failed: " + message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    public void showLoadingError(String message) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, getString(R.string.error_loading_passport) + ": " + message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showPageNumber(int pageNumber) {
        // Not used in this view
    }

    @Override
    public String getSearchQuery() {
        // Not used in this view
        return "";
    }
} 