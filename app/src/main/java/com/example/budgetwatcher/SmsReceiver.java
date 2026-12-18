package com.example.budgetwatcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import android.widget.Toast;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import Model.Transaction;
import Processing.BankParser;
import Processing.Tagger;
import SMSAndData.DataStore;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";
    public static final String ACTION_SMS_PROCESSED = "com.example.budgetwatcher.SMS_PROCESSED";

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                String format = bundle.getString("format");
                Object[] pdus = (Object[]) bundle.get("pdus");
                
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        SmsMessage sms;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            sms = SmsMessage.createFromPdu((byte[]) pdu, format);
                        } else {
                            sms = SmsMessage.createFromPdu((byte[]) pdu);
                        }
                        
                        String body = sms.getMessageBody();
                        Log.d(TAG, "Received SMS: " + body);

                        if (BankParser.looksLikeBankMessage(body)) {
                            Transaction t = BankParser.parse(body);
                            if (t != null) {
                                Tagger.applyTags(t);
                                DataStore.get().transactions().add(0, t);
                                
                                // Notify UI to refresh
                                LocalBroadcastManager.getInstance(context)
                                    .sendBroadcast(new Intent(ACTION_SMS_PROCESSED));
                                
                                Toast.makeText(context, "New transaction detected!", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
            }
        }
    }
}
