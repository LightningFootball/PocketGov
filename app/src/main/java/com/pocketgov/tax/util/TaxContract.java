package com.pocketgov.tax.util;

import com.pocketgov.tax.model.TaxInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

/**
 * Defines the contract between the View and the Presenter for the Tax feature.
 * This interface follows the Model-View-Presenter (MVP) architecture pattern,
 *
 * @author Ying Chang @u7905019
 */
public interface TaxContract {


    interface View {

        void showPageNumber(int pageNumber);

        void showAllTaxInfo(List<TaxInfo> taxInfos);
        void showFilteredTaxInfo(List<TaxInfo> taxInfos);
        void showSuccess(String message);
        void showError(String message);

        void displayTaxInfo(List<TaxInfo> taxInfos);

        void showLoading();

        /**
         * Retrieves the current search query entered by the user.
         *
         * @return The current search query string
         */
        String getSearchQuery();

        void showUpdateSuccess();

        void showUpdateFailure(String s);
    }

    interface Presenter {


        // User Submit
        void submitTaxReturn(TaxInfo taxInfoToSubmit);
        // Delete
        void deleteTaxInfo(TaxInfo taxInfoToDelete);
        // Show all tax info
        List<TaxInfo> loadAllTaxInfos();

        // Find
        void loadTaxInfoByUserAndYear(String taxPayerId, String year);

        // Update
        void updateTaxInfo(List<TaxInfo> taxInfoToUpdate);

        boolean updateSingleTaxInfo(TaxInfo taxInfoToUpdate);

        // Upload file
        void uploadFile(UUID recordId, InputStream inputStream, String fileName, long fileSize) throws IOException;

        // Download file
        InputStream downloadFile(UUID fileUuid) throws IOException;
        void detachView();

        List<TaxInfo> getFilteredTaxInfos(String processedQuery, List<TaxInfo> cachedTaxInfos);

        String getErrorResult();
    }
}
