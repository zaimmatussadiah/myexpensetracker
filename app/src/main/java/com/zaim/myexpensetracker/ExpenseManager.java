package com.zaim.myexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ExpenseManager {
    private static final String PREF_NAME = "ExpensePrefs";
    private static final String KEY_EXPENSES = "expenses";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public ExpenseManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Simpan semua data expense
    public void saveExpenses(List<Expense> expenses) {
        String json = gson.toJson(expenses);
        sharedPreferences.edit().putString(KEY_EXPENSES, json).apply();
    }

    // Ambil semua data expense
    public List<Expense> getExpenses() {
        String json = sharedPreferences.getString(KEY_EXPENSES, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Expense>>(){}.getType();
        return gson.fromJson(json, type);
    }

    // Tambah expense baru
    public void addExpense(Expense expense) {
        List<Expense> expenses = getExpenses();
        expenses.add(expense);
        saveExpenses(expenses);
    }

    // Update expense
    public void updateExpense(String id, Expense updatedExpense) {
        List<Expense> expenses = getExpenses();
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(id)) {
                expenses.set(i, updatedExpense);
                break;
            }
        }
        saveExpenses(expenses);
    }

    // Hapus expense
    public void deleteExpense(String id) {
        List<Expense> expenses = getExpenses();
        expenses.removeIf(expense -> expense.getId().equals(id));
        saveExpenses(expenses);
    }

    // Hitung total pengeluaran
    public double getTotalExpense() {
        List<Expense> expenses = getExpenses();
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }
}