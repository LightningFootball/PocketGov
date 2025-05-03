package com.pocketgov.passport.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.passport.model.PassportInfo;

import java.util.ArrayList;
import java.util.List;

public class IDListViewAdapter extends RecyclerView.Adapter<IDListViewAdapter.ViewHolder> {

    private List<PassportInfo> passportList;
    private List<String> flatData = new ArrayList<>();

    public IDListViewAdapter(List<PassportInfo> data) {
        this.passportList = data;
        flattenData(data);
    }

    public void updateData(List<PassportInfo> data){
        flattenData(data);
        notifyDataSetChanged();
    }
    private void flattenData(List<PassportInfo> data) {
        flatData.clear();
        for (PassportInfo passport : data) {
            flatData.add(passport.getFirstName());
            flatData.add(passport.getLastName());
            flatData.add(passport.getPassportNumber());
            flatData.add(passport.getDateOfBirth());
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.item_text);
        }
    }

    @Override
    public IDListViewAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.id_grid_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.textView.setText(flatData.get(position));
    }

    @Override
    public int getItemCount() {
        return flatData.size();
    }

//    public static void loadPreviousPage() {
//    }
//
//    public static void loadNextPage() {
//    }
//
//    public static void onSearchClicked() {
//    }
}

