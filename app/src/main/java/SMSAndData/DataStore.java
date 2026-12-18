package SMSAndData;


import java.util.ArrayList;
import java.util.List;

import Model.Transaction;

public class DataStore {
    private static final DataStore INSTANCE = new DataStore();

    public static DataStore get() {
        return INSTANCE;
    }

    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Transaction> lastFiltered = new ArrayList<>();

    public List<Transaction> transactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> list) {
        transactions.clear();
        if (list != null) transactions.addAll(list);
    }

    public List<Transaction> lastFiltered() {
        return lastFiltered;
    }

    public void setLastFiltered(List<Transaction> list) {
        lastFiltered.clear();
        if (list != null) lastFiltered.addAll(list);
    }


}