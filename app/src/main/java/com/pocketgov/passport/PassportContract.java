package com.pocketgov.passport;

import com.pocketgov.passport.model.PassportInfo;

import java.util.List;

/**
 * Defines the contract between the View and the Presenter for the Passport feature.
 */
public interface PassportContract {

    /**
     * Defines the operations available from the View.
     */
    interface View {
        void displayPassportsInfo(List<PassportInfo> passports);

        void showUpdateSuccess();

        void showUpdateFailure(String message);

        void showDeleteSuccess();

        void showDeleteFailure(String message);

        void showLoading();

        void showLoadingError(String message);

        void showPageNumber(int pageNumber);

        String getSearchQuery();
    }

    /**
     * Defines the operations available from the Presenter.
     */
    interface Presenter {

        // ------- Data control, should not call view update ---------

        // Get all passports from cache, if not available, fetch from storage
        List<PassportInfo> getAllPassports();

        List<PassportInfo> getFilteredPassports(String query);

        // Update cache
        void loadPassports();

        // Input new passport, merge and update
        void updatePassports(List<PassportInfo> passportsToUpdate);

        // Input passport to be deleted, and then delete
        void deletePassport(PassportInfo passportToDelete);

        // ------- View control ---------
        // Set view
        void showPassport();

        void detachView();
    }
}
