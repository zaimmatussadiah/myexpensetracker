package com.zaim.myexpensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class AddEditExpenseActivity extends AppCompatActivity {

    private EditText etName, etAmount, etDate;
    private Spinner spinnerCategory;
    private Button btnSave;
    private ExpenseManager expenseManager;
    private boolean isEditMode = false;
    private String expenseId;

    private Calendar calendar;
    private int selectedYear, selectedMonth, selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_expense);

        // Initialize views
        etName = findViewById(R.id.etName);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);

        expenseManager = new ExpenseManager(this);

        // Initialize calendar
        calendar = Calendar.getInstance();
        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH);
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);

        // Setup kategori spinner
        String[] categories = {"Makanan", "Transportasi", "Hiburan", "Belanja", "Kesehatan", "Pendidikan", "Lainnya"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Set tanggal hari ini secara default
        updateDateDisplay();

        // Set EditText tanggal jadi read-only dan buka DatePicker saat diklik
        etDate.setFocusable(false);
        etDate.setClickable(true);
        etDate.setOnClickListener(v -> showDatePickerDialog());

        // Cek apakah mode edit
        if (getIntent().hasExtra("expense_id")) {
            isEditMode = true;
            setTitle("Edit Transaksi");
            loadExpenseData();
        } else {
            setTitle("Tambah Transaksi");
        }

        // Save button click
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedYear = year;
                    selectedMonth = month;
                    selectedDay = dayOfMonth;
                    updateDateDisplay();
                },
                selectedYear,
                selectedMonth,
                selectedDay
        );
        datePickerDialog.show();
    }

    private void updateDateDisplay() {
        calendar.set(selectedYear, selectedMonth, selectedDay);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        etDate.setText(sdf.format(calendar.getTime()));
    }

    private void loadExpenseData() {
        expenseId = getIntent().getStringExtra("expense_id");
        String name = getIntent().getStringExtra("expense_name");
        double amount = getIntent().getDoubleExtra("expense_amount", 0);
        String category = getIntent().getStringExtra("expense_category");
        String date = getIntent().getStringExtra("expense_date");

        etName.setText(name);
        etAmount.setText(String.valueOf((int) amount));

        // Parse dan set tanggal yang sudah ada
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date parsedDate = sdf.parse(date);
            if (parsedDate != null) {
                calendar.setTime(parsedDate);
                selectedYear = calendar.get(Calendar.YEAR);
                selectedMonth = calendar.get(Calendar.MONTH);
                selectedDay = calendar.get(Calendar.DAY_OF_MONTH);
                updateDateDisplay();
            }
        } catch (Exception e) {
            // Jika gagal parse, gunakan tanggal hari ini
            etDate.setText(date);
        }

        // Set spinner selection
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerCategory.getAdapter();
        int position = adapter.getPosition(category);
        if (position >= 0) {
            spinnerCategory.setSelection(position);
        }

        btnSave.setText("Update");
    }

    private void saveExpense() {
        String name = etName.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();

        // Validasi
        if (name.isEmpty()) {
            etName.setError("Nama transaksi tidak boleh kosong");
            etName.requestFocus();
            return;
        }

        if (amountStr.isEmpty()) {
            etAmount.setError("Nominal tidak boleh kosong");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Nominal harus lebih dari 0");
                etAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Format nominal tidak valid");
            etAmount.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            etDate.setError("Tanggal tidak boleh kosong");
            etDate.requestFocus();
            return;
        }

        // Simpan atau update
        if (isEditMode) {
            Expense expense = new Expense(expenseId, name, amount, category, date);
            expenseManager.updateExpense(expenseId, expense);
            Toast.makeText(this, "Transaksi berhasil diupdate", Toast.LENGTH_SHORT).show();
        } else {
            String id = UUID.randomUUID().toString();
            Expense expense = new Expense(id, name, amount, category, date);
            expenseManager.addExpense(expense);
            Toast.makeText(this, "Transaksi berhasil ditambahkan", Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
        finish();
    }
}