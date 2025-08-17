package com.example.task2assignment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ViewTransactionsActivity extends AppCompatActivity {
    private ListView lvTransactions;
    private DBHelper dbHelper;
    private Button btnBack, btnEdit, btnDelete;
    private TransactionAdapter adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_transactions);

        dbHelper = new DBHelper(this);
        lvTransactions = findViewById(R.id.lvTransactions);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        // Initialize adapter
        adapter = new TransactionAdapter(this, new ArrayList<>());
        lvTransactions.setAdapter(adapter);
        loadTransactions();

        lvTransactions.setOnItemClickListener((parent, view, position, id) -> {
            // Clear previous selection
            if (selectedPosition != -1) {
                View prevView = lvTransactions.getChildAt(selectedPosition - lvTransactions.getFirstVisiblePosition());
                if (prevView != null) {
                    RadioButton prevRadio = prevView.findViewById(R.id.radioSelector);
                    prevRadio.setChecked(false);
                }
            }

            // Set new selection
            selectedPosition = position;
            RadioButton radio = view.findViewById(R.id.radioSelector);
            radio.setChecked(true);

            btnEdit.setEnabled(true);
            btnDelete.setEnabled(true);
        });

        btnEdit.setOnClickListener(v -> {
            if (selectedPosition != -1) {
                Transaction transaction = adapter.getItem(selectedPosition);
                Intent intent = new Intent(ViewTransactionsActivity.this, AddTransactionActivity.class);
                intent.putExtra("id", transaction.getId());
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (selectedPosition != -1) {
                Transaction transaction = adapter.getItem(selectedPosition);
                int result = dbHelper.deleteTransaction(transaction.getId());
                if (result > 0) {
                    Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();

                    // Remove item from adapter
                    adapter.remove(transaction);
                    adapter.notifyDataSetChanged();

                    // Reset selection
                    selectedPosition = -1;
                    btnEdit.setEnabled(false);
                    btnDelete.setEnabled(false);
                } else {
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadTransactions() {
        ArrayList<Transaction> transactions = dbHelper.getAllTransactions();
        adapter.clear();
        adapter.addAll(transactions);
        adapter.notifyDataSetChanged();

        // Reset selection
        selectedPosition = -1;
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }
}