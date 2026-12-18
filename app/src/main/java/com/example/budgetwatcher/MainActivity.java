package com.example.budgetwatcher;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import Model.Transaction;
import SMSAndData.DataStore;
import SMSAndData.SmsRepository;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_SMS_PERMS = 2001;

    private TextView tvStatus;
    private Button btnLoad, btnTransactions, btnAggregations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus        = findViewById(R.id.tvStatus);
        btnLoad         = findViewById(R.id.btnLoad);
        btnTransactions = findViewById(R.id.btnTransactions);
        btnAggregations = findViewById(R.id.btnAggregations);

        int rulesId = getResources().getIdentifier("btnRules", "id", getPackageName());
        if (rulesId != 0) {
            View btnRules = findViewById(rulesId);
            if (btnRules != null) {
                btnRules.setOnClickListener(v ->
                        startActivity(new Intent(MainActivity.this, RulesActivity.class)));
            }
        }

        btnLoad.setOnClickListener(v -> checkPermissionsAndLoad());
        btnTransactions.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TransactionsActivity.class)));
        btnAggregations.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AggregationsActivity.class)));

        updateStatusFromStore();
        requestSmsPermissions();
    }

    private void checkPermissionsAndLoad() {
        if (hasSmsPermissions()) {
            loadSmsNow();
        } else {
            requestSmsPermissions();
        }
    }

    private boolean hasSmsPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
               ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestSmsPermissions() {
        List<String> permissions = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_SMS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.RECEIVE_SMS);
        }

        if (!permissions.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), REQ_SMS_PERMS);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatusFromStore();
    }

    private void loadSmsNow() {
        List<Transaction> loaded = new SmsRepository().loadAndParse(this);
        DataStore.get().setTransactions(loaded);
        DataStore.get().setLastFiltered(null);

        Toast.makeText(this, "Parsed " + loaded.size() + " transactions", Toast.LENGTH_SHORT).show();
        updateStatusFromStore();
    }

    private void updateStatusFromStore() {
        if (tvStatus == null) return;
        int n = DataStore.get().transactions().size();
        tvStatus.setText(n == 0
                ? "No financial messages loaded yet.\nTap Load/Refresh after sending test SMS."
                : "Loaded " + n + " transactions.\nOpen Transactions or Aggregations.");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_SMS_PERMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updateStatusFromStore();
            } else {
                Toast.makeText(this, "SMS permissions denied. App won't work correctly.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
