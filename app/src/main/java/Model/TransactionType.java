package Model;

public enum TransactionType {
        PURCHASE,
        WITHDRAWAL,
        DEPOSIT,
        PAYMENT,
        DEBIT_ORDER,
        TRANSFER,
        OTHER;


        public static TransactionType fromCode(String code) {
            if (code == null) return OTHER;
            String x = code.trim().toLowerCase();
            switch (x) {
                case "pur":      return PURCHASE;
                case "wthdr":    return WITHDRAWAL;
                case "dep":      return DEPOSIT;
                case "pmnt":     return PAYMENT;
                case "sch t":    return DEBIT_ORDER;
                case "transf.":  return TRANSFER;
                default:         return OTHER;
            }
        }


        public String toCode() {
            switch (this) {
                case PURCHASE:    return "Pur";
                case WITHDRAWAL:  return "Wthdr";
                case DEPOSIT:     return "Dep";
                case PAYMENT:     return "Pmnt";
                case DEBIT_ORDER: return "Sch t";
                case TRANSFER:    return "Transf.";
                default:          return "Other";
            }
        }

}
