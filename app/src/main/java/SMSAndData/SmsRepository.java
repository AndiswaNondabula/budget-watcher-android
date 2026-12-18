package SMSAndData;



import android.content.Context;

import android.database.Cursor;

import android.net.Uri;

import android.provider.Telephony;

import android.util.Log;


import Processing.BankParser;
import Processing.Tagger;

import java.util.ArrayList;

import java.util.List;

import Model.Transaction;


public class SmsRepository {



    private static final String TAG = "SmsRepository";

    public List<Transaction> loadAndParse(Context ctx) {

        List<SmsRow> raw = readInbox(ctx);
        List<Transaction> out = new ArrayList<>();

        Log.d(TAG, "Read " + raw.size() + " raw SMS rows");



        for (SmsRow r : raw) {

            if (!BankParser.looksLikeBankMessage(r.body)) continue;

            Transaction t = BankParser.parse(r.body);

            if (t != null) {
                t.setRawBody(r.body);
                out.add(Tagger.applyTags(t));
            }

        }
        Log.d(TAG, "Parsed " + out.size() + " transactions");
        return out;

    }



    private static class SmsRow {

        final String address, body;
        SmsRow(String address, String body) { this.address = address; this.body = body; }

    }



    private List<SmsRow> readInbox(Context ctx) {

        List<SmsRow> list = new ArrayList<>();
        Uri uri = Telephony.Sms.Inbox.CONTENT_URI; // content://sms/inbox
        String[] cols = new String[]{ Telephony.Sms.ADDRESS, Telephony.Sms.BODY };
        Cursor c = null;

        try {

            c = ctx.getContentResolver().query(uri, cols, null, null, Telephony.Sms.DEFAULT_SORT_ORDER);
            if (c == null) return list;
            final int iAddr = c.getColumnIndex(Telephony.Sms.ADDRESS);
            final int iBody = c.getColumnIndex(Telephony.Sms.BODY);

            while (c.moveToNext()) {
                String addr = safe(iAddr >= 0 ? c.getString(iAddr) : null);
                String body = safe(iBody >= 0 ? c.getString(iBody) : null);
                if (!body.isEmpty()) list.add(new SmsRow(addr, body));

            }

        } catch (SecurityException se) {

            Log.w(TAG, "READ_SMS permission missing or restricted", se);

        } finally {

            if (c != null) c.close();

        }

        return list;

    }



    private static String safe(String s) { return s == null ? "" : s; }

}