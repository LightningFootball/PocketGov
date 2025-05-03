package com.pocketgov.view.identity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.service.PassportServiceImpl;
import com.pocketgov.storage.presenter.StoragePresenter;

import java.util.ArrayList;
import java.util.List;

public class IdentityActivity extends AppCompatActivity implements IdentityView {

    private RecyclerView recyclerView;
    private TextView pageText;
    private Button prevButton, nextButton, searchButton;
    private EditText searchEditText;
    private PassportServiceImpl passportPresenter;
//    private SearchPresenterImpl searchPresenter;

    private IDListViewAdapter adapter;

    private int currentPage = 1;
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

        StoragePresenter storagePresenter = new StoragePresenter<>();
        passportPresenter = new PassportServiceImpl(storagePresenter);
        fullData = passportPresenter.getAllPassports();

        adapter = new IDListViewAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        totalPages = (int) Math.ceil((double) fullData.size() / pageSize);
        updatePage();

        prevButton.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                updatePage();
            }
        });
        nextButton.setOnClickListener(v -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                updatePage();
            }
        });

//        searchButton.setOnClickListener(v -> IDListViewAdapter.onSearchClicked());
    }

    public void updatePage() {
        if (fullData.isEmpty()) {
            adapter.updateData(new ArrayList<>());
            showPageNumber(0);
            return;
        }

        int fromIndex = currentPage * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, fullData.size());

        if (fromIndex >= fullData.size()) {
            fromIndex = 0;
            toIndex = Math.min(pageSize, fullData.size());
            currentPage = 0;
        }

        List<PassportInfo> pageData = fullData.subList(fromIndex, toIndex);
        adapter.updateData(pageData);
        showPageNumber(currentPage + 1);
    }

    @Override
    public void showPageNumber(int pageNumber) {
        pageText.setText("Page " + pageNumber);
    }

    @Override
    public String getSearchKeyword() {
        return searchEditText.getText().toString().trim();
    }
}
