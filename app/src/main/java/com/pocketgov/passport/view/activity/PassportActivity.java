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

    // 新增筛选控件
    private Spinner expiryStatusSpinner;
    private Button birthYearButton, birthMonthButton, birthDayButton, clearBirthDateButton;
    private Button issueYearButton, issueMonthButton, issueDayButton, clearIssueDateButton;
    private Button expiryYearButton, expiryMonthButton, expiryDayButton, clearExpiryDateButton;
    
    // 新增筛选状态
    private Integer birthYear = null, birthMonth = null, birthDay = null;
    private Integer issueYear = null, issueMonth = null, issueDay = null;
    private Integer expiryYear = null, expiryMonth = null, expiryDay = null;
    private String expiryStatus = null;
    private String sortField = null;
    private boolean sortAscending = true;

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
    private static final long UPDATE_INTERVAL_MS = 100000;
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
        
        // 初始化筛选控件
        initFilterControls();

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();

        // Get current user from Intent
        User user = (User) getIntent().getSerializableExtra("user");
        // Initialize adapter with displayedData
        adapter = new IDListViewAdapter(displayedData, user.getUserIdentity().name());
        recyclerView.setAdapter(adapter);
        
        // 设置排序回调
        adapter.setSortCallback((field, ascending) -> {
            sortField = field;
            sortAscending = ascending;
            performSearch();
        });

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

        // 设置AI助手悬浮按钮点击事件
        DraggableFloatingActionButton fabAiAssistant = findViewById(R.id.fabAiAssistant);
        TextView fabAiText = findViewById(R.id.fabAiText);
        
        // 设置跟随文本
        fabAiAssistant.setFollowingTextView(fabAiText);
        
        fabAiAssistant.setOnClickListener(v -> openAiAssistant());
    }
    
    // 初始化筛选控件
    private void initFilterControls() {
        // 初始化过期状态下拉框
        expiryStatusSpinner = findViewById(R.id.expiryStatusSpinner);
        String[] expiryStatuses = {"全部", "已过期", "未过期"};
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
        
        // 初始化出生日期选择按钮
        birthYearButton = findViewById(R.id.birthYearButton);
        birthMonthButton = findViewById(R.id.birthMonthButton);
        birthDayButton = findViewById(R.id.birthDayButton);
        clearBirthDateButton = findViewById(R.id.clearBirthDateButton);
        
        birthYearButton.setOnClickListener(v -> showYearPicker(year -> {
            birthYear = year;
            updateDateButtonText(birthYearButton, year, "年");
            performSearch();
        }));
        
        birthMonthButton.setOnClickListener(v -> showMonthPicker(month -> {
            birthMonth = month;
            updateDateButtonText(birthMonthButton, month, "月");
            performSearch();
        }));
        
        birthDayButton.setOnClickListener(v -> showDayPicker(day -> {
            birthDay = day;
            updateDateButtonText(birthDayButton, day, "日");
            performSearch();
        }));
        
        clearBirthDateButton.setOnClickListener(v -> {
            birthYear = null;
            birthMonth = null;
            birthDay = null;
            birthYearButton.setText("年");
            birthMonthButton.setText("月");
            birthDayButton.setText("日");
            performSearch();
        });
        
        // 初始化发行日期选择按钮
        issueYearButton = findViewById(R.id.issueYearButton);
        issueMonthButton = findViewById(R.id.issueMonthButton);
        issueDayButton = findViewById(R.id.issueDayButton);
        clearIssueDateButton = findViewById(R.id.clearIssueDateButton);
        
        issueYearButton.setOnClickListener(v -> showYearPicker(year -> {
            issueYear = year;
            updateDateButtonText(issueYearButton, year, "年");
            performSearch();
        }));
        
        issueMonthButton.setOnClickListener(v -> showMonthPicker(month -> {
            issueMonth = month;
            updateDateButtonText(issueMonthButton, month, "月");
            performSearch();
        }));
        
        issueDayButton.setOnClickListener(v -> showDayPicker(day -> {
            issueDay = day;
            updateDateButtonText(issueDayButton, day, "日");
            performSearch();
        }));
        
        clearIssueDateButton.setOnClickListener(v -> {
            issueYear = null;
            issueMonth = null;
            issueDay = null;
            issueYearButton.setText("年");
            issueMonthButton.setText("月");
            issueDayButton.setText("日");
            performSearch();
        });
        
        // 初始化过期日期选择按钮
        expiryYearButton = findViewById(R.id.expiryYearButton);
        expiryMonthButton = findViewById(R.id.expiryMonthButton);
        expiryDayButton = findViewById(R.id.expiryDayButton);
        clearExpiryDateButton = findViewById(R.id.clearExpiryDateButton);
        
        expiryYearButton.setOnClickListener(v -> showYearPicker(year -> {
            expiryYear = year;
            updateDateButtonText(expiryYearButton, year, "年");
            performSearch();
        }));
        
        expiryMonthButton.setOnClickListener(v -> showMonthPicker(month -> {
            expiryMonth = month;
            updateDateButtonText(expiryMonthButton, month, "月");
            performSearch();
        }));
        
        expiryDayButton.setOnClickListener(v -> showDayPicker(day -> {
            expiryDay = day;
            updateDateButtonText(expiryDayButton, day, "日");
            performSearch();
        }));
        
        clearExpiryDateButton.setOnClickListener(v -> {
            expiryYear = null;
            expiryMonth = null;
            expiryDay = null;
            expiryYearButton.setText("年");
            expiryMonthButton.setText("月");
            expiryDayButton.setText("日");
            performSearch();
        });
    }
    
    // 显示年份选择器
    private void showYearPicker(OnYearSelectedListener listener) {
        final Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        
        // 创建年份列表，从1900年到当前年份
        final String[] years = new String[currentYear - 1900 + 1];
        for(int i = 0; i <= currentYear - 1900; i++) {
            years[i] = String.valueOf(1900 + i);
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择年份")
                .setItems(years, (dialog, which) -> {
                    int selectedYear = Integer.parseInt(years[which]);
                    listener.onYearSelected(selectedYear);
                });
        builder.create().show();
    }
    
    // 显示月份选择器
    private void showMonthPicker(OnMonthSelectedListener listener) {
        final String[] months = new String[12];
        for(int i = 0; i < 12; i++) {
            months[i] = String.valueOf(i + 1);
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择月份")
                .setItems(months, (dialog, which) -> {
                    int selectedMonth = Integer.parseInt(months[which]);
                    listener.onMonthSelected(selectedMonth);
                });
        builder.create().show();
    }
    
    // 显示日期选择器
    private void showDayPicker(OnDaySelectedListener listener) {
        final String[] days = new String[31];
        for(int i = 0; i < 31; i++) {
            days[i] = String.valueOf(i + 1);
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择日")
                .setItems(days, (dialog, which) -> {
                    int selectedDay = Integer.parseInt(days[which]);
                    listener.onDaySelected(selectedDay);
                });
        builder.create().show();
    }
    
    // 更新日期按钮文本
    private void updateDateButtonText(Button button, int value, String suffix) {
        button.setText(value + suffix);
    }
    
    // 界面选择回调接口
    interface OnYearSelectedListener {
        void onYearSelected(int year);
    }
    
    interface OnMonthSelectedListener {
        void onMonthSelected(int month);
    }
    
    interface OnDaySelectedListener {
        void onDaySelected(int day);
    }
    
    // 执行搜索
    private void performSearch() {
        final String originalQuery = getSearchQuery();
        final String processedQuery = buildSearchQuery(originalQuery);
        
        showLoading();
        
        ExecutorService searchExecutor = Executors.newSingleThreadExecutor();
        searchExecutor.execute(() -> {
            List<PassportInfo> searchResult;
            String message;
            
            if (processedQuery.isEmpty()) {
                // 获取所有护照
                searchResult = passportPresenter.getAllPassports();
                message = "显示所有护照";
            } else {
                // 执行搜索
                searchResult = passportPresenter.getFilteredPassports(processedQuery);
                if (searchResult.isEmpty()) {
                    message = "未找到结果：" + originalQuery;
                } else {
                    message = "找到 " + searchResult.size() + " 条结果：" + originalQuery;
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
    }
    
    // 构建搜索查询字符串
    private String buildSearchQuery(String originalQuery) {
        StringBuilder queryBuilder = new StringBuilder();
        
        // 根据原始查询是否为空来决定处理方式
        if (originalQuery != null && !originalQuery.trim().isEmpty()) {
            // 如果输入非空，将输入内容用括号()括起来
            queryBuilder.append("(").append(originalQuery.trim()).append(")");
        }
        
        // 添加生日搜索条件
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
        
        // 添加发行日期搜索条件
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
        
        // 添加过期日期搜索条件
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
        
        // 添加过期状态搜索条件
        if (expiryStatus != null) {
            queryBuilder.append(" #").append(expiryStatus);
        }
        
        // 添加排序条件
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

    // todo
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

    private void addNewMockPassportData() {
        // 只添加一个随机护照
        PassportInfo randomPassport = createRandomPassport();
        
        // 创建只包含一个护照的列表
        List<PassportInfo> newPassports = Collections.singletonList(randomPassport);
        
        // 更新护照列表
        passportPresenter.updatePassports(newPassports);
        
        // 重新获取所有护照并显示
        List<PassportInfo> updatedPassports = passportPresenter.getAllPassports();
        runOnUiThread(() -> displayPassportsInfo(updatedPassports));
    }

    private PassportInfo createRandomPassport() {
        String[] firstNames = {"John", "Jane", "Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Jones", "Brown", "Davis", "Miller", "Wilson", "Moore", "Taylor"};
        String[] nationalities = {"USA", "CAN", "GBR", "AUS", "NZL", "DEU", "FRA", "JPN", "CHN", "IND"};
        
        // 随机生成护照信息
        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];
        String passportNumber = String.format("%c%09d", (char)('A' + random.nextInt(26)), random.nextInt(1000000000));
        String nationality = nationalities[random.nextInt(nationalities.length)];
        
        // 随机日期生成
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
    
    private LocalDate randomDate(int startYear, int endYear) {
        int year = startYear + random.nextInt(endYear - startYear + 1);
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28); // 简化处理
        return LocalDate.of(year, month, day);
    }

    /**
     * 打开AI助手并传递护照数据
     */
    private void openAiAssistant() {
        try {
            // 创建Intent并传递护照数据标识符
            Intent intent = new Intent(this, AiAssistantActivity.class);
            intent.putExtra("extra_context_json", "user_passport_collection");
            
            // 启动AI助手Activity
            startActivity(intent);
        } catch (Exception e) {
            Log.e("PassportActivity", "打开AI助手时出错", e);
            Toast.makeText(this, "无法打开AI助手: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
