package Processing;



import android.content.Context;



import java.text.ParseException;

import java.text.SimpleDateFormat;

import java.util.ArrayList;

import java.util.Date;

import java.util.HashSet;

import java.util.List;

import java.util.Locale;

import java.util.Set;

import Model.Transaction;
import SMSAndData.SmsRepository;


public class MessageProcessor {

    private static final SimpleDateFormat DF = new SimpleDateFormat("dd/MM/yy", Locale.US);


    private static Date parseOrNull(String s) {

        if (s == null || s.trim().isEmpty()) return null;
        try { return DF.parse(s.trim()); } catch (ParseException e) { return null; }

    }



    private static boolean dateInRange(String dateStr, Date from, Date to) {

        if (from == null && to == null) return true;

        Date d = parseOrNull(dateStr);

        if (d == null) return false;

        if (from != null && d.before(from)) return false;

        if (to != null && d.after(to)) return false;

        return true;

    }



    private static boolean hasAllTags(Transaction t, Set<String> required) {

        if (required == null || required.isEmpty()) return true;

        if (t == null || t.getTags() == null) return false;

        Set<String> lower = new HashSet<>();

        for (String tg : t.getTags()) if (tg != null)

            lower.add(tg.trim().toLowerCase(Locale.ROOT));

        return lower.containsAll(required);

    }

}