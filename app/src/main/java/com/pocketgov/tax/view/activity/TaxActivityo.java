package com.pocketgov.tax.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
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
import com.pocketgov.aiassitant.view.activity.AiAssistantActivity;
import com.pocketgov.authentication.model.User;
import com.pocketgov.tax.util.TaxTestDataUtil;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.tax.model.Tax;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.tax.presenter.TaxPresenter;
import com.pocketgov.tax.util.TaxContract;
import com.pocketgov.tax.view.adapter.TaxListViewAdapter;
import com.pocketgov.util.DraggableFloatingActionButton;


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

public class TaxActivityo extends AppCompatActivity implements TaxContract.View {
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

    // Filter controls
    private Spinner expiryStatusSpinner;
    private Button taxYearButton,clearTaxYearButton;

    // Filter state
    private Integer taxYear = null;
    //private String expiryStatus = null;
    private String sortField = null;
    private boolean sortAscending = true;
    private int currentPage = 0; // Start from page 0 internally
    private int totalPages;
    private int selectedRow = -1;
    private List<TaxInfo> displayedData = new ArrayList<>(); // Holds currently displayed data (either full or search results)
    // Handler and Runnable for periodic update
    private Handler updateHandler;
    private Runnable updateRunnable;
    private final Random random = new Random();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    private ProgressBar progressBar; // Loading indicator
    private List<TaxInfo> cachedTaxInfos = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tax);

        // Initialize UI components
        recyclerView = findViewById(R.id.idRecyclerView);
        pageText = findViewById(R.id.pageNumberText);
        prevButton = findViewById(R.id.prevPageBtn);
        nextButton = findViewById(R.id.nextPageBtn);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        progressBar = findViewById(R.id.progressBar); // Bind loading indicator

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
            performSearch();
        });

        // Show loading indicator
        showLoading();

        // Initialize presenter
        taxPresenter = new TaxPresenter(storagePresenter,this);



        // Use background thread for time-consuming operations
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // Background thread: initialize test data (time-consuming operation)
            TaxTestDataUtil.initializeTestData(storagePresenter);

            // Get data
            List<TaxInfo> taxInfos = taxPresenter.loadAllTaxInfos();

            // Switch back to main thread to update UI
            runOnUiThread(() -> {
                displayTaxInfo(taxInfos);

               /* // Initialize and start periodic update task
                updateHandler = new Handler(Looper.getMainLooper());
                updateRunnable = new Runnable() {
                    @Override
                    public void run() {
                        addNewMockTaxData();
                        // Schedule next run
                        updateHandler.postDelayed(this, UPDATE_INTERVAL_MS);
                    }
                };*/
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
                Log.e("TaxActivityo", "Details button clicked for invalid index: " + actualDataIndex + " (flat position: " + position + ")");
            }
        });

        // Set up AI assistant floating button click event
        DraggableFloatingActionButton fabAiAssistant = findViewById(R.id.fabAiAssistant);
        TextView fabAiText = findViewById(R.id.fabAiText);

        // Set following text
        fabAiAssistant.setFollowingTextView(fabAiText);

        fabAiAssistant.setOnClickListener(v -> openAiAssistant());
    }



    /**
     * Initializes all filter control UI elements
     */
    private void initFilterControls() {
        // Initialize expiry status dropdown
       // expiryStatusSpinner = findViewById(R.id.expiryStatusSpinner);
        //String[] expiryStatuses = {"All", "Expired", "Unexpired"};
        /*ArrayAdapter<String> expiryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, expiryStatuses);*/
       /* expiryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expiryStatusSpinner.setAdapter(expiryAdapter);
        expiryStatusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    expiryStatus = null;
                } else if (position == 1) {
                    expiryStatus = "expired";
                } else {
                    expiryStatus = "unexpired";
                }
                performSearch();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                expiryStatus = null;
            }
        });
*/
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
     * Adds a new randomly generated passport to the data
     */
    private void addNewMockTaxData() {
        // Only add one random passport
        TaxInfo randomTax = createRandomTax();

        // Create a list with just one passport
        List<TaxInfo> newTaxInfos = Collections.singletonList(randomTax);

        // Update passport list
        for(int i = 0; i < newTaxInfos.size();i++){
            taxPresenter.updateTaxInfo(newTaxInfos.get(i));
        }
        // Retrieve all passports and display
        List<TaxInfo> updatedTaxInfos = taxPresenter.loadAllTaxInfos();
        runOnUiThread(() -> displayTaxInfo(updatedTaxInfos));
    }
    /**
     * Opens the file chooser for uploading documents
     */
    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_CODE_UPLOAD_FILE);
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
        //int currentYear = Year.now().getValue();
        String year = String.valueOf(random.nextInt(currentYear - 2000 + 1) + 2000);      // 年份 2000 ~ 当前年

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
     * Shows a year picker dialog
     *
     * @param listener Callback for when a year is selected
     */
    private void showYearPicker(OnYearSelectedListener listener) {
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
     * Performs a search based on the current filter criteria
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
                //TODO:
                searchResult = taxPresenter.getFilteredTaxInfos(processedQuery, cachedTaxInfos);
                if (searchResult.isEmpty()) {
                    message = "No results found for: " + originalQuery;
                } else {
                    message = "Found " + searchResult.size() + " results for: " + originalQuery;
                }
            }

            // Search complete, return to main thread to update UI
            final List<TaxInfo> finalResult = searchResult;
            final String finalMessage = message;
            runOnUiThread(() -> {
                // Update UI with results
                displayTaxInfo(finalResult);
                Toast.makeText(TaxActivityo.this, finalMessage, Toast.LENGTH_SHORT).show();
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

        // Add birth date search conditions
        if (taxYear != null) {
            queryBuilder.append(" @");
            if (taxYear != null) {
                queryBuilder.append(taxYear);
            }

            queryBuilder.append("+yearOfTax");
        }

        // Add sort conditions
        if (sortField != null) {
            queryBuilder.append(" #").append(sortAscending ? "asc" : "desc").append("+").append(sortField);
        }

        return queryBuilder.toString().trim();
    }


    @Override
    public void displayTaxInfo(List<TaxInfo> taxInfos) {
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        if (getSearchQuery() != null && !getSearchQuery().isEmpty()) {
            // If search is active, update displayedData with filtered results
            List<TaxInfo> result = taxPresenter.getFilteredTaxInfos(getSearchQuery(), cachedTaxInfos);
            displayedData = new ArrayList<>(result);
        } else {
            // Otherwise, show all passports
            displayedData = new ArrayList<>(taxInfos);
        }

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
    /**
     * Updates the display with current page data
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
                "Tax Year: " + taxInfo.getYear().toString();

        builder.setMessage(details);
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    /**
     * Opens the AI assistant and passes passport data
     */
    private void openAiAssistant() {
        try {
            // Create Intent and pass tax data identifier
            Intent intent = new Intent(this, AiAssistantActivity.class);
            intent.putExtra("extra_context_json", "user_tax_collection");

            // Start AI Assistant Activity
            startActivity(intent);
        } catch (Exception e) {
            Log.e("TaxActivityo", "Error opening AI assistant", e);
            Toast.makeText(this, "Cannot open AI assistant: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void showLoading() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    public String getSearchQuery() {
        if (searchEditText != null) {
            return searchEditText.getText().toString().trim();
        }
        return "";
    }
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
     * Interface for year selection callback
     */
    interface OnYearSelectedListener {
        void onYearSelected(int year);
    }
}
