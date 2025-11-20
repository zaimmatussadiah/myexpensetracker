package com.zaim.myexpensetracker;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseClickListener {

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private ExpenseManager expenseManager;
    private TextView tvTotalExpense;
    private FloatingActionButton fabAdd;

    private static final int REQUEST_ADD_EXPENSE = 1;
    private static final int REQUEST_EDIT_EXPENSE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
 
        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        fabAdd = findViewById(R.id.fabAdd);

        // Initialize ExpenseManager
        expenseManager = new ExpenseManager(this);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Expense> expenses = expenseManager.getExpenses();
        adapter = new ExpenseAdapter(expenses, this);
        recyclerView.setAdapter(adapter);

        // Update total
        updateTotal();

        // Add button click
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
            startActivityForResult(intent, REQUEST_ADD_EXPENSE);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            refreshData();
        }
    }

    private void refreshData() {
        List<Expense> expenses = expenseManager.getExpenses();
        adapter.updateData(expenses);
        updateTotal();
    }

    private void updateTotal() {
        double total = expenseManager.getTotalExpense();
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        tvTotalExpense.setText(formatter.format(total));
    }

    @Override
    public void onEditClick(Expense expense) {
        Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
        intent.putExtra("expense_id", expense.getId());
        intent.putExtra("expense_name", expense.getName());
        intent.putExtra("expense_amount", expense.getAmount());
        intent.putExtra("expense_category", expense.getCategory());
        intent.putExtra("expense_date", expense.getDate());
        startActivityForResult(intent, REQUEST_EDIT_EXPENSE);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus transaksi \"" + expense.getName() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    expenseManager.deleteExpense(expense.getId());
                    refreshData();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}