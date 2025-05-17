package com.pocketgov.passport;

import com.pocketgov.passport.model.PassportInfo;

import java.util.List;

/**
 * Defines the contract between the View and the Presenter for the Passport feature.
 * This interface follows the Model-View-Presenter (MVP) architecture pattern,
 * clearly separating UI concerns from business logic.
 *
 * @author Zerun Li @u8014096
 */
public interface PassportContract {

    /**
     * Defines the operations available from the View.
     * The View is responsible for displaying passport information and notifying
     * the user of operation results.
     */
    interface View {
        /**
         * Displays a list of passport information in the view.
         *
         * @param passports The list of passport information to display
         */
        void displayPassportsInfo(List<PassportInfo> passports);

        /**
         * Shows a success message for passport update operations.
         */
        void showUpdateSuccess();

        /**
         * Shows a failure message for passport update operations.
         *
         * @param message The error message to display
         */
        void showUpdateFailure(String message);

        /**
         * Shows a success message for passport deletion operations.
         */
        void showDeleteSuccess();

        /**
         * Shows a failure message for passport deletion operations.
         *
         * @param message The error message to display
         */
        void showDeleteFailure(String message);

        /**
         * Shows a loading indicator while operations are in progress.
         */
        void showLoading();

        /**
         * Shows an error message when loading operations fail.
         *
         * @param message The error message to display
         */
        void showLoadingError(String message);

        /**
         * Updates the displayed page number in the paginated view.
         *
         * @param pageNumber The page number to display (0-based)
         */
        void showPageNumber(int pageNumber);

        /**
         * Retrieves the current search query entered by the user.
         *
         * @return The current search query string
         */
        String getSearchQuery();
    }

    /**
     * Defines the operations available from the Presenter.
     * The Presenter handles business logic, data manipulation, and mediates
     * between the View and data sources.
     */
    interface Presenter {

        /**
         * Retrieves all passports from cache. If not available in cache,
         * fetches from storage.
         *
         * @return A list of all passport information
         */
        List<PassportInfo> getAllPassports();

        /**
         * Returns a filtered list of passports based on the provided search query.
         *
         * @param query The search query string
         * @return A filtered list of passport information matching the query
         */
        List<PassportInfo> getFilteredPassports(String query);

        /**
         * Loads passport data from storage and updates the internal cache.
         * This method does not trigger view updates directly.
         */
        void loadPassports();

        /**
         * Updates the passport list with new or modified passport information.
         * Merges the provided passports with existing ones based on passport number.
         *
         * @param passportsToUpdate List of passports to add or update
         */
        void updatePassports(List<PassportInfo> passportsToUpdate);

        /**
         * Deletes a passport from the list based on its passport number.
         *
         * @param passportToDelete The passport to delete
         */
        void deletePassport(PassportInfo passportToDelete);

        /**
         * Triggers the view to display the currently cached passports.
         */
        void showPassport();

        /**
         * Detaches the view reference from the presenter.
         * Should be called when the view is destroyed to prevent memory leaks.
         */
        void detachView();

        /**
         * Gets passport data centered around the current page with a specified window size.
         * This implements a windowed pagination approach, only loading the data needed for display.
         *
         * @param currentPage Current page (starting from 0)
         * @param pageSize    Number of items per page
         * @param windowSize  Window size (e.g., 3 means 3 pages before and after the current page)
         * @return Passport data within the specified window
         */
        List<PassportInfo> getPassportsByPageWindow(int currentPage, int pageSize, int windowSize);

        String getErrorResult();
    }
}
