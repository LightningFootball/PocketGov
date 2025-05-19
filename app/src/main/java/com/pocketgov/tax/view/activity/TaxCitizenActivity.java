package com.pocketgov.tax.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.tax.presenter.TaxPresenter;
import com.pocketgov.tax.util.TaxContract;
import com.pocketgov.tax.view.adapter.TaxCardAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * TaxCitizenActivity displays tax information for regular citizens.
 * Citizens can view all their tax information records as a scrollable list of cards.
 *
 * @author Zerun Li @u8014096
 */
public class TaxCitizenActivity extends AppCompatActivity implements TaxContract.View {

    private static final String TAG = "TaxCitizenActivity";
    
    private RecyclerView recyclerView;
    private TextView emptyView;
    private ProgressBar progressBar;
    
    private TaxContract.Presenter taxPresenter;
    private User currentUser;
    private TaxCardAdapter adapter;
    private List<TaxInfo> userTaxInfoList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tax_citizen);
        
        // Get current user from Intent
        currentUser = (User) getIntent().getSerializableExtra("user");
        if (currentUser == null) {
            Log.e(TAG, "User data not provided to activity");
            finish();
            return;
        }
        
        // Initialize UI components
        initializeViews();
        
        // Initialize recycler view
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaxCardAdapter(this, userTaxInfoList);
        recyclerView.setAdapter(adapter);
        
        // Initialize presenter
        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();
        taxPresenter = new TaxPresenter(storagePresenter, this);
        
        // Load tax data
        showLoading();
        displayTaxInfo(taxPresenter.loadAllTaxInfos());
    }
    
    /**
     * Initializes all the view components
     */
    private void initializeViews() {
        recyclerView = findViewById(R.id.tax_recycler_view);
        emptyView = findViewById(R.id.empty_view);
        progressBar = findViewById(R.id.progressBar);
    }
    
    /**
     * Filters and displays the user's tax information records
     * 
     * @param allTaxInfos List of all tax information records in the system
     */
    private void displayUserTaxInfo(List<TaxInfo> allTaxInfos) {
        // Get user's personal identity number
        String personalIdNumber = currentUser.getPersonalIdentityNumber();
        Log.d(TAG, "Filtering tax info for user with personal ID: " + personalIdNumber);
        
        // Filter tax info records by the user's personal identity number
        userTaxInfoList.clear();
        userTaxInfoList.addAll(allTaxInfos.stream()
                .filter(taxInfo -> personalIdNumber.equals(taxInfo.getPersonalIdentityNumber()))
                .collect(Collectors.toList()));
        
        // Update UI based on whether we found any records
        if (userTaxInfoList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            Log.d(TAG, "No tax records found for user");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            adapter.notifyDataSetChanged();
            Log.d(TAG, "Found " + userTaxInfoList.size() + " tax records for user");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (taxPresenter != null) {
            taxPresenter.detachView();
        }
    }
    
    // TaxContract.View implementation methods
    
    @Override
    public void displayTaxInfo(List<TaxInfo> taxInfos) {
        progressBar.setVisibility(View.GONE);
        displayUserTaxInfo(taxInfos);
    }

    @Override
    public void showAllTaxInfo(List<TaxInfo> taxInfos) {
        progressBar.setVisibility(View.GONE);
        displayUserTaxInfo(taxInfos);
    }

    @Override
    public void showFilteredTaxInfo(List<TaxInfo> taxInfos) {
        progressBar.setVisibility(View.GONE);
        displayUserTaxInfo(taxInfos);
    }

    @Override
    public void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showError(String message) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        Log.e(TAG, "Error: " + message);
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
    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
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