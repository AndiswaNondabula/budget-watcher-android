package Processing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

import Model.AggregationItem;
import Model.Transaction;

public class Aggregator {



    public static List<AggregationItem> byTag(List<Transaction> all, String fromDate, String toDate, List<String> mustHaveTags) {

        Map<String, BigDecimal> sums = all.stream().filter(t -> inDateRange(t.getDate(), fromDate, toDate)).filter(t -> hasAllTags(t, mustHaveTags)).flatMap(t -> t.getTags().stream().map(tag -> Map.entry(tag, t.getAmount()))).collect(Collectors.groupingBy(Map.Entry::getKey, LinkedHashMap::new, Collectors.reducing(BigDecimal.ZERO, e -> e.getValue() == null ? BigDecimal.ZERO : e.getValue(), BigDecimal::add)));


        Map<String, Integer> counts = new LinkedHashMap<>();

        all.stream().filter(t -> inDateRange(t.getDate(), fromDate, toDate)).filter(t -> hasAllTags(t, mustHaveTags)).forEach(t -> {

            for (String tag : t.getTags()) {
                counts.put(tag, counts.getOrDefault(tag, 0) + 1);

            }
        });

        List<AggregationItem> out = new ArrayList<>();

        for (Map.Entry<String, BigDecimal> e : sums.entrySet()) {
            out.add(new AggregationItem(e.getKey(), e.getValue(), counts.getOrDefault(e.getKey(), 0)));
        }

        return out;

    }

    static List<AggregationItem> byMonth(List<Transaction> all, String fromDate, String toDate, List<String> mustHaveTags) {

        Map<String, SumCount> map = new LinkedHashMap<>();

        for (Transaction t : all) {

            if (!inDateRange(t.getDate(), fromDate, toDate)) continue;

            if (!hasAllTags(t, mustHaveTags)) continue;

            String key = toYearMonthKey(t.getDate());
            SumCount sc = map.getOrDefault(key, new SumCount());
            sc.add(t.getAmount());
            map.put(key, sc);

        }

        List<AggregationItem> out = new ArrayList<>();

        for (Map.Entry<String, SumCount> e : map.entrySet()) {

            out.add(new AggregationItem(e.getKey(), e.getValue().sum, e.getValue().count));

        }

        return out;

    }



    static List<AggregationItem> byYear(List<Transaction> all, String fromDate, String toDate, List<String> mustHaveTags) {

        Map<String, SumCount> map = new LinkedHashMap<>();
        for (Transaction t : all) {

            if (!inDateRange(t.getDate(), fromDate, toDate)) continue;
            if (!hasAllTags(t, mustHaveTags)) continue;
            String key = toYearKey(t.getDate());
            SumCount sc = map.getOrDefault(key, new SumCount());
            sc.add(t.getAmount());
            map.put(key, sc);

        }

        List<AggregationItem> out = new ArrayList<>();

        for (Map.Entry<String, SumCount> e : map.entrySet()) {
            out.add(new AggregationItem(e.getKey(), e.getValue().sum, e.getValue().count));
        }

        return out;

    }



    static List<AggregationItem> byWeek(List<Transaction> all, String fromDate, String toDate, List<String> mustHaveTags) {

        Map<String, SumCount> map = new LinkedHashMap<>();

        WeekFields wf = WeekFields.ISO;

        for (Transaction t : all) {

            if (!inDateRange(t.getDate(), fromDate, toDate)) continue;
            if (!hasAllTags(t, mustHaveTags)) continue;

            LocalDate dt = toLocalDate(t.getDate());
            if (dt == null) continue;

            String key = dt.getYear() + "-W" + dt.get(wf.weekOfWeekBasedYear());

            SumCount sc = map.getOrDefault(key, new SumCount());
            sc.add(t.getAmount());
            map.put(key, sc);

        }

        List<AggregationItem> out = new ArrayList<>();

        for (Map.Entry<String, SumCount> e : map.entrySet()) {
            out.add(new AggregationItem(e.getKey(), e.getValue().sum, e.getValue().count));
        }

        return out;

    }



    public static List<Transaction> filterFor(String fromDate, String toDate, List<String> mustHaveTags, List<Transaction> all) {

        List<Transaction> out = new ArrayList<>();
        for (Transaction t : all) {

            if (!inDateRange(t.getDate(), fromDate, toDate)) continue;
            if (!hasAllTags(t, mustHaveTags)) continue;
            out.add(t);

        }

        return out;

    }

    static boolean inDateRange(String d, String from, String to) {

        if (d == null) return false;

        if (from == null || from.isEmpty()) from = d; // allow open-ended

        if (to == null || to.isEmpty()) to = d;

        String kd = flip(d), kf = flip(from), kt = flip(to);
        if (kd.isEmpty() || kf.isEmpty() || kt.isEmpty()) return false;

        return kd.compareTo(kf) >= 0 && kd.compareTo(kt) <= 0;

    }

    static String flip(String d) {

        if (d == null || d.length() < 8) return "";
        String dd = d.substring(0,2), mm = d.substring(3,5), yy = d.substring(6,8);

        return yy + mm + dd; // yyMMdd string for lex compare

    }



    static boolean hasAllTags(Transaction t, List<String> required) {

        if (required == null || required.isEmpty()) return true;

        for (String r : required) {

            boolean has = false;

            for (String tg : t.getTags()) {

                if (tg.equalsIgnoreCase(r)) { has = true; break; }

            }

            if (!has) return false;

        }

        return true;

    }



    static String toYearMonthKey(String d) {

        if (d == null || d.length() < 8) return "unknown";

        String mm = d.substring(3,5), yy = d.substring(6,8);
        String yyyy = (Integer.parseInt(yy) >= 70 ? "19" + yy : "20" + yy);
        return yyyy + "-" + mm;

    }



    static String toYearKey(String d) {

        if (d == null || d.length() < 8) return "unknown";
        String yy = d.substring(6,8);

        return (Integer.parseInt(yy) >= 70 ? "19" : "20") + yy;

    }



    static LocalDate toLocalDate(String d) {

        try {

            int dd = Integer.parseInt(d.substring(0,2));
            int mm = Integer.parseInt(d.substring(3,5));
            int yy = Integer.parseInt(d.substring(6,8));
            int yyyy = (yy >= 70 ? 1900 + yy : 2000 + yy);

            return LocalDate.of(yyyy, mm, dd);

        } catch (Exception e) { return null; }

    }



    private static class SumCount {
        BigDecimal sum = BigDecimal.ZERO; int count = 0;
        void add(BigDecimal v) { if (v == null) return; sum = sum.add(v); count++; }

    }

}