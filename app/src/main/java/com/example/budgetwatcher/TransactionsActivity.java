package com.example.budgetwatcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import Model.Transaction;
import SMSAndData.DataStore;

public class TransactionsActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView tvEmpty;
    private TransactionAdapter adapter;
    private final List<Transaction> items = new ArrayList<>();

    private final BroadcastReceiver refreshReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            loadData();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        rv = findViewById(R.id.rvTransactions);
        int emptyId = getResources().getIdentifier("tvEmpty", "id", getPackageName());
        tvEmpty = (emptyId != 0) ? findViewById(emptyId) : null;
        
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TransactionAdapter(items, position -> {
            Transaction t = items.get(position);
            showDetailsDialog(t);
        });

        rv.setAdapter(adapter);
        loadData();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocalBroadcastManager.getInstance(this).registerReceiver(
                refreshReceiver, new IntentFilter(SmsReceiver.ACTION_SMS_PROCESSED));
    }

    @Override
    protected void onStop() {
        super.onStop();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(refreshReceiver);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        List<Transaction> src = DataStore.get().lastFiltered().isEmpty() 
                ? DataStore.get().transactions() 
                : DataStore.get().lastFiltered();

        items.clear();
        items.addAll(src);
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean empty = items.isEmpty();
        rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (tvEmpty != null) {
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (empty) {
                tvEmpty.setText("No transactions found.\nInject via ADB or send from Generator.");
            }
        }
    }

    private void showDetailsDialog(Transaction t) {
        new AlertDialog.Builder(this).setTitle("Transaction Details").setMessage(t.toString()).setPositiveButton("OK", (dialog, which) -> dialog.dismiss()).show();
    }
}
