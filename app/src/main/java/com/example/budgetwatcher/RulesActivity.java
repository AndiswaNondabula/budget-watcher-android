package com.example.budgetwatcher;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Arrays;

import Processing.BankParser;
import Processing.Tagger;
import Rules.TagRule;


public class RulesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rules);

        EditText etLooks = findViewById(R.id.etLooksLike);
        Button btnAddLooks = findViewById(R.id.btnAddLooksLike);

        btnAddLooks.setOnClickListener(v -> {

            String k = etLooks.getText().toString().trim();

            if (!k.isEmpty()) {
                BankParser.addLooksLikeKeyword(k);
                toast("Added keyword/regex to looks-like filter.");
                etLooks.setText("");

            }

        });

        EditText etIssuer = findViewById(R.id.etIssuer);
        EditText etRegex = findViewById(R.id.etRegex);
        Button btnAddPattern = findViewById(R.id.btnAddPattern);

        btnAddPattern.setOnClickListener(v -> {
            String iss = etIssuer.getText().toString().trim();
            String rx  = etRegex.getText().toString().trim();

            if (!iss.isEmpty() && !rx.isEmpty()) {
                BankParser.addRule(iss, rx);
                toast("Added pattern rule for " + iss);
                etRegex.setText("");

            } else toast("Issuer and Regex are required.");

        });

        EditText etTagName = findViewById(R.id.etTagName);
        EditText etField   = findViewById(R.id.etField);
        EditText etTRx     = findViewById(R.id.etTagRegex);
        EditText etTags    = findViewById(R.id.etTagsCsv);
        Button btnAddTag   = findViewById(R.id.btnAddTag);

        btnAddTag.setOnClickListener(v -> {

            String name = etTagName.getText().toString().trim();
            String field = etField.getText().toString().trim();
            String rx = etTRx.getText().toString().trim();
            String tagsCsv = etTags.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(field) || TextUtils.isEmpty(rx) || TextUtils.isEmpty(tagsCsv)) {

                toast("Fill all tag rule fields.");
                return;

            }

            TagRule r = new TagRule();
            r.name = name; r.field = field; r.regex = rx;
            r.tags.addAll(Arrays.asList(tagsCsv.split(",")));
            Tagger.addRule(r);
            toast("Added tag rule: " + name);
            etTagName.setText(""); etField.setText(""); etTRx.setText(""); etTags.setText("");

        });

    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }

}