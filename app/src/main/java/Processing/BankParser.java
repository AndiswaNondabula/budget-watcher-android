package Processing;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import Model.Transaction;
import Model.TransactionType;

public class BankParser {

    private static final List<Pattern> LOOKS_LIKE = new ArrayList<>();

    static {
        LOOKS_LIKE.add(Pattern.compile("(?i)\\b(Absa|WFS|FNB|Nedbank|Capitec|Standard)\\b"));
        LOOKS_LIKE.add(Pattern.compile("(?i)\\b(Available|Avail\\s*Bal)\\b"));
    }

    public static boolean looksLikeBankMessage(String body) {
        if (body == null) return false;
        for (Pattern p : LOOKS_LIKE) {
            if (p.matcher(body).find()) return true;
        }
        return false;
    }

    private static final List<ParseRule> RULES = new ArrayList<>();

    private static final String FLEX_PATTERN = "(?i)(?<issuer>Absa|WFS|FNB|Nedbank|Capitec|Standard)[:\\s]+(?<acc>[A-Za-z0-9 ]+?)[,\\s]+(?<type>[A-Za-z. ]+?)[,\\s]+(?<date>\\d{2}/\\d{2}/\\d{2,4})\\s+(?<desc>.*?),\\s*R?\\s*(?<amount>-?[\\d,]+\\.\\d{2})(?:.*?(?:Available|Avail\\s*Bal)\\s*R?\\s*(?<avail>[\\d,]+\\.\\d{2}))?.*";

    static {
        RULES.add(new ParseRule("General", Pattern.compile(FLEX_PATTERN)));
    }

    public static Transaction parse(String body) {
        if (body == null) return null;
        for (ParseRule rule : RULES) {
            Matcher m = rule.pattern.matcher(body);
            if (m.find()) {
                String issuer = g(m, "issuer");
                return buildFromMatch(issuer, m);
            }
        }
        return null;
    }

    private static Transaction buildFromMatch(String issuer, Matcher m) {
        String acc   = g(m, "acc");
        String typeS = g(m, "type");
        String date  = g(m, "date");
        String desc  = g(m, "desc");
        String amtS  = g(m, "amount");
        String balS  = g(m, "avail");

        TransactionType t = TransactionType.fromCode(shortenTypeCode(typeS));
        BigDecimal amt    = Transaction.parseRand("R" + amtS);
        BigDecimal bal    = (balS.isEmpty() ? null : Transaction.parseRand("R" + balS));

        return new Transaction(issuer, acc, t, date, desc, amt, bal, "", "");
    }

    private static String shortenTypeCode(String s) {
        if (s == null) return "";
        String x = s.trim().toLowerCase();
        if (x.contains("pur") || x.contains("auth")) return "pur";
        if (x.contains("wth")) return "wthdr";
        if (x.contains("dep")) return "dep";
        if (x.contains("pm"))  return "pmnt";
        if (x.contains("sch")) return "sch t";
        if (x.contains("tran"))return "transf.";
        return x;
    }

    private static String g(Matcher m, String name) {
        try {
            String v = m.group(name);
            return v == null ? "" : v.trim();
        } catch (IllegalArgumentException e) {
            return "";
        }
    }

    public static void addRule(String iss, String rx) {
    }

    public static void addLooksLikeKeyword(String k) {
    }

    public static class ParseRule {
        public final String issuer;
        public final Pattern pattern;
        public ParseRule(String issuer, Pattern pattern) {
            this.issuer = issuer;
            this.pattern = pattern;
        }
    }
}
