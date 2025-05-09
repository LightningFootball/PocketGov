package com.pocketgov.passport.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.passport.model.PassportInfo;

import java.util.ArrayList;
import java.util.List;

public class IDListViewAdapter extends RecyclerView.Adapter<IDListViewAdapter.ViewHolder> {

    private List<PassportInfo> passportList;
    private List<String> flatData = new ArrayList<>();
    private String userIdentity;
    
    // 新增排序相关属性
    private String currentSortField = null;  // 当前排序字段
    private boolean isAscending = true;  // 排序方向
    
    public IDListViewAdapter(List<PassportInfo> data, String userIdentity) {
        this.passportList = data;
        this.userIdentity = userIdentity;
        flattenData(data);
    }

    public void updateData(List<PassportInfo> data){
        flattenData(data);
        notifyDataSetChanged();
    }
    
    private void flattenData(List<PassportInfo> data) {
        flatData.clear();

        flatData.add("First Name");
        flatData.add("Last Name");
        flatData.add("Passport No.");
        flatData.add("Action");

        for (PassportInfo passport : data) {
            flatData.add(passport.getFirstName());
            flatData.add(passport.getLastName());
            flatData.add(passport.getPassportNumber());
            flatData.add("");
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        Button buttonDetails;
        Button buttonUpload;
        // 新增排序图标
        TextView sortIcon;

        public ViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.item_text);
            buttonDetails = view.findViewById(R.id.item_button_details);
            buttonUpload = view.findViewById(R.id.item_button_upload);
            sortIcon = view.findViewById(R.id.sort_icon);
        }
    }

    @Override
    public IDListViewAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grid_id, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.textView.setText(flatData.get(position));
        int columnIndex = position % 4;

        holder.buttonDetails.setVisibility(View.GONE);
        holder.buttonUpload.setVisibility(View.GONE);
        holder.sortIcon.setVisibility(View.GONE);

        if (position < 4) {
            holder.textView.setVisibility(View.VISIBLE);
            holder.textView.setText(flatData.get(position));
            holder.textView.setBackgroundColor(0xFFE0E0E0);
            holder.textView.setTextColor(0xFF000000);
            holder.textView.setTextSize(16);
            
            // 表头项支持排序
            String fieldName = null;
            switch (columnIndex) {
                case 0:
                    fieldName = "firstName";
                    break;
                case 1:
                    fieldName = "lastName";
                    break;
                case 2:
                    fieldName = "passportNumber";
                    break;
            }
            
            // 仅为前三列添加排序功能
            if (columnIndex < 3) {
                final String finalFieldName = fieldName;
                holder.textView.setOnClickListener(v -> {
                    if (finalFieldName != null && sortCallback != null) {
                        // 如果点击同一列，切换排序方向，否则使用升序
                        if (finalFieldName.equals(currentSortField)) {
                            isAscending = !isAscending;
                        } else {
                            currentSortField = finalFieldName;
                            isAscending = true;
                        }
                        
                        // 通知回调
                        sortCallback.onSortRequested(finalFieldName, isAscending);
                        notifyDataSetChanged();
                    }
                });
                
                // 显示排序图标
                if (fieldName != null && fieldName.equals(currentSortField)) {
                    holder.sortIcon.setVisibility(View.VISIBLE);
                    holder.sortIcon.setText(isAscending ? "▲" : "▼");
                }
            }
        } else if (columnIndex == 3) {
            holder.textView.setVisibility(View.GONE);

            if ("GOVERNMENT_EMPLOYEE".equals(userIdentity)) {
                holder.buttonDetails.setVisibility(View.VISIBLE);
                holder.buttonDetails.setText("Details");
                holder.buttonDetails.setOnClickListener(v -> {
                    if (detailsCallback != null) {
                        detailsCallback.onDetailsClicked(holder.getAdapterPosition());
                    }
                });
            } else {
                holder.buttonUpload.setVisibility(View.VISIBLE);
                holder.buttonUpload.setText("Upload");
                holder.buttonUpload.setOnClickListener(v -> {
                    if (uploadCallback != null) {
                        uploadCallback.onUploadClicked(holder.getAdapterPosition());
                    }
                });
            }
        } else {
            holder.textView.setVisibility(View.VISIBLE);
            holder.textView.setText(flatData.get(position));
            holder.textView.setBackgroundColor(0xFFFFFFFF);
            holder.textView.setTextColor(0xFF333333);
            holder.textView.setTextSize(14);
        }
    }

    @Override
    public int getItemCount() {
        return flatData.size();
    }

    public interface UploadCallback {
        void onUploadClicked(int flatPosition);
    }

    private UploadCallback uploadCallback;

    public void setUploadCallback(UploadCallback callback) {
        this.uploadCallback = callback;
    }

    public interface DetailsCallback {
        void onDetailsClicked(int flatPosition);
    }

    private DetailsCallback detailsCallback;

    public void setDetailsCallback(DetailsCallback callback) {
        this.detailsCallback = callback;
    }
    
    // 新增排序回调接口
    public interface SortCallback {
        void onSortRequested(String field, boolean ascending);
    }
    
    private SortCallback sortCallback;
    
    public void setSortCallback(SortCallback callback) {
        this.sortCallback = callback;
    }
}

