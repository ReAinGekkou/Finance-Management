package com.example.task2assignment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnAdd = findViewById(R.id.btnAddTransaction);
        Button btnView = findViewById(R.id.btnViewTransactions);
        Button btnReport = findViewById(R.id.btnGenerateReport);

        btnAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddTransactionActivity.class)));
        btnView.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ViewTransactionsActivity.class)));
        btnReport.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ReportActivity.class)));
    }
}