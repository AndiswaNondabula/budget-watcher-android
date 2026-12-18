package Model;
import java.math.BigDecimal;

public class AggregationItem {
    public final String key;
    public final BigDecimal total;
    public final int count;

    public AggregationItem(String key, BigDecimal total, int count) {
        this.key = key;
        this.total = total;
        this.count = count;

    }

}