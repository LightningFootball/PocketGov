package com.pocketgov.passport.view.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.aiassitant.view.activity.AiAssistantActivity;
import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.passport.util.PassportTestDataUtil;
import com.pocketgov.search.SearchContract;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.passport.view.adapter.IDListViewAdapter;
import com.pocketgov.util.DraggableFloatingActionButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PassportActivity handles user interface for passport information display.
 * It implements PassportContract.View to interact with the presenter.
 * Features include:
 * - Displaying a paginated list of passports
 * - Filtering passports by various criteria
 * - Sorting passport data
 * - Viewing passport details
 * - File upload functionality
 * - AI assistant integration
 *
 * @author Zerun Li @u8014096
 * @author Junling Yu @u8013765
 */
public class PassportActivity extends AppCompatActivity implements PassportContract.View {

    private RecyclerView recyclerView;
    private TextView pageText;
    private Button prevButton, nextButton, searchButton;
    private EditText searchEditText;
    private PassportContract.Presenter passportPresenter;
    private SearchContract.Presenter<PassportInfo> searchPresenter;
    private IDListViewAdapter adapter;

    // Filter controls
    private Spinner expiryStatusSpinner;
    private Button birthYearButton, birthMonthButton, birthDayButton, clearBirthDateButton;
    private Button issueYearButton, issueMonthButton, issueDayButton, clearIssueDateButton;
    private Button expiryYearButton, expiryMonthButton, expiryDayButton, clearExpiryDateButton;
    
    // Filter state
    private Integer birthYear = null, birthMonth = null, birthDay = null;
    private Integer issueYear = null, issueMonth = null, issueDay = null;
    private Integer expiryYear = null, expiryMonth = null, expiryDay = null;
    private String expiryStatus = null;
    private String sortField = null;
    private boolean sortAscending = true;

    private int currentPage = 0; // Start from page 0 internally
    private int totalPages;
    private final int pageSize = 10;

    // File upload handling
    private static final int REQUEST_CODE_UPLOAD_FILE = 1001;
    private int selectedRow = -1;

    private List<PassportInfo> displayedData = new ArrayList<>(); // Holds currently displayed data (either full or search results)

    // Handler and Runnable for periodic update
    private Handler updateHandler;
    private Runnable updateRunnable;
    private static final long UPDATE_INTERVAL_MS = 100000;
    private Random random = new Random();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    private ProgressBar progressBar; // Loading indicator

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passport);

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
        adapter = new IDListViewAdapter(displayedData, user.getUserIdentity().name());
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
        passportPresenter = new PassportPresenter(storagePresenter, this);

        // Use background thread for time-consuming operations
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // Background thread: initialize test data (time-consuming operation)
            PassportTestDataUtil.initializeTestData(storagePresenter);
            
            // Get data
            List<PassportInfo> passports = passportPresenter.getAllPassports();
            
            // Switch back to main thread to update UI
            runOnUiThread(() -> {
                displayPassportsInfo(passports);
                
                // Initialize and start periodic update task
                updateHandler = new Handler(Looper.getMainLooper());
                updateRunnable = new Runnable() {
                    @Override
                    public void run() {
                        addNewMockPassportData();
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
                PassportInfo info = displayedData.get(actualDataIndex);
                showPassportDetailsDialog(info);
            } else {
                Log.e("PassportActivity", "Details button clicked for invalid index: " + actualDataIndex + " (flat position: " + position + ")");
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
        expiryStatusSpinner = findViewById(R.id.expiryStatusSpinner);
        String[] expiryStatuses = {"All", "Expired", "Unexpired"};
        ArrayAdapter<String> expiryAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, expiryStatuses);
        expiryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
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
        
        // Initialize birth date selection buttons
        birthYearButton = findViewById(R.id.birthYearButton);
        birthMonthButton = findViewById(R.id.birthMonthButton);
        birthDayButton = findViewById(R.id.birthDayButton);
        clearBirthDateButton = findViewById(R.id.clearBirthDateButton);
        
        birthYearButton.setOnClickListener(v -> showYearPicker(year -> {
            birthYear = year;
            updateDateButtonText(birthYearButton, year, "Y");
            performSearch();
        }));
        
        birthMonthButton.setOnClickListener(v -> showMonthPicker(month -> {
            birthMonth = month;
            updateDateButtonText(birthMonthButton, month, "M");
            performSearch();
        }));
        
        birthDayButton.setOnClickListener(v -> showDayPicker(day -> {
            birthDay = day;
            updateDateButtonText(birthDayButton, day, "D");
            performSearch();
        }));
        
        clearBirthDateButton.setOnClickListener(v -> {
            birthYear = null;
            birthMonth = null;
            birthDay = null;
            birthYearButton.setText("Year");
            birthMonthButton.setText("Month");
            birthDayButton.setText("Day");
            performSearch();
        });
        
        // Initialize issue date selection buttons
        issueYearButton = findViewById(R.id.issueYearButton);
        issueMonthButton = findViewById(R.id.issueMonthButton);
        issueDayButton = findViewById(R.id.issueDayButton);
        clearIssueDateButton = findViewById(R.id.clearIssueDateButton);
        
        issueYearButton.setOnClickListener(v -> showYearPicker(year -> {
            issueYear = year;
            updateDateButtonText(issueYearButton, year, "Y");
            performSearch();
        }));
        
        issueMonthButton.setOnClickListener(v -> showMonthPicker(month -> {
            issueMonth = month;
            updateDateButtonText(issueMonthButton, month, "M");
            performSearch();
        }));
        
        issueDayButton.setOnClickListener(v -> showDayPicker(day -> {
            issueDay = day;
            updateDateButtonText(issueDayButton, day, "D");
            performSearch();
        }));
        
        clearIssueDateButton.setOnClickListener(v -> {
            issueYear = null;
            issueMonth = null;
            issueDay = null;
            issueYearButton.setText("Year");
            issueMonthButton.setText("Month");
            issueDayButton.setText("Day");
            performSearch();
        });
        
        // Initialize expiry date selection buttons
        expiryYearButton = findViewById(R.id.expiryYearButton);
        expiryMonthButton = findViewById(R.id.expiryMonthButton);
        expiryDayButton = findViewById(R.id.expiryDayButton);
        clearExpiryDateButton = findViewById(R.id.clearExpiryDateButton);
        
        expiryYearButton.setOnClickListener(v -> showYearPicker(year -> {
            expiryYear = year;
            updateDateButtonText(expiryYearButton, year, "Y");
            performSearch();
        }));
        
        expiryMonthButton.setOnClickListener(v -> showMonthPicker(month -> {
            expiryMonth = month;
            updateDateButtonText(expiryMonthButton, month, "M");
            performSearch();
        }));
        
        expiryDayButton.setOnClickListener(v -> showDayPicker(day -> {
            expiryDay = day;
            updateDateButtonText(expiryDayButton, day, "D");
            performSearch();
        }));
        
        clearExpiryDateButton.setOnClickListener(v -> {
            expiryYear = null;
            expiryMonth = null;
            expiryDay = null;
            expiryYearButton.setText("Year");
            expiryMonthButton.setText("Month");
            expiryDayButton.setText("Day");
            performSearch();
        });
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
        for(int i = 0; i <= currentYear - 1900; i++) {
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
     * Shows a month picker dialog
     * 
     * @param listener Callback for when a month is selected
     */
    private void showMonthPicker(OnMonthSelectedListener listener) {
        final String[] months = new String[12];
        for(int i = 0; i < 12; i++) {
            months[i] = String.valueOf(i + 1);
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Month")
                .setItems(months, (dialog, which) -> {
                    int selectedMonth = Integer.parseInt(months[which]);
                    listener.onMonthSelected(selectedMonth);
                });
        builder.create().show();
    }
    
    /**
     * Shows a day picker dialog
     * 
     * @param listener Callback for when a day is selected
     */
    private void showDayPicker(OnDaySelectedListener listener) {
        final String[] days = new String[31];
        for(int i = 0; i < 31; i++) {
            days[i] = String.valueOf(i + 1);
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Day")
                .setItems(days, (dialog, which) -> {
                    int selectedDay = Integer.parseInt(days[which]);
                    listener.onDaySelected(selectedDay);
                });
        builder.create().show();
    }
    
    /**
     * Updates the text of a date button
     * 
     * @param button The button to update
     * @param value The value to display
     * @param suffix The suffix to append (Y/M/D)
     */
    private void updateDateButtonText(Button button, int value, String suffix) {
        button.setText(value + suffix);
    }
    
    /**
     * Interface for year selection callback
     */
    interface OnYearSelectedListener {
        void onYearSelected(int year);
    }
    
    /**
     * Interface for month selection callback
     */
    interface OnMonthSelectedListener {
        void onMonthSelected(int month);
    }
    
    /**
     * Interface for day selection callback
     */
    interface OnDaySelectedListener {
        void onDaySelected(int day);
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
            List<PassportInfo> searchResult;
            String message;
            
            if (processedQuery.isEmpty()) {
                // Get all passports
                searchResult = passportPresenter.getAllPassports();
                message = "Showing all passports";
            } else {
                // Execute search
                searchResult = passportPresenter.getFilteredPassports(processedQuery);
                if (searchResult.isEmpty()) {
                    message = "No results found for: " + originalQuery;
                } else {
                    message = "Found " + searchResult.size() + " results for: " + originalQuery;
                }
            }
            
            // Search complete, return to main thread to update UI
            final List<PassportInfo> finalResult = searchResult;
            final String finalMessage = message;
            runOnUiThread(() -> {
                // Update UI with results
                displayPassportsInfo(finalResult);
                Toast.makeText(PassportActivity.this, finalMessage, Toast.LENGTH_SHORT).show();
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
        if (birthYear != null || birthMonth != null || birthDay != null) {
            queryBuilder.append(" @");
            if (birthYear != null) {
                queryBuilder.append(birthYear);
            }
            if (birthMonth != null) {
                queryBuilder.append("-").append(String.format("%02d", birthMonth));
            }
            if (birthDay != null) {
                queryBuilder.append("-").append(String.format("%02d", birthDay));
            }
            queryBuilder.append("+dateOfBirth");
        }
        
        // Add issue date search conditions
        if (issueYear != null || issueMonth != null || issueDay != null) {
            queryBuilder.append(" @");
            if (issueYear != null) {
                queryBuilder.append(issueYear);
            }
            if (issueMonth != null) {
                queryBuilder.append("-").append(String.format("%02d", issueMonth));
            }
            if (issueDay != null) {
                queryBuilder.append("-").append(String.format("%02d", issueDay));
            }
            queryBuilder.append("+issueDate");
        }
        
        // Add expiry date search conditions
        if (expiryYear != null || expiryMonth != null || expiryDay != null) {
            queryBuilder.append(" @");
            if (expiryYear != null) {
                queryBuilder.append(expiryYear);
            }
            if (expiryMonth != null) {
                queryBuilder.append("-").append(String.format("%02d", expiryMonth));
            }
            if (expiryDay != null) {
                queryBuilder.append("-").append(String.format("%02d", expiryDay));
            }
            queryBuilder.append("+expiryDate");
        }
        
        // Add expiry status search conditions
        if (expiryStatus != null) {
            queryBuilder.append(" #").append(expiryStatus);
        }
        
        // Add sort conditions
        if (sortField != null) {
            queryBuilder.append(" #").append(sortAscending ? "asc" : "desc").append("+").append(sortField);
        }
        
        return queryBuilder.toString().trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop the periodic update task
        if (updateHandler != null && updateRunnable != null) {
            updateHandler.removeCallbacks(updateRunnable);
        }
        // Detach views
        passportPresenter.detachView();
    }

    // --- PassportContract.View Implementation --- //

    @Override
    public void displayPassportsInfo(List<PassportInfo> passports) {
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        if (getSearchQuery()!=null && !getSearchQuery().isEmpty()) {
            // If search is active, update displayedData with filtered results
            displayedData = new ArrayList<>(passportPresenter.getFilteredPassports(buildSearchQuery(getSearchQuery())));
        } else {
            // Otherwise, show all passports
            displayedData = new ArrayList<>(passports);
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
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    public void showLoadingError(String message) {
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showPageNumber(int pageNumber) {
        if (pageText != null) {
            pageText.setText("Page " + (pageNumber + 1));
        }
    }

    @Override
    public String getSearchQuery() {
        if (searchEditText != null) {
            return searchEditText.getText().toString().trim();
        }
        return "";
    }


    // --- Private Helper Methods --- //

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
        List<PassportInfo> pageData = displayedData.subList(startIndex, endIndex);

        // Update adapter with the current page's data
        adapter.updateData(pageData);

        // Update pagination controls
        showPageNumber(currentPage);
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled(currentPage < totalPages - 1);
    }

    /**
     * Opens the file chooser for uploading documents
     */
    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_CODE_UPLOAD_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_UPLOAD_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                saveFileToAppFolder(uri);
            }
        }
    }

    /**
     * Saves a file from a URI to the app's internal storage
     * 
     * @param uri The URI of the file to save
     */
    private void saveFileToAppFolder(Uri uri) {
        try {
            String fileName = getFileName(uri);
            File destinationFile = new File(getFilesDir(), fileName);

            InputStream inputStream = getContentResolver().openInputStream(uri);
            OutputStream outputStream = new FileOutputStream(destinationFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();
            outputStream.close();

            Toast.makeText(this, "File saved: " + fileName, Toast.LENGTH_SHORT).show();

            // Here you might want to associate the file with the specific passport ID
            // For example, updating the database to link this file with the passport
            if (selectedRow >= 0 && selectedRow < displayedData.size()) {
                PassportInfo passport = displayedData.get(selectedRow);
                // TODO: Associate file with passport (implement this logic)
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Gets the file name from a URI
     * 
     * @param uri The URI to get the file name from
     * @return The file name
     */
    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex >= 0) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    /**
     * Shows a dialog with passport details
     * 
     * @param passportInfo The passport to show details for
     */
    private void showPassportDetailsDialog(PassportInfo passportInfo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Passport Details");

        String details = "First Name: " + passportInfo.getFirstName() + "\n" +
                "Last Name: " + passportInfo.getLastName() + "\n" +
                "Passport Number: " + passportInfo.getPassportNumber() + "\n" +
                "Nationality: " + passportInfo.getNationality() + "\n" +
                "Date of Birth: " + passportInfo.getDateOfBirth() + "\n" +
                "Issue Date: " + passportInfo.getIssueDate() + "\n" +
                "Expiry Date: " + passportInfo.getExpiryDate();

        builder.setMessage(details);
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    /**
     * Adds a new randomly generated passport to the data
     */
    private void addNewMockPassportData() {
        // Only add one random passport
        PassportInfo randomPassport = createRandomPassport();
        
        // Create a list with just one passport
        List<PassportInfo> newPassports = Collections.singletonList(randomPassport);
        
        // Update passport list
        passportPresenter.updatePassports(newPassports);
        
        // Retrieve all passports and display
        List<PassportInfo> updatedPassports = passportPresenter.getAllPassports();
        runOnUiThread(() -> displayPassportsInfo(updatedPassports));
    }

    /**
     * Creates a random passport with mock data
     * 
     * @return A randomly generated PassportInfo
     */
    private PassportInfo createRandomPassport() {
        String[] firstNames = {"John", "Jane", "Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Jones", "Brown", "Davis", "Miller", "Wilson", "Moore", "Taylor"};
        String[] nationalities = {"USA", "CAN", "GBR", "AUS", "NZL", "DEU", "FRA", "JPN", "CHN", "IND"};
        
        // Generate random passport information
        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];
        String passportNumber = String.format("%c%09d", (char)('A' + random.nextInt(26)), random.nextInt(1000000000));
        String nationality = nationalities[random.nextInt(nationalities.length)];
        
        // Generate random dates
        LocalDate birthDate = randomDate(1950, 2010);
        LocalDate issueDate = randomDate(2010, 2023);
        LocalDate expiryDate = issueDate.plusYears(10);
        
        return new PassportInfo(
                firstName,
                lastName,
                passportNumber,
                nationality,
                birthDate.format(dateFormatter),
                issueDate.format(dateFormatter),
                expiryDate.format(dateFormatter)
        );
    }
    
    /**
     * Generates a random date between the given years
     * 
     * @param startYear The start year (inclusive)
     * @param endYear The end year (inclusive)
     * @return A random LocalDate
     */
    private LocalDate randomDate(int startYear, int endYear) {
        int year = startYear + random.nextInt(endYear - startYear + 1);
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28); // Simplified approach
        return LocalDate.of(year, month, day);
    }

    /**
     * Opens the AI assistant and passes passport data
     */
    private void openAiAssistant() {
        try {
            // Create Intent and pass passport data identifier
            Intent intent = new Intent(this, AiAssistantActivity.class);
            intent.putExtra("extra_context_json", "user_passport_collection");
            
            // Start AI Assistant Activity
            startActivity(intent);
        } catch (Exception e) {
            Log.e("PassportActivity", "Error opening AI assistant", e);
            Toast.makeText(this, "Cannot open AI assistant: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
