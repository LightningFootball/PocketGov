package com.pocketgov.passport.view.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.passport.PassportContract; // Import the main contract
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.passport.util.PassportTestDataUtil;
import com.pocketgov.repository.datastructured.file.FileStorageConfig;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.storage.config.StorageConfig;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.passport.view.adapter.IDListViewAdapter;

import java.util.ArrayList;
import java.util.List;

// Implement the View interface from the contract
public class PassportActivity extends AppCompatActivity implements PassportContract.View {

    private RecyclerView recyclerView;
    private TextView pageText;
    private Button prevButton, nextButton, searchButton;
    private EditText searchEditText;
    private PassportContract.Presenter passportPresenter;
    private IDListViewAdapter adapter;

    private int currentPage = 0; // Start from page 0 internally
    private int totalPages;
    private final int pageSize = 10;
    private List<PassportInfo> fullData = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_id);

        recyclerView = findViewById(R.id.idRecyclerView);
        pageText = findViewById(R.id.pageNumberText);
        prevButton = findViewById(R.id.prevPageBtn);
        nextButton = findViewById(R.id.nextPageBtn);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));
        adapter = new IDListViewAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Storage initialization (should ideally be done elsewhere, e.g., Application class)
        StorageConfig.initialize(getApplicationContext());
        FileStorageConfig.initialize(getApplicationContext());
        MinioConfig.initialize(getApplicationContext());

        // Instantiate StoragePresenter (Consider dependency injection)
        StoragePresenter<List<PassportInfo>> storagePresenter = new StoragePresenter<>();

        PassportTestDataUtil.initializeTestData(storagePresenter);

        // Instantiate the Presenter, passing the View (this activity)
        passportPresenter = new PassportPresenter(storagePresenter, this);

        // Ask the presenter to load the data
        passportPresenter.loadPassports();

        // Setup button listeners
        prevButton.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                updatePageDisplay(); // Update display based on current page
            }
        });
        nextButton.setOnClickListener(v -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                updatePageDisplay(); // Update display based on current page
            }
        });

        // TODO: Implement search functionality
        // searchButton.setOnClickListener(v -> {
        //    String keyword = getSearchKeyword();
        //    // Call a search method on the presenter, e.g.:
        //    // passportPresenter.searchPassports(keyword);
        // });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detach the view when the activity is destroyed to prevent memory leaks
        passportPresenter.detachView();
    }

    // --- PassportContract.View Implementation --- //

    @Override
    public void showPassports(List<PassportInfo> passports) {
        this.fullData = new ArrayList<>(passports); // Update the local data copy
        this.totalPages = (int) Math.ceil((double) fullData.size() / pageSize);
        // Reset to first page or maintain current page if valid
        if (currentPage >= totalPages && totalPages > 0) {
            currentPage = totalPages - 1;
        } else if (totalPages == 0) {
            currentPage = 0;
        }
        updatePageDisplay(); // Refresh the RecyclerView and page number
    }

    @Override
    public void showUpdateSuccess() {
        Toast.makeText(this, "Passport(s) updated successfully", Toast.LENGTH_SHORT).show();
        // Optionally, trigger a reload
        // passportPresenter.loadPassports();
    }

    @Override
    public void showUpdateFailure(String message) {
        Toast.makeText(this, "Update failed: " + message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showDeleteSuccess() {
        Toast.makeText(this, "Passport deleted successfully", Toast.LENGTH_SHORT).show();
        // Trigger a reload to reflect the deletion
        passportPresenter.loadPassports();
    }

    @Override
    public void showDeleteFailure(String message) {
        Toast.makeText(this, "Deletion failed: " + message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showLoadingError(String message) {
        Toast.makeText(this, "Error loading passports: " + message, Toast.LENGTH_LONG).show();
        // Optionally clear the display or show an error state
        adapter.updateData(new ArrayList<>());
        pageText.setText("Error");
    }

    @Override
    public void showPageNumber(int pageNumber) {
        // This method is now primarily called by updatePageDisplay
        if (totalPages == 0) {
            pageText.setText("Page 0/0");
        } else {
            pageText.setText("Page " + pageNumber + "/" + totalPages);
        }
    }

    @Override
    public String getSearchKeyword() {
        return searchEditText.getText().toString().trim();
    }

    // --- Helper Methods --- //

    /**
     * Updates the RecyclerView to show the current page's data.
     */
    private void updatePageDisplay() {
        if (fullData.isEmpty()) {
            adapter.updateData(new ArrayList<>());
            totalPages = 0;
            currentPage = 0;
            showPageNumber(0); // Show Page 0/0
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
            return;
        }

        int fromIndex = currentPage * pageSize;
        // Ensure fromIndex is valid
        if (fromIndex >= fullData.size()) {
             currentPage = Math.max(0, totalPages - 1); // Go to last valid page
             fromIndex = currentPage * pageSize;
        }
        int toIndex = Math.min(fromIndex + pageSize, fullData.size());

        List<PassportInfo> pageData = fullData.subList(fromIndex, toIndex);
        adapter.updateData(pageData);
        showPageNumber(currentPage + 1); // Display 1-based page number

        // Update button states
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled(currentPage < totalPages - 1);
    }
}
