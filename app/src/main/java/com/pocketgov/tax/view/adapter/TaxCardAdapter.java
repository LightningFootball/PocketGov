package com.pocketgov.tax.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pocketgov.R;
import com.pocketgov.tax.model.TaxInfo;

import java.util.List;

/**
 * Adapter for displaying tax information cards in a RecyclerView.
 * This adapter handles the creation and binding of tax information cards.
 *
 * @author Zerun Li @u8014096
 */
public class TaxCardAdapter extends RecyclerView.Adapter<TaxCardAdapter.TaxCardViewHolder> {

    private final List<TaxInfo> taxInfoList;
    private final Context context;

    /**
     * Constructor for the adapter
     *
     * @param context Context of the activity
     * @param taxInfoList List of tax information to display
     */
    public TaxCardAdapter(Context context, List<TaxInfo> taxInfoList) {
        this.context = context;
        this.taxInfoList = taxInfoList;
    }

    @NonNull
    @Override
    public TaxCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tax_card, parent, false);
        return new TaxCardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaxCardViewHolder holder, int position) {
        TaxInfo taxInfo = taxInfoList.get(position);
        
        // Set basic tax information
        holder.recordIdView.setText(taxInfo.getRecordId().toString());
        holder.payerNameView.setText(taxInfo.getTaxPayerName());
        holder.payerIdView.setText(taxInfo.getTaxPayerId());
        holder.yearView.setText(taxInfo.getYear());
        holder.incomeAmountView.setText(String.format("$%.2f", taxInfo.getIncomeAmount()));
        holder.deductionAmountView.setText(String.format("$%.2f", taxInfo.getDeductionAmount()));
        
        // Calculate tax due (simple calculation for demo purposes)
        double taxDue = (taxInfo.getIncomeAmount() - taxInfo.getDeductionAmount()) * 0.3;
        holder.dueView.setText(String.format("$%.2f", taxDue));
        
        // Set status based on tax due
        if (taxDue <= 0) {
            holder.statusView.setText(R.string.tax_paid);
            holder.statusView.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.statusView.setText(R.string.tax_unpaid);
            holder.statusView.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }
    }

    @Override
    public int getItemCount() {
        return taxInfoList.size();
    }

    /**
     * ViewHolder for tax card items in the RecyclerView
     */
    static class TaxCardViewHolder extends RecyclerView.ViewHolder {
        TextView recordIdView;
        TextView payerNameView;
        TextView payerIdView;
        TextView yearView;
        TextView incomeAmountView;
        TextView deductionAmountView;
        TextView dueView;
        TextView statusView;

        TaxCardViewHolder(View itemView) {
            super(itemView);
            recordIdView = itemView.findViewById(R.id.tax_record_id);
            payerNameView = itemView.findViewById(R.id.tax_payer_name);
            payerIdView = itemView.findViewById(R.id.tax_payer_id);
            yearView = itemView.findViewById(R.id.tax_year);
            incomeAmountView = itemView.findViewById(R.id.tax_income_amount);
            deductionAmountView = itemView.findViewById(R.id.tax_deduction_amount);
            dueView = itemView.findViewById(R.id.tax_due);
            statusView = itemView.findViewById(R.id.tax_status);
        }
    }
} 