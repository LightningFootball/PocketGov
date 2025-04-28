//package com.pocketgov.presenter;
//
//
//import com.pocketgov.repository.FileInfo;
//import com.pocketgov.search.model.SearchEngine;
//import com.pocketgov.search.model.FileInfoAdapter;
//import com.pocketgov.view.SearchView;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.stream.Collectors;
//
///**
// * Implementation of SearchPresenter.
// * Handles query processing and communicates results to the view.
// *
// * @author Jinrui
// */
//public class SearchPresenterImpl implements SearchPresenter {
//
//    private final SearchView view;
//    private final SearchEngine engine;
//
//    public SearchPresenterImpl(SearchView view, SearchEngine engine) {
//        this.view = view;
//        this.engine = engine;
//    }
//
//    /**
//     * Triggers the search and notifies the view with results.
//     *
//     * @param query the input query string
//     */
//    public void onSearch(String query) {
//        List<FileInfo> allFiles = Collections.emptyList();
//        List<String> tags = Collections.emptyList();
//        //TODO: Get all files and tags
//
//        try {
//            List<FileInfoAdapter> wrapped = allFiles.stream()
//                    .map(file -> new FileInfoAdapter(file, tags))
//                    .collect(Collectors.toList());
//
//            List<FileInfo> results = engine.search(query,
//                    wrapped.stream()
//                            .map(FileInfoAdapter::getOriginalFile)
//                            .collect(Collectors.toList()));
//
//            onSearchSuccess(results);
//        } catch (Exception e) {
//            onSearchError("Search failed: " + e.getMessage());
//        }
//    }
//
//    @Override
//    public void onSearchSuccess(List<FileInfo> results) {
//        view.onSearchSuccess(results);
//    }
//
//    @Override
//    public void onSearchError(String errorMessage) {
//        view.onSearchError(errorMessage);
//    }
//}
