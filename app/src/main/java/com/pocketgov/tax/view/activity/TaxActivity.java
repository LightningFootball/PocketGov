package com.pocketgov.tax.view.activity;

import static androidx.databinding.DataBindingUtil.setContentView;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.tax.model.Tax;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.tax.presenter.TaxPresenter;
import com.pocketgov.tax.util.TaxContract;
import com.pocketgov.tax.util.TaxTestDataUtil;
import com.pocketgov.tax.view.adapter.TaxListViewAdapter;

import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * TaxActivity is the main UI class for displaying, filtering, and managing tax record data (TaxInfo) in the PocketGov app.
 *
 * Features:
 * - Initializes and displays a paginated grid view of tax records using RecyclerView.
 * - Supports dynamic search and filtering by tax year and keyword input.
 * - Allows file uploads related to tax records.
 * - Automatically updates tax data at regular intervals with simulated/mock entries.
 * - Provides sorting, pagination, and details view for each tax record.
 *
 * Responsibilities:
 * - Coordinates with the TaxPresenter for data loading, filtering, and updates via the TaxContract.View interface.
 * - Manages UI interactions, including search, pagination, year filter selection, file uploads, and detailed view dialogs.
 * - Handles lifecycle-safe background operations using ExecutorService and UI updates on the main thread.
 *
 * This activity serves as the central interaction point for users managing tax data in the application.
 *
 * @author Ying Chang @u7905019
 */
public class TaxActivity extends AppCompatActivity implements TaxContract.View  {
    // File upload handling
    private static final int REQUEST_CODE_UPLOAD_FILE = 1001;
    private static final long UPDATE_INTERVAL_MS = 100000;
    private final int pageSize = 10;
    private Tax tax;
    private RecyclerView recyclerView;
    private TextView pageText;
    private Button prevButton, nextButton, searchButton;
    private EditText searchEditText;
    private TaxContract.Presenter taxPresenter;
    private TaxListViewAdapter adapter;
    private ProgressBar progressBar; // Loading indicator
    // Filter controls
    private Spinner expiryStatusSpinner;
    private Button taxYearButton,clearTaxYearButton;

    // Filter state
    private Integer taxYear = null;
    //private String expiryStatus = null;
    private String sortField = null;
    private boolean sortAscending = true;
    // Start from page 0 internally
    private int currentPage = 0;
    private int totalPages;
    private int selectedRow = -1;
    private List<TaxInfo> displayedData = new ArrayList<>(); // Holds currently displayed data (either full or search results)
    // Handler and Runnable for periodic update
    private Handler updateHandler;
    private Runnable updateRunnable;
    private final Random random = new Random();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    private TaxContract.View view;

    private List<TaxInfo> cachedTaxInfos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the layout
        setContentView(R.layout.activity_tax);
        // Initialize UI components
        recyclerView = findViewById(R.id.idRecyclerView);
        pageText = findViewById(R.id.pageNumberText);
        prevButton = findViewById(R.id.prevPageBtn);
        nextButton = findViewById(R.id.nextPageBtn);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        // Bind loading indicator
        progressBar = findViewById(R.id.progressBar);
        // Initialize filter controls
        initFilterControls();

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();

        // Get current user from Intent
        User user = (User) getIntent().getSerializableExtra("user");

        // Initialize adapter with displayedData
        adapter = new TaxListViewAdapter(displayedData, user.getUserIdentity().name());
        recyclerView.setAdapter(adapter);

        // Set sort callback
        adapter.setSortCallback((field, ascending) -> {
            sortField = field;
            sortAscending = ascending;
           // performSearch();
        });

        // Show loading indicator
        showLoading();

        // Initialize presenter
        // Add view
        taxPresenter = new TaxPresenter(storagePresenter,this);// Use background thread for time-consuming operations
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // Background thread: initialize test data (time-consuming operation)
            TaxTestDataUtil.initializeTestData(storagePresenter);

            // Get data
            List<TaxInfo> taxInfos = taxPresenter.loadAllTaxInfos();
            cachedTaxInfos = taxInfos;

            // Switch back to main thread to update UI
            runOnUiThread(() -> {
                displayTaxInfo(taxInfos);

                // Initialize and start periodic update task
                updateHandler = new Handler(Looper.getMainLooper());
                updateRunnable = new Runnable() {
                    @Override
                    public void run() {
                        addNewMockTaxData();
                        // Schedule next run
                        updateHandler.postDelayed(this, UPDATE_INTERVAL_MS);
                    }
                };
                // Start first run
                updateHandler.post(updateRunnable);
            });
        });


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
            performSearch();
        });

        // File upload feature in the fourth column
        adapter.setUploadCallback(position -> {
            selectedRow = position / 4;
            openFileChooser();
        });

        adapter.setDetailsCallback(position -> {
            int dataIndex = (position - 4) / 4; // Adjust index based on header row
            // Calculate the actual index in the currently displayed page data
            int pageStartIndex = currentPage * pageSize;
            int actualDataIndex = pageStartIndex + dataIndex;

            if (actualDataIndex >= 0 && actualDataIndex < displayedData.size()) {
                TaxInfo info = displayedData.get(actualDataIndex);
                showTaxDetailsDialog(info);
            } else {
                Log.e("TaxActivity", "Details button clicked for invalid index: " + actualDataIndex + " (flat position: " + position + ")");
            }
        });

    }

    /**
     * Updates the page number display on the UI.
     *
     * @param pageNumber The current page index (0-based); displayed as 1-based in the UI.
     */
    @Override
    public void showPageNumber(int pageNumber) {
        if (pageText != null) {
            pageText.setText("Page " + (pageNumber + 1));
        }
    }

    @Override
    public void showAllTaxInfo(List<TaxInfo> taxInfos) {

    }

    @Override
    public void showFilteredTaxInfo(List<TaxInfo> taxInfos) {

    }

    @Override
    public void showSuccess(String message) {

    }

    @Override
    public void showError(String message) {

    }

    /**
     * Displays the given list of tax records in the UI.
     * Hides the loading indicator, stores the data for pagination, calculates total pages,
     * and updates the currently displayed page.
     *
     * @param taxInfos The list of TaxInfo records to be displayed.
     */
    @Override
    public void displayTaxInfo(List<TaxInfo> taxInfos) {
       /* String error = taxPresenter.getErrorResult();
        if(error!= null && !error.isEmpty()) {
            showLoadingError(error);
        }*/
        if (progressBar != null) progressBar.setVisibility(View.GONE);

        displayedData = new ArrayList<>(taxInfos);

        // Recalculate total pages based on the potentially updated full data
        this.totalPages = (int) Math.ceil((double) displayedData.size() / pageSize);
        // Reset to first page or maintain current page if valid
        if (currentPage >= totalPages && totalPages > 0) {
            currentPage = totalPages - 1;
        } else if (totalPages == 0) {
            currentPage = 0;
        }
        updatePageDisplay();

    }

    private void showLoadingError(String error) {
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
    }

    /**
     * Adds a new randomly generated passport to the data
     */
    private void addNewMockTaxData() {
        // Only add one random passport
        TaxInfo randomTax = createRandomTax();

        // Create a list with just one passport
        List<TaxInfo> newTaxInfos = Collections.singletonList(randomTax);

        // Update passport list
        taxPresenter.updateTaxInfo(newTaxInfos);

        // Retrieve all passports and display
        List<TaxInfo> updatedTaxInfos = taxPresenter.loadAllTaxInfos();
        runOnUiThread(() -> displayTaxInfo(updatedTaxInfos));
    }
    /**
     * Creates a random passport with mock data
     *
     * @return A randomly generated PassportInfo
     */
    private TaxInfo createRandomTax() {
        String[] taxPayerNames = {"John", "Jane", "Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah"};
        String[] taxPayerIds = {"TP001", "TP002", "TP003", "TP004", "TP005", "TP006", "TP007", "TP008", "TP009", "TP010"};
        int currentYear = Year.now().getValue();

        // 随机生成属性
        String taxPayerName = taxPayerNames[random.nextInt(taxPayerNames.length)];
        String taxPayerId = taxPayerIds[random.nextInt(taxPayerIds.length)];
        double incomeAmount = 5000 + (50000 - 5000) * random.nextDouble();        // 随机收入：5000 ~ 50000
        double deductionAmount = 500 + (10000 - 500) * random.nextDouble();      // 随机扣除：500 ~ 10000
        UUID recordId = UUID.randomUUID();
        UUID attachedFile = random.nextBoolean() ? UUID.randomUUID() : null;     // 可能有附件，也可能没有
        String year = String.valueOf(random.nextInt(currentYear - 2000 + 1) + 2000);      // 年份 2000 ~ 当前年
        //Year year = Year.of(2022);
        return new TaxInfo(
                recordId,
                taxPayerName,
                taxPayerId,
                incomeAmount,
                deductionAmount,
                attachedFile,
                year
        );
    }

    /**
     * Updates the UI to display only the data for the current page.
     * Handles pagination logic by calculating the appropriate sublist of tax records
     * to display based on the current page and page size.
     * Also updates the page number display and enables/disables pagination buttons.
     */
    private void updatePageDisplay() {
        if (displayedData.isEmpty()) {
            adapter.updateData(Collections.emptyList());
            showPageNumber(0);
            return;
        }

        // Logic for pagination
        int startIndex = currentPage * pageSize;
        int endIndex = Math.min(startIndex + pageSize, displayedData.size());
        List<TaxInfo> pageData = displayedData.subList(startIndex, endIndex);

        // Update adapter with the current page's data
        adapter.updateData(pageData);

        // Update pagination controls
        showPageNumber(currentPage);
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled(currentPage < totalPages - 1);
    }

    /**
     * Displays the progress bar to indicate that a loading or background task is in progress.
     * This is typically used to signal to the user that data is being fetched or processed.
     */
    @Override
    public void showLoading() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
    }

    /**
     * Retrieves the search query entered by the user in the search input field.
     * This method trims any leading or trailing whitespace from the input before returning the query string.
     *
     * @return The search query entered by the user, or an empty string if no input is provided.
     */
    @Override
    public String getSearchQuery() {
        if (searchEditText != null) {
            return searchEditText.getText().toString().trim();
        }
        return "";
    }

    /**
     * Displays a toast message indicating that an update operation was successful.
     * The message shown is "Update successful".
     */
    @Override
    public void showUpdateSuccess() {
        Toast.makeText(this, "Update successful", Toast.LENGTH_SHORT).show();
    }

    /**
     * Displays a toast message indicating that an update operation has failed.
     * The message includes the provided error message to explain the reason for failure.
     *
     * @param message The error message to display in the toast indicating the reason for the failure.
     */
    @Override
    public void showUpdateFailure(String message) {
        Toast.makeText(this, "Update failed: " + message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Initializes the filter controls for selecting and clearing the tax year filter.
     * Sets up click listeners for the tax year selection button and the clear button.
     * When the tax year button is clicked, a year picker dialog is shown, and the selected year is
     * applied as a filter.
     * When the clear button is clicked, the tax year filter is cleared and reset.
     */
    private void initFilterControls() {
        // Initialize birth date selection buttons
        taxYearButton = findViewById(R.id.taxYearButton);
        clearTaxYearButton = findViewById(R.id.clearTaxYearButton);

        taxYearButton.setOnClickListener(v -> showYearPicker(year -> {
            taxYear = year;
            updateYearButtonText(taxYearButton, year, "Y");
            performSearch();
        }));

        clearTaxYearButton.setOnClickListener(v -> {
            taxYear = null;
            taxYearButton.setText("Year");
            performSearch();
        });
    }

    /**
     * Performs a search operation based on the current search query and any active filters (e.g., tax year).
     * This method processes the query and fetches either all tax information or filtered results based on the query.
     * The search operation is performed in a background thread to avoid blocking the main UI thread.
     * Once the search completes, the UI is updated with the results, and a toast message is displayed to indicate the results.
     */
    private void performSearch() {
        final String originalQuery = getSearchQuery();
        final String processedQuery = buildSearchQuery(originalQuery);

        showLoading();

        ExecutorService searchExecutor = Executors.newSingleThreadExecutor();
        searchExecutor.execute(() -> {
            List<TaxInfo> searchResult;
            String message;

            if (processedQuery.isEmpty()) {
                // Get all passports
                searchResult = taxPresenter.loadAllTaxInfos();
                message = "Showing all taxInfos";
            } else {
                // Execute search
                Log.d("DEBUG", "processUuery="+processedQuery);
                searchResult = taxPresenter.getFilteredTaxInfos(processedQuery, cachedTaxInfos);
                if (searchResult.isEmpty()) {
                    message = "No results found for: " + processedQuery;
                } else {
                    message = "Found " + searchResult.size() + " results for: " + originalQuery+ " "
                    + processedQuery;
                }
            }

            // Search complete, return to main thread to update UI
            final List<TaxInfo> finalResult = searchResult;
            final String finalMessage = message;
            runOnUiThread(() -> {
                // Update UI with results
                displayTaxInfo(finalResult);
                //showFilteredTaxInfo();
                Toast.makeText(TaxActivity.this, finalMessage, Toast.LENGTH_SHORT).show();
            });
        });
    }

    /**
     * Builds a search query string based on all the filter criteria
     *
     * @param originalQuery The original text entered in the search box
     * @return A formatted search query string
     */
    private String buildSearchQuery(String originalQuery) {
        StringBuilder queryBuilder = new StringBuilder();

        // Process original query if not empty
        if (originalQuery != null && !originalQuery.trim().isEmpty()) {
            // Wrap input in parentheses if non-empty
            queryBuilder.append("(").append(originalQuery.trim()).append(")");
        }

        // Add tax year search conditions
        if (taxYear != null) {
            queryBuilder.append(" @");
            if (taxYear != null) {
                queryBuilder.append(taxYear);
            }else{
                Log.d("DEBUG", "taxYear = " + taxYear);
            }
            Log.d("DEBUG",queryBuilder.toString());

           queryBuilder.append("+year");
        }

        // Add sort conditions
        if (sortField != null) {
            queryBuilder.append(" #").append(sortAscending ? "asc" : "desc").append("+").append(sortField);
        }

        return queryBuilder.toString().trim();
    }


    /**
     * Shows a year picker dialog
     *
     * @param listener Callback for when a year is selected
     */
    private void showYearPicker(TaxActivity.OnYearSelectedListener listener) {
        final Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        // Create year list from 1900 to current year
        final String[] years = new String[currentYear - 1900 + 1];
        for (int i = 0; i <= currentYear - 1900; i++) {
            years[i] = String.valueOf(1900 + i);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Year")
                .setItems(years, (dialog, which) -> {
                    int selectedYear = Integer.parseInt(years[which]);
                    listener.onYearSelected(selectedYear);
                });
        builder.create().show();
    }

    /**
     * Updates the text of a date button
     *
     * @param button The button to update
     * @param value  The value to display
     * @param suffix The suffix to append (Y/M/D)
     */
    private void updateYearButtonText(Button button, int value, String suffix) {
        button.setText(value + suffix);
    }

    /**
     * Interface for year selection callback
     */
    interface OnYearSelectedListener {
        void onYearSelected(int year);
    }
    /**
     * Shows a dialog with tax record details
     *
     * @param taxInfo The tax record to show details for
     */
    private void showTaxDetailsDialog(TaxInfo taxInfo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Tax Record Details");

        String details = "Record ID: " + taxInfo.getRecordId() + "\n" +
                "Tax Payer Name: " + taxInfo.getTaxPayerName() + "\n" +
                "Tax Payer ID: " + taxInfo.getTaxPayerId() + "\n" +
                "Income Amount: $" + String.format("%.2f", taxInfo.getIncomeAmount()) + "\n" +
                "Deduction Amount: $" + String.format("%.2f", taxInfo.getDeductionAmount()) + "\n" +
                "Attached File ID: " + (taxInfo.getAttachedFile() != null ? taxInfo.getAttachedFile().toString() : "None") + "\n" +
                "Tax Year: " + taxInfo.getYear();

        builder.setMessage(details);
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
    /**
     * Opens the file chooser for uploading documents
     */
    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_CODE_UPLOAD_FILE);
    }
}
