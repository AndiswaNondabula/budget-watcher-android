package Rules;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;



public class TagRule {

    public String name;
    public String field;   // "description" | "type" | "issuer"
    public String regex;
    public final List<String> tags = new ArrayList<>();
    public transient Pattern compiled;

    public void compile() {
        compiled = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

}