package Model;



import java.io.Serializable;

import java.math.BigDecimal;

import java.text.DecimalFormat;

import java.util.ArrayList;

import java.util.List;

import java.util.Objects;



public class Transaction implements Serializable {


    private String accountId;
    private String issuer;
    private String accountLabel;
    private String instCode;
    private String contactNum;

    private TransactionType type;
    private String date;
    private String description;
    private BigDecimal amount;
    private BigDecimal availableBalance;



    // ---- extras ----
    private String currency = "R";
    private String rawBody;
    private List<String> tags = new ArrayList<>();
    public Transaction() { }

    public Transaction(String issuer, String accountLabel, TransactionType type, String date, String description, BigDecimal amount) {

        this.issuer = safe(issuer);
        this.accountLabel = safe(accountLabel);
        this.type = (type == null ? TransactionType.OTHER : type);
        this.date = safe(date);
        this.description = safe(description);
        this.amount = amount;

    }



    public Transaction(String issuer, String accountLabel, TransactionType type, String date, String description, BigDecimal amount, BigDecimal availableBalance, String contactNum, String instCode) {
        this(issuer, accountLabel, type, date, description, amount);
        this.availableBalance = availableBalance;
        this.contactNum = safe(contactNum);
        this.instCode = safe(instCode);
    }

    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = safe(issuer); }
    public String getAccountLabel() { return accountLabel; }
    public void setAccountLabel(String accountLabel) { this.accountLabel = safe(accountLabel); }
    public String getContactNum() { return contactNum; }
    public void setContactNum(String contactNum) { this.contactNum = safe(contactNum); }
    public String getInstCode() { return instCode; }
    public void setInstCode(String instCode) { this.instCode = safe(instCode); }
    public String getAccountId() { return accountId; }

    public void setAccountId(String accountId) { this.accountId = safe(accountId); }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = (type == null ? TransactionType.OTHER : type); }

    public String getDate() { return date; }

    public void setDate(String date) { this.date = safe(date); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = safe(description); }
    public BigDecimal getAmount() { return amount; }

    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getAvailableBalance() { return availableBalance; }

    public void setAvailableBalance(BigDecimal availableBalance) { this.availableBalance = availableBalance; }

    public String getCurrency() { return currency; }

    public void setCurrency(String currency) {
        this.currency = (currency == null || currency.isBlank()) ? "R" : currency.trim();
    }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = (tags == null) ? new ArrayList<>() : tags; }

    public void addTag(String tag) {

        if (tag != null && !tag.trim().isEmpty()) tags.add(tag.trim());
    }


    public String getRawBody() { return rawBody; }

    public void setRawBody(String rawBody) { this.rawBody = rawBody; }


    public boolean isOutflow() { return amount != null && amount.signum() < 0; }
    public boolean isInflow()  { return amount != null && amount.signum() > 0; }


    public static BigDecimal parseRand(String value) {

        if (value == null) return BigDecimal.ZERO;
        String cleaned = value.replace("R", "").replace(",", "").trim();
        if (cleaned.isEmpty() || "-".equals(cleaned)) return BigDecimal.ZERO;
        return new BigDecimal(cleaned);

    }


    public String formatMoney(BigDecimal value) {
        if (value == null) return currency + "0.00";
        DecimalFormat df = new DecimalFormat("#,##0.00");
        String sign = value.signum() < 0 ? "-" : "";
        BigDecimal abs = value.abs();
        return currency + sign + df.format(abs);
    }

    private static String safe(String s) { return (s == null) ? "" : s.trim(); }

    private static String safeOrEmpty(String s) { return s == null ? "" : s; }

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();

        // use null-safe local copies so default constructor doesn't NPE
        String issuerSafe = safeOrEmpty(issuer);
        String accountLabelSafe = safeOrEmpty(accountLabel);
        String dateSafe = safeOrEmpty(date);
        String descSafe = safeOrEmpty(description);

        if (!issuerSafe.isEmpty()) sb.append(issuerSafe).append(": ");
        if (!accountLabelSafe.isEmpty()) sb.append(accountLabelSafe).append(", ");
        String typeCode = (type == null ? "Other" : type.toCode());
        sb.append(typeCode).append(", ");

        if (!dateSafe.isEmpty()) sb.append(dateSafe).append(" ");
        if (!descSafe.isEmpty()) sb.append(descSafe).append(", ");

        sb.append(formatMoney(amount));

        boolean appendedExtra = false;

        if (availableBalance != null) {
            sb.append(", ");
            if ("WFS".equalsIgnoreCase(issuerSafe)) {
                sb.append("Total Avail Bal ").append(formatMoney(availableBalance));
            } else {
                sb.append("Available ").append(formatMoney(availableBalance));
            }
            appendedExtra = true;
        }

        if (contactNum != null && !contactNum.isEmpty()) {
            sb.append(appendedExtra ? ". " : ", ");
            sb.append("Help ").append(contactNum);
            appendedExtra = true;
        }

        if (instCode != null && !instCode.isEmpty()) {
            sb.append(appendedExtra ? "; " : ", ");
            sb.append(instCode);
        }
        return sb.toString();

    }



    @Override

    public boolean equals(Object o) {

        if (this == o) return true;

        if (!(o instanceof Transaction)) return false;

        Transaction that = (Transaction) o;

        return Objects.equals(issuer, that.issuer) &&

                Objects.equals(accountLabel, that.accountLabel) &&

                type == that.type &&

                Objects.equals(date, that.date) &&

                Objects.equals(description, that.description) &&

                Objects.equals(amount, that.amount) &&

                Objects.equals(availableBalance, that.availableBalance);

    }



    @Override

    public int hashCode() {

        return Objects.hash(issuer, accountLabel, type, date, description, amount, availableBalance);

    }

}