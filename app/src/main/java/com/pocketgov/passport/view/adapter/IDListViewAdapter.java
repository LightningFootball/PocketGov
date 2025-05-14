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

/**
 * Adapter for displaying a list of passport information in a RecyclerView.
 * This adapter supports displaying passport data in a grid layout with 4 columns.
 * Features include:
 * - Header row for column titles
 * - Sortable columns (first name, last name, passport number)
 * - Action buttons for details or upload based on user identity
 * - Callbacks for sorting, upload, and viewing details
 *
 * @author Junling Yu @u8013765
 * @author Zerun Li @u8014096
 */
public class IDListViewAdapter extends RecyclerView.Adapter<IDListViewAdapter.ViewHolder> {

    private List<PassportInfo> passportList;
    private List<String> flatData = new ArrayList<>();
    private String userIdentity;
    
    // Sorting related properties
    private String currentSortField = null;  // Current field for sorting
    private boolean isAscending = true;  // Sort direction
    
    /**
     * Constructor for the adapter
     *
     * @param data The list of passport information to display
     * @param userIdentity The identity of the current user, determines available actions
     */
    public IDListViewAdapter(List<PassportInfo> data, String userIdentity) {
        this.passportList = data;
        this.userIdentity = userIdentity;
        flattenData(data);
    }

    /**
     * Updates the data displayed in the adapter
     *
     * @param data New list of passport information to display
     */
    public void updateData(List<PassportInfo> data){
        flattenData(data);
        notifyDataSetChanged();
    }
    
    /**
     * Converts the passport list into a flat list suitable for the grid layout.
     * Each passport generates 4 entries (first name, last name, passport number, action).
     * The first row contains column headers.
     *
     * @param data The list of passport information to flatten
     */
    private void flattenData(List<PassportInfo> data) {
        flatData.clear();

        // Add header row
        flatData.add("First Name");
        flatData.add("Last Name");
        flatData.add("Passport No.");
        flatData.add("Action");

        // Add data rows
        for (PassportInfo passport : data) {
            flatData.add(passport.getFirstName());
            flatData.add(passport.getLastName());
            flatData.add(passport.getPassportNumber());
            flatData.add("");
        }
    }

    /**
     * ViewHolder class for the adapter items
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        Button buttonDetails;
        Button buttonUpload;
        // Sort indicator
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

        // Hide all views initially
        holder.buttonDetails.setVisibility(View.GONE);
        holder.buttonUpload.setVisibility(View.GONE);
        holder.sortIcon.setVisibility(View.GONE);

        if (position < 4) {
            // Header row styling
            holder.textView.setVisibility(View.VISIBLE);
            holder.textView.setText(flatData.get(position));
            holder.textView.setBackgroundColor(0xFFE0E0E0);
            holder.textView.setTextColor(0xFF000000);
            holder.textView.setTextSize(16);
            
            // Set up sorting for header columns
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
            
            // Add sorting functionality for the first three columns
            if (columnIndex < 3) {
                final String finalFieldName = fieldName;
                holder.textView.setOnClickListener(v -> {
                    if (finalFieldName != null && sortCallback != null) {
                        // Toggle sort direction if clicking the same column, otherwise use ascending
                        if (finalFieldName.equals(currentSortField)) {
                            isAscending = !isAscending;
                        } else {
                            currentSortField = finalFieldName;
                            isAscending = true;
                        }
                        
                        // Notify callback
                        sortCallback.onSortRequested(finalFieldName, isAscending);
                        notifyDataSetChanged();
                    }
                });
                
                // Show sort indicator for the current sort column
                if (fieldName != null && fieldName.equals(currentSortField)) {
                    holder.sortIcon.setVisibility(View.VISIBLE);
                    holder.sortIcon.setText(isAscending ? "▲" : "▼");
                }
            }
        } else if (columnIndex == 3) {
            // Action column - show either details or upload button
            holder.textView.setVisibility(View.GONE);

            if ("GOVERNMENT_EMPLOYEE".equals(userIdentity)) {
                // Government employees can view details
                holder.buttonDetails.setVisibility(View.VISIBLE);
                holder.buttonDetails.setText("Details");
                holder.buttonDetails.setOnClickListener(v -> {
                    if (detailsCallback != null) {
                        detailsCallback.onDetailsClicked(holder.getAdapterPosition());
                    }
                });
            } else {
                // Regular users can upload documents
                holder.buttonUpload.setVisibility(View.VISIBLE);
                holder.buttonUpload.setText("Upload");
                holder.buttonUpload.setOnClickListener(v -> {
                    if (uploadCallback != null) {
                        uploadCallback.onUploadClicked(holder.getAdapterPosition());
                    }
                });
            }
        } else {
            // Data cell styling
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

    /**
     * Interface for handling upload button clicks
     */
    public interface UploadCallback {
        void onUploadClicked(int flatPosition);
    }

    private UploadCallback uploadCallback;

    /**
     * Sets the callback for upload button clicks
     *
     * @param callback The callback to invoke when upload is clicked
     */
    public void setUploadCallback(UploadCallback callback) {
        this.uploadCallback = callback;
    }

    /**
     * Interface for handling details button clicks
     */
    public interface DetailsCallback {
        void onDetailsClicked(int flatPosition);
    }

    private DetailsCallback detailsCallback;

    /**
     * Sets the callback for details button clicks
     *
     * @param callback The callback to invoke when details is clicked
     */
    public void setDetailsCallback(DetailsCallback callback) {
        this.detailsCallback = callback;
    }
    
    /**
     * Interface for handling sort requests
     */
    public interface SortCallback {
        /**
         * Called when a sort is requested
         * 
         * @param field The field to sort by
         * @param ascending True for ascending order, false for descending
         */
        void onSortRequested(String field, boolean ascending);
    }
    
    private SortCallback sortCallback;
    
    /**
     * Sets the callback for sort requests
     *
     * @param callback The callback to invoke when sorting is requested
     */
    public void setSortCallback(SortCallback callback) {
        this.sortCallback = callback;
    }
}

