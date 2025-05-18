package com.pocketgov.tax.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.tax.model.TaxInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying tax information in a RecyclerView with a grid layout.
 * The adapter supports sorting, filtering, and displaying actions (such as viewing details or uploading documents)
 * based on the user's identity.
 *
 * This adapter is designed to work with a grid layout where each row contains
 * four columns: Name, Year, Tax No., and Action.
 *
 * @author Ying Chang @u7905019
 */
public class TaxListViewAdapter extends RecyclerView.Adapter<TaxListViewAdapter.ViewHolder> {

    private final List<TaxInfo> taxList;
    private final List<String> flatData = new ArrayList<>();
    private final String userIdentity;

    // Sorting related properties
    private String currentSortField = null;  // Current field for sorting
    private boolean isAscending = true;  // Sort direction
    private UploadCallback uploadCallback;
    private DetailsCallback detailsCallback;
    private SortCallback sortCallback;

    /**
     * Constructor for the adapter
     *
     * @param data         The list of passport information to display
     * @param userIdentity The identity of the current user, determines available actions
     */
    public TaxListViewAdapter(List<TaxInfo> data, String userIdentity) {
        this.taxList = data;
        this.userIdentity = userIdentity;
        flattenData(data);
    }

    /**
     * Updates the data displayed in the adapter
     *
     * @param data New list of passport information to display
     */
    public void updateData(List<TaxInfo> data) {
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
    private void flattenData(List<TaxInfo> data) {
        flatData.clear();

        // Add header row
        flatData.add("Name");
        flatData.add("Year");
        flatData.add("Tax No.");
        flatData.add("Action");

        // Add data rows
        for (TaxInfo tax : data) {
            flatData.add(tax.getTaxPayerName());
            flatData.add(tax.getYear());
            flatData.add(tax.getRecordId().toString());
            flatData.add("");
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grid_id, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Binds data to each item view of the RecyclerView. It determines the content, style, and behavior based on the index of the current item.
     *
     * This method is responsible for:
     * 1. Binding data to the corresponding views (TextView and buttons) of each item.
     * 2. Applying different styles and behavior depending on the type of the item (e.g., header row or data row).
     * 3. Enabling sorting functionality for sortable columns (e.g., Name, Year, Tax Number). Clicking on the header row triggers a sort operation (ascending or descending).
     * 4. Dynamically showing different action buttons (e.g., "View Details" or "Upload") based on the user's identity (e.g., government employee or regular user).
     *
     * @param holder The view holder for the current item, which holds the views to be bound with data.
     * @param position The position index of the current item. It's used to calculate the column index and determine whether the item is a header row or a data row.
     *
     */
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

    /**
     * Returns the number of items in the adapter.
     * @return The total number of items in the adapter
     */
    @Override
    public int getItemCount() {
        return flatData.size();
    }

    /**
     * Sets the callback for upload button clicks
     *
     * @param callback The callback to invoke when upload is clicked
     */
    public void setUploadCallback(UploadCallback callback) {
        this.uploadCallback = callback;
    }

    /**
     * Sets the callback for details button clicks
     *
     * @param callback The callback to invoke when details is clicked
     */
    public void setDetailsCallback(DetailsCallback callback) {
        this.detailsCallback = callback;
    }

    /**
     * Sets the callback for sort requests
     *
     * @param callback The callback to invoke when sorting is requested
     */
    public void setSortCallback(SortCallback callback) {
        this.sortCallback = callback;
    }

    /**
     * Interface for handling upload button clicks
     */
    public interface UploadCallback {
        void onUploadClicked(int flatPosition);
    }

    /**
     * Interface for handling details button clicks
     */
    public interface DetailsCallback {
        void onDetailsClicked(int flatPosition);
    }

    /**
     * Interface for handling sort requests
     */
    public interface SortCallback {
        /**
         * Called when a sort is requested
         *
         * @param field     The field to sort by
         * @param ascending True for ascending order, false for descending
         */
        void onSortRequested(String field, boolean ascending);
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

        /**
         * Constructor for the ViewHolder
         * @param view The view for the item
         */
        public ViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.item_text);
            buttonDetails = view.findViewById(R.id.item_button_details);
            buttonUpload = view.findViewById(R.id.item_button_upload);
            sortIcon = view.findViewById(R.id.sort_icon);
        }
    }
}

