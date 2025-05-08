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

        // 新增：分页窗口加载接口
        /**
         * 获取以当前页为中心，窗口为windowSize的护照数据（只加载部分数据）
         * @param currentPage 当前页（从0开始）
         * @param pageSize 每页数量
         * @param windowSize 窗口大小（如3表示前后各3页）
         * @return 指定窗口内的护照数据
         */
        List<PassportInfo> getPassportsByPageWindow(int currentPage, int pageSize, int windowSize);
    }
}
