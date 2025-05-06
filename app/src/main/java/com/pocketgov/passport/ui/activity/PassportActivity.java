package com.pocketgov.passport.ui.activity;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.passport.util.PassportTestDataUtil;
import com.pocketgov.search.SearchContract;
import com.pocketgov.search.model.engine.SearchEngineFactory;
import com.pocketgov.search.presenter.SearchPresenter;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.passport.ui.adapter.IDListViewAdapter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * PassportActivity handles user interface for passport infromation display.
 * It implements PassportContract.View to interact with the presenter.
 *
 * @author Junling Yu
 * @author Zerun Li
 */
public class PassportActivity extends AppCompatActivity implements PassportContract.View, SearchContract.View<PassportInfo> {

    private RecyclerView recyclerView;
    private TextView pageText;
    private Button prevButton, nextButton, searchButton;
    private EditText searchEditText;
    private PassportContract.Presenter passportPresenter;
    private SearchContract.Presenter<PassportInfo> searchPresenter;
    private IDListViewAdapter adapter;
    private int currentPage = 0; // Start from page 0 internally
    private int totalPages;
    private final int pageSize = 10;
    private List<PassportInfo> fullData = new ArrayList<>(); // Holds all data loaded
    private List<PassportInfo> displayedData = new ArrayList<>(); // Holds currently displayed data (either full or search results)
    private boolean isShowingSearchResults = false; // Flag to track if search results are displayed
    private static final int REQUEST_CODE_UPLOAD_FILE = 1001;
    private int selectedRow = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passport);

        recyclerView = findViewById(R.id.idRecyclerView);
        pageText = findViewById(R.id.pageNumberText);
        prevButton = findViewById(R.id.prevPageBtn);
        nextButton = findViewById(R.id.nextPageBtn);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        User user = (User) getIntent().getSerializableExtra("user");
        // Initialize adapter with displayedData
        adapter = new IDListViewAdapter(displayedData, user.getUserIdentity().name());
        recyclerView.setAdapter(adapter);

        // Instantiate StoragePresenter (Consider dependency injection)
        StoragePresenter<List<PassportInfo>> storagePresenter = new StoragePresenter<>();

        PassportTestDataUtil.initializeTestData(storagePresenter);

        // Instantiate the Presenter, passing the View (this activity)
        passportPresenter = new PassportPresenter(storagePresenter, this);

        // Instantiate the Search Presenter
        searchPresenter = new SearchPresenter<>(this, SearchEngineFactory.forPassport());

        // Ask the presenter to load the data
        passportPresenter.loadPassports();

        // Setup button listeners
        prevButton.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                updatePageDisplay();
            }
        });
        nextButton.setOnClickListener(v -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                updatePageDisplay();
            }
        });

        searchButton.setOnClickListener(v -> {
            String keyword = getSearchKeyword();
            if (keyword.isEmpty()) {
                // If search is cleared, show all data again
                isShowingSearchResults = false;
                displayedData = new ArrayList<>(fullData);
                updatePageDisplay();
                Toast.makeText(this, "Showing all passports", Toast.LENGTH_SHORT).show();
            } else {
                // Perform search using the full dataset
                searchPresenter.performSearch(keyword, fullData);

            }
        });

        // File upload feature in the fourth column
        adapter.setUploadCallback(position -> {
            selectedRow = position / 4;
            openFileChooser();
        });

        adapter.setDetailsCallback(position -> {
            int dataIndex = (position - 4) / 4;
            if (dataIndex >= 0 && dataIndex < displayedData.size()) {
                PassportInfo info = displayedData.get(dataIndex);
                showPassportDetailsDialog(info);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detach views
        passportPresenter.detachView();
        searchPresenter.detachView();
    }

    // --- PassportContract.View Implementation --- //

    @Override
    public void showPassports(List<PassportInfo> passports) {
        this.fullData = new ArrayList<>(passports); // Update the full data copy
        // If not currently showing search results, update displayed data
        if (!isShowingSearchResults) {
            this.displayedData = new ArrayList<>(fullData);
            this.totalPages = (int) Math.ceil((double) displayedData.size() / pageSize);
            // Reset to first page or maintain current page if valid
            if (currentPage >= totalPages && totalPages > 0) {
                currentPage = totalPages - 1;
            } else if (totalPages == 0) {
                currentPage = 0;
            }
            updatePageDisplay();
        }
    }

    @Override
    public void showUpdateSuccess() {
        Toast.makeText(this, "Passport(s) updated successfully", Toast.LENGTH_SHORT).show();
        passportPresenter.loadPassports();
    }

    @Override
    public void showUpdateFailure(String message) {
        Toast.makeText(this, "Update failed: " + message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showDeleteSuccess() {
        Toast.makeText(this, "Passport deleted successfully", Toast.LENGTH_SHORT).show();
        // Trigger a reload to reflect the deletion
        // This will also clear search results if they were shown
        isShowingSearchResults = false;
        passportPresenter.loadPassports();
    }

    @Override
    public void showDeleteFailure(String message) {
        Toast.makeText(this, "Deletion failed: " + message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showLoadingError(String message) {
        Toast.makeText(this, "Error loading passports: " + message, Toast.LENGTH_LONG).show();
        fullData.clear();
        displayedData.clear();
        isShowingSearchResults = false;
        updatePageDisplay(); // Update display to show empty state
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

    // --- SearchContract.View<PassportInfo> Implementation --- //

    @Override
    public void showSearchResults(List<PassportInfo> results) {
        isShowingSearchResults = true;
        displayedData = new ArrayList<>(results);
        currentPage = 0; // Reset to first page for search results
        totalPages = (int) Math.ceil((double) displayedData.size() / pageSize);
        updatePageDisplay();
        Toast.makeText(this, results.size() + " results found", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showSearchError(List<PassportInfo> results, List<String> errors) {
        isShowingSearchResults = true;
        displayedData = new ArrayList<>(results);
        currentPage = 0; // Reset to first page for search results
        totalPages = (int) Math.ceil((double) displayedData.size() / pageSize);
        updatePageDisplay();
        Toast.makeText(this, results.size() + " results found", Toast.LENGTH_SHORT).show();
        for (String error : errors) {
            Toast.makeText(this, "Search Error: " + error, Toast.LENGTH_LONG).show();
        }
        // Optionally clear results or keep the previous view
        // isShowingSearchResults = false; // Decide if error should clear results
        // displayedData = new ArrayList<>(fullData);
        // updatePageDisplay();
    }

    @Override
    public void showSearchEmpty(List<String> message) {
        Toast.makeText(this, "Search Error: " + message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showEmptyQueryMessage() {
        // This case is handled in the searchButton listener now
        // Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
    }


    // --- Helper Methods --- //

    /**
     * Updates the RecyclerView to show the current page's data based on displayedData.
     */
    private void updatePageDisplay() {
        // Use displayedData for pagination and adapter
        if (displayedData.isEmpty()) {
            adapter.updateData(new ArrayList<>());
            totalPages = 0;
            currentPage = 0;
            showPageNumber(0); // Show Page 0/0
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
            return;
        }

        // Recalculate total pages based on displayedData
        totalPages = (int) Math.ceil((double) displayedData.size() / pageSize);
        // Ensure currentPage is valid for the potentially new totalPages
        if (currentPage >= totalPages && totalPages > 0) {
            currentPage = totalPages - 1;
        } else if (currentPage < 0) {
            currentPage = 0;
        }

        int fromIndex = currentPage * pageSize;
        // Ensure fromIndex is valid after potential currentPage adjustment
        if (fromIndex >= displayedData.size() && !displayedData.isEmpty()) {
            currentPage = Math.max(0, totalPages - 1); // Go to last valid page
            fromIndex = currentPage * pageSize;
        }
        // Ensure fromIndex is not negative if list becomes empty during operations
        fromIndex = Math.max(0, fromIndex);

        int toIndex = Math.min(fromIndex + pageSize, displayedData.size());

        // Ensure indices are valid before subList
        if (fromIndex > toIndex || fromIndex < 0 || toIndex > displayedData.size()) {
            Log.e("PassportActivity", "Invalid indices for subList: from=" + fromIndex + ", to=" + toIndex + ", size=" + displayedData.size());
            // Handle error case, maybe show empty list
            adapter.updateData(new ArrayList<>());
            showPageNumber(0);
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
            return;
        }

        List<PassportInfo> pageData = displayedData.subList(fromIndex, toIndex);
        adapter.updateData(pageData);
        showPageNumber(currentPage + 1); // Display 1-based page number

        // Update button states based on current page and total pages of displayedData
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled(currentPage < totalPages - 1);
    }

    /**
     *  Open Android file chooser
     */
    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Files"), REQUEST_CODE_UPLOAD_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_UPLOAD_FILE && resultCode == RESULT_OK && data != null) {
            Uri fileUri = data.getData();
            saveFileToAppFolder(fileUri);
        }
    }

    /**
     * Saves the file selected by the user (via system file picker) into the app's internal sandboxed "uploads" directory.
     *
     * @param uri The URI of the selected file.
     */
    private void saveFileToAppFolder(Uri uri) {
        try {
            // Open an input stream to read the contents of the selected file
            InputStream in = getContentResolver().openInputStream(uri);

            // TODO change to minio directory
            // Create (if not exists) the app-specific directory named "uploads"
            File destDir = new File(getExternalFilesDir(null), "uploads");
            if (!destDir.exists()) destDir.mkdirs(); // Ensure the directory exists

            // Extract the file name from the URI
            String fileName = getFileName(uri);

            // Define the destination file path within the uploads folder
            File destFile = new File(destDir, fileName);

            // Open an output stream to write the file into the destination location
            OutputStream out = new FileOutputStream(destFile);

            // Create a buffer and copy data from input to output stream
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }

            // Close the input and output streams
            in.close();
            out.close();

            // Notify the user of successful upload with the file path
            Toast.makeText(this, "File successfully uploaded to: " + destFile.getAbsolutePath(), Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            // Handle any exception during file operation and notify the user
            e.printStackTrace();
            Toast.makeText(this, "File upload failure: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst() && cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME) >= 0) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    result = cursor.getString(index);
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private void showPassportDetailsDialog(PassportInfo passportInfo) {
        String message = "First Name: " + passportInfo.getFirstName() + "\n" +
                "Last Name: " + passportInfo.getLastName() + "\n" +
                "Passport No.: " + passportInfo.getPassportNumber() + "\n" +
                "Nationality: " + passportInfo.getNationality() + "\n" +
                "Date of Birth: " + passportInfo.getDateOfBirth() + "\n" +
                "Issue Date: " + passportInfo.getIssueDate() + "\n" +
                "Expiry Date: " + passportInfo.getExpiryDate();

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Passport Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

}
