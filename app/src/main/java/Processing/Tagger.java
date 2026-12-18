package Processing;
import Rules.TagRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import Model.Transaction;


public class Tagger {

    private static final List<TagRule> RULES = new ArrayList<>();

    static {

        addRule(make("Restaurant", "description", "\\b(seattlecoff|steers|spur|kfc|mcdonald|burger|pizza|walmer|eastern)\\b", "expense,food,restaurant"));
        addRule(make("Groceries", "description", "\\b(pnp|pick ?n ?pay|checkers|shoprite|spar|woolworths)\\b", "expense,food,groceries"));
        addRule(make("Utilities/Mobile", "description", "\\b(airtime|electricity|mtn|vodacom|telkom)\\b", "expense,utilities,mobile"));
        addRule(make("Transport", "description", "\\b(uber|bolt|fuel|shell|engen)\\b", "expense,transport"));
        addRule(make("Income types", "type", "dep|transf\\.?","income"));

    }



    private static TagRule make(String name, String field, String rx, String tagsCsv) {

        TagRule t = new TagRule();
        t.name = name; t.field = field; t.regex = rx;
        for (String s : tagsCsv.split(",")) if (!s.trim().isEmpty()) t.tags.add(s.trim());
        t.compile();
        return t;

    }



    public static void addRule(TagRule r) {
        if (r == null) return;
        r.compile();
        RULES.add(r);
    }



    public static Transaction applyTags(Transaction t) {

        if (t == null) return null;

        if (t.getAmount() != null) {
            if (t.isInflow()){
                t.addTag("income");
            }
            if (t.isOutflow()){
                t.addTag("expense");
            }

        }

        String desc = (t.getDescription() == null ? "" : t.getDescription());
        String type = (t.getType() == null ? "" : t.getType().toCode());
        String issuer = (t.getIssuer() == null ? "" : t.getIssuer());

        for (TagRule r : RULES) {
            String value;
            switch (String.valueOf(r.field).toLowerCase(Locale.ROOT)) {
                case "type":
                    value = type;
                    break;
                case "issuer":
                    value = issuer;
                    break;
                default: value = desc;

            }
            if (r.compiled != null && r.compiled.matcher(value).find()) {
                for (String tg : r.tags){
                    t.addTag(tg);
                }
            }
        }

        return t;

    }

}