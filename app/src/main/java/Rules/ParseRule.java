package Rules;



import java.util.regex.Pattern;

public class ParseRule {
    public final String issuer;
    public final Pattern pattern;

    public ParseRule(String issuer, Pattern pattern) {
        this.issuer = issuer;
        this.pattern = pattern;

    }

}