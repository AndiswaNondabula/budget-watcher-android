package com.example.budgetwatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import Model.Transaction;


public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TxVH> {

    public interface OnItemClick {
        void onClick(int position);
    }

    private final List<Transaction> data;
    private final OnItemClick onItemClick;



    public TransactionAdapter(@NonNull List<Transaction> data, OnItemClick onItemClick) {
        this.data = data;
        this.onItemClick = onItemClick;

    }



    @NonNull
    @Override
    public TxVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TxVH(v);

    }



    @Override
    public void onBindViewHolder(@NonNull TxVH h, int position) {

        Transaction t = data.get(position);
        String issuer = nz(t.getIssuer());
        String acc    = nz(t.getAccountLabel());
        String date   = nz(t.getDate());
        String desc   = nz(t.getDescription());
        String code   = (t.getType() == null ? "Other" : t.getType().toCode());
        String amt    = t.formatMoney(t.getAmount());

        if (!issuer.isEmpty() && !acc.isEmpty()) {
            h.tvIssuerAndAccount.setText(issuer + ": " + acc);
        }

        else if (!issuer.isEmpty()) {
            h.tvIssuerAndAccount.setText(issuer);
        }

        else {
            h.tvIssuerAndAccount.setText(acc);
        }


        StringBuilder top = new StringBuilder();
        top.append(code);
        if (!date.isEmpty()) top.append(" • ").append(date);
        top.append(" • ").append(amt);
        h.tvTopLine.setText(top.toString());

        h.tvDescription.setText(desc);

        h.itemView.setOnClickListener(v -> {

            if (onItemClick != null) onItemClick.onClick(position);

        });

    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class TxVH extends RecyclerView.ViewHolder {

        final TextView tvIssuerAndAccount;
        final TextView tvTopLine;
        final TextView tvDescription;

        TxVH(@NonNull View itemView) {

            super(itemView);
            tvIssuerAndAccount = itemView.findViewById(R.id.tvIssuerAndAccount);
            tvTopLine          = itemView.findViewById(R.id.tvTopLine);
            tvDescription      = itemView.findViewById(R.id.tvDescription);

        }

    }

    private static String nz(String s) { return s == null ? "" : s; }

}