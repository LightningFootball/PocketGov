package com.pocketgov.search.presenter;


import com.pocketgov.repository.FileInfo;

import java.util.List;

/**
 * Interface for SearchPresenter.
 * Presenter handles logic from the View (SearchFragment),
 * processes the search query, and returns results via the View interface.
 */
public interface SearchPresenter {


    void onSearchSuccess(List<FileInfo> results);

    void onSearchError(String errorMessage);


}
