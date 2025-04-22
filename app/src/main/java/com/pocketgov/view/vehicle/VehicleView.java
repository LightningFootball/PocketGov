package com.pocketgov.view.vehicle;

//public class VehicleView {
//}
public interface VehicleView {
//    void showVehicleList(List<VehicleItem> list);
//    void showFormPrefill(VehicleForm form);
    void showUploadProgress(int percent);
    void showSubmissionSuccess();
    void showError(String message);
}
