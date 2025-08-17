package com.example.task2assignment;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.TextView;
import java.util.List;
import java.text.NumberFormat;

public class TransactionAdapter extends ArrayAdapter<Transaction> {
    private Context context;
    private List<Transaction> transactions;

    public TransactionAdapter(Context context, List<Transaction> transactions) {
        super(context, R.layout.activity_transaction_adapter, transactions);
        this.context = context;
        this.transactions = transactions;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.activity_transaction_adapter, parent, false);
        }

        Transaction transaction = getItem(position);
        TextView tvTransaction = convertView.findViewById(R.id.tvTransaction);
        RadioButton radioSelector = convertView.findViewById(R.id.radioSelector);

        NumberFormat format = NumberFormat.getCurrencyInstance();
        String amount = format.format(transaction.getAmount());
        String type = transaction.getType().equals("INCOME") ? "Income" : "Expense";

        String text = transaction.getDate() + " - " + type + ": " + amount + " - " + transaction.getCategory();
        tvTransaction.setText(text);

        radioSelector.setChecked(false);

        return convertView;
    }
}