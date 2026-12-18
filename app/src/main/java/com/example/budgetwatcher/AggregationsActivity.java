package com.example.budgetwatcher;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import Model.AggregationItem;
import Model.Transaction;
import Processing.Aggregator;
import SMSAndData.DataStore;


public class AggregationsActivity extends AppCompatActivity {



    private final List<AggregationItem> items = new ArrayList<>();
    private AggregationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_aggregations);
        EditText etFrom = findViewById(R.id.etFrom);
        EditText etTo   = findViewById(R.id.etTo);
        EditText etTag  = findViewById(R.id.etTag);
        Button btnRun   = findViewById(R.id.btnRun);
        RecyclerView rv = findViewById(R.id.rvAgg);

        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AggregationAdapter(items, pos -> {

            String key = items.get(pos).key;
            List<String> mustTags = etTag.getText().toString().trim().isEmpty() ? Collections.singletonList(key) : List.of(etTag.getText().toString().trim(), key);

            List<Transaction> filtered = Aggregator.filterFor(etFrom.getText().toString().trim(), etTo.getText().toString().trim(), mustTags, DataStore.get().transactions());
            DataStore.get().setLastFiltered(filtered);
            startActivity(new Intent(AggregationsActivity.this, TransactionsActivity.class));

        });

        rv.setAdapter(adapter);

        btnRun.setOnClickListener(v -> {
            String from = etFrom.getText().toString().trim();
            String to   = etTo.getText().toString().trim();
            List<String> mustTags = new ArrayList<>();
            String one = etTag.getText().toString().trim();

            if (!one.isEmpty()) mustTags.add(one);

            items.clear();
            items.addAll(Aggregator.byTag(DataStore.get().transactions(), from, to, mustTags));
            adapter.notifyDataSetChanged();

        });

    }

}