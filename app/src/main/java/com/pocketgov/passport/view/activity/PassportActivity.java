package com.pocketgov.passport.view.activity;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.PassportContract;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.presenter.PassportPresenter;
import com.pocketgov.passport.util.PassportTestDataUtil;
import com.pocketgov.search.SearchContract;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.passport.view.adapter.IDListViewAdapter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PassportActivity handles user interface for passport infromation display.
 * It implements PassportContract.View to interact with the presenter.
 *
 * @author Junling Yu
 * @author Zerun Li
 */
public class PassportActivity extends AppCompatActivity implements PassportContract.View {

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

    // todo: to check what is this for
    private static final int REQUEST_CODE_UPLOAD_FILE = 1001;
    private int selectedRow = -1;

    private List<PassportInfo> displayedData = new ArrayList<>(); // Holds currently displayed data (either full or search results)

    // Handler and Runnable for periodic update
    private Handler updateHandler;
    private Runnable updateRunnable;
    private static final long UPDATE_INTERVAL_MS = 30000;
    private Random random = new Random();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

    private ProgressBar progressBar; // 新增 loading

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
        progressBar = findViewById(R.id.progressBar); // 绑定 loading

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();

        // Get current user from Intent
        User user = (User) getIntent().getSerializableExtra("user");
        // Initialize adapter with displayedData
        adapter = new IDListViewAdapter(displayedData, user.getUserIdentity().name());
        recyclerView.setAdapter(adapter);

        // 清晰地显示 loading
        showLoading();

        // 实例化 Presenter
        passportPresenter = new PassportPresenter(storagePresenter, this);

        // 使用后台线程执行耗时操作
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            // 后台线程：初始化测试数据（耗时操作）
            PassportTestDataUtil.initializeTestData(storagePresenter);
            
            // 获取数据
            List<PassportInfo> passports = passportPresenter.getAllPassports();
            
            // 切回主线程更新 UI
            runOnUiThread(() -> {
                displayPassportsInfo(passports);
                
                // 初始化并启动周期性更新任务
                updateHandler = new Handler(Looper.getMainLooper());
                updateRunnable = new Runnable() {
                    @Override
                    public void run() {
                        addNewMockPassportData();
                        // 安排下一次运行
                        updateHandler.postDelayed(this, UPDATE_INTERVAL_MS);
                    }
                };
                // 开始第一次运行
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
            final String query = getSearchQuery();
            
            // 显示加载动画
            showLoading();
            
            // 创建后台线程进行搜索
            ExecutorService searchExecutor = Executors.newSingleThreadExecutor();
            searchExecutor.execute(() -> {
                List<PassportInfo> searchResult;
                String message;
                
                if (query.isEmpty()) {
                    // 获取所有护照
                    searchResult = passportPresenter.getAllPassports();
                    message = "Showing all passports";
                } else {
                    // 执行搜索
                    searchResult = passportPresenter.getFilteredPassports(query);
                    if (searchResult.isEmpty()) {
                        message = "No results found for: " + query;
                    } else {
                        message = "Found " + searchResult.size() + " results for: " + query;
                    }
                }
                
                // 搜索完成，回到主线程更新 UI
                final List<PassportInfo> finalResult = searchResult;
                final String finalMessage = message;
                runOnUiThread(() -> {
                    // 更新UI显示结果
                    displayPassportsInfo(finalResult);
                    Toast.makeText(PassportActivity.this, finalMessage, Toast.LENGTH_SHORT).show();
                });
            });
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
            displayedData = new ArrayList<>(passportPresenter.getFilteredPassports(getSearchQuery()));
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

    // todo
    @Override
    public void showUpdateSuccess() {
        Toast.makeText(this, "Passport(s) updated successfully", Toast.LENGTH_SHORT).show();
        // 新增：刷新当前页面
        displayPassportsInfo(passportPresenter.getAllPassports());
    }

    // todo
    @Override
    public void showUpdateFailure(String message) {
        Toast.makeText(this, "Update failed: " + message, Toast.LENGTH_LONG).show();
    }

    // todo
    @Override
    public void showDeleteSuccess() {
        Toast.makeText(this, "Passport deleted successfully", Toast.LENGTH_SHORT).show();
        // 新增：刷新当前页面
        displayPassportsInfo(passportPresenter.getAllPassports());  
    }

    // todo
    @Override
    public void showDeleteFailure(String message) {
        Toast.makeText(this, "Deletion failed: " + message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void showLoading() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    public void showLoadingError(String message) {
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        Toast.makeText(this, "Error loading passports: " + message, Toast.LENGTH_LONG).show();
        displayedData.clear();
        updatePageDisplay(); // Update display to show empty state
    }

    @Override
    public void showPageNumber(int pageNumber) {
        // This method is now primarily called by updatePageDisplay
        if (totalPages == 0) {
            pageText.setText("Page 0/0");
        } else {
            // Ensure pageNumber is at least 1 for display
            int displayPage = Math.max(1, pageNumber);
            pageText.setText("Page " + displayPage + "/" + totalPages);
        }
    }

    @Override
    public String getSearchQuery() {
        return searchEditText.getText().toString().trim();
    }


    // --- Helper Methods --- //

    /**
     * Updates the RecyclerView to show the current page's data based on displayedData.
     * 优化为只加载当前页及前后三页的数据
     */
    private void updatePageDisplay() {
        // 使用本地 displayedData 分页而非重新从 presenter 获取数据
        if (displayedData.isEmpty()) {
            adapter.updateData(new ArrayList<>());
            totalPages = 0;
            currentPage = 0;
            showPageNumber(0);
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
            return;
        }

        // 重新计算总页数
        totalPages = (int) Math.ceil((double) displayedData.size() / pageSize);
        
        // 校正当前页
        if (currentPage >= totalPages && totalPages > 0) {
            currentPage = totalPages - 1;
        } else if (currentPage < 0) {
            currentPage = 0;
        }
        
        // 计算当前页的起止索引
        int fromIndex = currentPage * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, displayedData.size());
        
        if (fromIndex < toIndex) {
            List<PassportInfo> pageData = new ArrayList<>(displayedData.subList(fromIndex, toIndex));
            adapter.updateData(pageData);
        } else {
            adapter.updateData(new ArrayList<>());
        }
        
        showPageNumber(currentPage + 1);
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
            if (in == null) {
                throw new Exception("Could not open input stream for URI: " + uri);
            }

            // TODO change to minio directory
            // Create (if not exists) the app-specific directory named "uploads"
            File destDir = new File(getExternalFilesDir(null), "uploads");
            if (!destDir.exists()) {
                if (!destDir.mkdirs()) {
                    throw new Exception("Could not create destination directory: " + destDir.getAbsolutePath());
                }
            }

            // Extract the file name from the URI
            String fileName = getFileName(uri);
            if (fileName == null || fileName.isEmpty()) {
                fileName = "uploaded_file_" + System.currentTimeMillis(); // Fallback filename
            }

            // Define the destination file path within the uploads folder
            File destFile = new File(destDir, fileName);

            // Open an output stream to write the file into the destination location
            try (OutputStream out = new FileOutputStream(destFile)) {
                // Create a buffer and copy data from input to output stream
                byte[] buffer = new byte[4096]; // Use a larger buffer
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            }

            // Close the input stream
            in.close();

            // Notify the user of successful upload with the file path
            Toast.makeText(this, "File successfully uploaded to: " + destFile.getAbsolutePath(), Toast.LENGTH_LONG).show(); // Longer duration

        } catch (Exception e) {
            // Handle any exception during file operation and notify the user
            Log.e("PassportActivity", "File upload failure", e);
            Toast.makeText(this, "File upload failure: " + e.getMessage(), Toast.LENGTH_LONG).show(); // Longer duration
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri != null && "content".equals(uri.getScheme())) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (result == null && uri != null) {
            result = uri.getLastPathSegment();
        }
        // Sanitize filename if needed (basic example)
        if (result != null) {
            result = result.replaceAll("[^a-zA-Z0-9._-]+", "_");
        }
        return result;
    }

    private void showPassportDetailsDialog(PassportInfo passportInfo) {
        if (passportInfo == null) return;
        String message = "First Name: " + passportInfo.getFirstName() + "\n" +
                "Last Name: " + passportInfo.getLastName() + "\n" +
                "Passport No.: " + passportInfo.getPassportNumber() + "\n" +
                "Nationality: " + passportInfo.getNationality() + "\n" +
                "Date of Birth: " + passportInfo.getDateOfBirth() + "\n" +
                "Issue Date: " + passportInfo.getIssueDate() + "\n" +
                "Expiry Date: " + passportInfo.getExpiryDate();

        new AlertDialog.Builder(this)
                .setTitle("Passport Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // --- Helper method to add new passport data periodically ---
    private void addNewMockPassportData() {
        if (passportPresenter == null) return;

        // Get the current list (using the new presenter method)
        List<PassportInfo> currentPassports = passportPresenter.getAllPassports();
        if (currentPassports == null) {
            currentPassports = new ArrayList<>(); // Initialize if null
        }

        // Create a new random passport
        PassportInfo newPassport = createRandomPassport();

        // Create a new list, add the new passport at the beginning
        List<PassportInfo> updatedList = new ArrayList<>();
        updatedList.add(newPassport);
        updatedList.addAll(currentPassports);

        // Call presenter's update method
        // This will trigger showUpdateSuccess -> loadPassports -> showPassports -> updatePageDisplay
        passportPresenter.updatePassports(updatedList);

        Log.d("PassportActivity", "Added new passport: " + newPassport.getPassportNumber());
    }

    // --- Helper method to create a random passport (similar to TestDataUtil) ---
    private PassportInfo createRandomPassport() {
        String[] firstNames = {"Auto", "System", "Generated", "Test", "Demo"};
        String[] lastNames = {"User", "Entry", "Record", "Sample", "Data"};
        String[] nationalities = {"XYZ", "ABC", "SYS", "TST", "DEM"};

        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];
        String nationality = nationalities[random.nextInt(nationalities.length)];
        String passportNumber = "AUTO" + String.format("%06d", random.nextInt(1000000));

        // Generate random dates
        long minDayBirth = LocalDate.of(1960, 1, 1).toEpochDay();
        long maxDayBirth = LocalDate.of(2000, 12, 31).toEpochDay();
        long randomDayBirth = ThreadLocalRandom.current().nextLong(minDayBirth, maxDayBirth + 1);
        LocalDate dateOfBirth = LocalDate.ofEpochDay(randomDayBirth);

        long minDayIssue = dateOfBirth.plusYears(18).toEpochDay();
        long maxDayIssue = LocalDate.now().minusDays(1).toEpochDay();
        // Ensure issue date is not before birth date + 18 years and not in the future
        long actualMinDayIssue = Math.max(minDayIssue, dateOfBirth.plusYears(18).toEpochDay());
        long randomDayIssue = ThreadLocalRandom.current().nextLong(actualMinDayIssue, maxDayIssue + 1);
        LocalDate issueDate = LocalDate.ofEpochDay(randomDayIssue);
        LocalDate expiryDate = issueDate.plusYears(10);

        return new PassportInfo(
                firstName,
                lastName,
                passportNumber,
                nationality,
                dateOfBirth.format(dateFormatter),
                issueDate.format(dateFormatter),
                expiryDate.format(dateFormatter)
        );
    }
}
