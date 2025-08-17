package com.example.task2assignment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.NumberFormat;

public class ReportActivity extends AppCompatActivity {
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        dbHelper = new DBHelper(this);
        generateReport();

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void generateReport() {
        double income = dbHelper.getTotalIncome();
        double expenses = dbHelper.getTotalExpense();
        double balance = income - expenses;

        NumberFormat format = NumberFormat.getCurrencyInstance();

        TextView tvIncome = findViewById(R.id.tvIncome);
        TextView tvExpense = findViewById(R.id.tvExpense);
        TextView tvBalance = findViewById(R.id.tvBalance);

        tvExpense.setText("Expense: " + format.format(expenses));
        tvIncome.setText("Income: " + format.format(income));
        tvBalance.setText("Balance: " + format.format(balance));
    }
}