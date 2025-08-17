package com.example.task2assignment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private EditText etAmount, etDate, etCategory;
    private RadioGroup rgType;
    private int transactionId = -1;
    private Calendar selectedDate = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        dbHelper = new DBHelper(this);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etCategory = findViewById(R.id.etCategory);
        rgType = findViewById(R.id.rgType);
        setupInputFilters();

        // Check if editing existing transaction
        transactionId = getIntent().getIntExtra("id", -1);
        if (transactionId != -1) {
            Transaction transaction = dbHelper.getTransactionById(transactionId);
            if (transaction != null) {
                etAmount.setText(String.valueOf(transaction.getAmount()));
                etDate.setText(transaction.getDate());
                etCategory.setText(transaction.getCategory());

                // Parse existing date
                if (transaction.getDate() != null && transaction.getDate().matches("\\d{4}-\\d{2}-\\d{2}")) {
                    String[] dateParts = transaction.getDate().split("-");
                    selectedDate.set(
                            Integer.parseInt(dateParts[0]),
                            Integer.parseInt(dateParts[1]) - 1, // Month is 0-based
                            Integer.parseInt(dateParts[2])
                    );
                }

                // Set radio button
                if (transaction.getType().equals("INCOME")) {
                    rgType.check(R.id.rbIncome);
                } else {
                    rgType.check(R.id.rbExpense);
                }
            }
        }

        etDate.setOnClickListener(v -> showDatePickerDialog());

        etDate.setFocusable(false);
        etDate.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showDatePickerDialog();
            }
        });

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void setupInputFilters() {
        // Amount filter - only numbers and decimal point
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER |
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    updateDateInView();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateInView() {
        String dateFormat = "yyyy-MM-dd";
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.getDefault());
        etDate.setText(sdf.format(selectedDate.getTime()));
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString();
        String date = etDate.getText().toString();
        String category = etCategory.getText().toString();

        int selectedId = rgType.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Please select transaction type", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton radioButton = findViewById(selectedId);
        String type = radioButton.getText().toString().toUpperCase();

        // Validation
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (date.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (category.isEmpty()) {
            Toast.makeText(this, "Please enter category", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        Transaction transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setDate(date);
        transaction.setCategory(category);
        transaction.setType(type);

        if (transactionId == -1) {
            long id = dbHelper.insertTransaction(transaction);
            if (id != -1) {
                Toast.makeText(this, "Transaction saved!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
            }
        } else {
            transaction.setId(transactionId);
            int count = dbHelper.updateTransaction(transaction);
            if (count > 0) {
                Toast.makeText(this, "Transaction updated!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        }
    }
}