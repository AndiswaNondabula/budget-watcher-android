package com.example.budgetwatcher;



import android.Manifest;

import android.app.Activity;

import android.content.Intent;

import android.content.pm.PackageManager;

import android.widget.Toast;



import androidx.core.app.ActivityCompat;

import androidx.core.content.ContextCompat;



import java.util.List;

import Model.Transaction;
import SMSAndData.DataStore;
import SMSAndData.SmsRepository;

public class InboxLoader {


    private static final int REQ_READ_SMS = 4242;

    public static void loadAndShow(Activity activity) {

        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_SMS}, REQ_READ_SMS);
            Toast.makeText(activity, "Grant SMS permission, then tap again.", Toast.LENGTH_SHORT).show();

            return;

        }

        List<Transaction> tx = new SmsRepository().loadAndParse(activity);
        DataStore.get().setTransactions(tx);
        DataStore.get().setLastFiltered(null);
        Toast.makeText(activity, "Parsed " + tx.size() + " transactions", Toast.LENGTH_SHORT).show();


        activity.startActivity(new Intent(activity, TransactionsActivity.class));

    }

}