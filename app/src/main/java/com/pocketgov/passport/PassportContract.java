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
        /**
         * Displays the list of passports.
         *
         * @param passports The list of passports to display.
         */
        void showPassports(List<PassportInfo> passports);

        /**
         * Shows a success message after an update operation.
         */
        void showUpdateSuccess();

        /**
         * Shows an error message if an update operation fails.
         *
         * @param message The error message to display.
         */
        void showUpdateFailure(String message);

        /**
         * Shows a success message after a delete operation.
         */
        void showDeleteSuccess();

        /**
         * Shows an error message if a delete operation fails.
         *
         * @param message The error message to display.
         */
        void showDeleteFailure(String message);

        /**
         * Shows an error message if loading passports fails.
         *
         * @param message The error message to display.
         */
        void showLoadingError(String message);

        /**
         * 
         *
         * @param pageNumber The page number to display.
         */
        void showPageNumber(int pageNumber);

        /**
         * Gets the search keyword entered by the user.
         *
         * @return The search keyword string.
         */
        String getSearchKeyword();
    }

    /**
     * Defines the operations available from the Presenter.
     */
    interface Presenter {
        /**
         * Loads all passport information records.
         */
        void loadPassports();

        /**
         * Updates passport information. Merges the provided list with the existing data.
         * If a passport with the same identifier already exists, it will be overwritten by the one in the input list.
         *
         * @param passportsToUpdate A list of PassportInfo objects to add or update.
         */
        void updatePassports(List<PassportInfo> passportsToUpdate);

        /**
         * Deletes a specific passport information record.
         *
         * @param passportToDelete The PassportInfo object to delete (matching is based on the identifier, e.g., passport number).
         */
        void deletePassport(PassportInfo passportToDelete);

        /**
         * Detaches the view from the presenter, typically called in the View's onDestroy or onDetach.
         */
        void detachView();
    }
}
