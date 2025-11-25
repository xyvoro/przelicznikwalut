package com.example.przelicznikwalut;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText amountInput;
    private Spinner fromCurrencySpinner;
    private Spinner toCurrencySpinner;
    private Button convertButton;
    private TextView resultText;
    private ImageView fromFlag, toFlag;

    private final String[] currencies = {"PLN", "EUR", "USD", "GBP"};
    private final int[] flagResources = {
            R.drawable.flag_pln,
            R.drawable.flag_eur,
            R.drawable.flag_usd,
            R.drawable.flag_gbp
    };

    private static final double EUR_TO_PLN = 4.30;
    private static final double USD_TO_PLN = 4.00;
    private static final double GBP_TO_PLN = 5.10;
    private static final double PLN_TO_PLN = 1.00;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "CurrencyPrefs";
    private static final String FROM_CURRENCY_KEY = "fromCurrency";
    private static final String TO_CURRENCY_KEY = "toCurrency";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicjalizacja SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Powiązanie widoków
        amountInput = findViewById(R.id.amountInput);
        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner);
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner);
        convertButton = findViewById(R.id.convertButton);
        resultText = findViewById(R.id.resultText);
        fromFlag = findViewById(R.id.fromFlag);
        toFlag = findViewById(R.id.toFlag);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromCurrencySpinner.setAdapter(adapter);
        toCurrencySpinner.setAdapter(adapter);

        // Wczytanie zapisanych pozycji
        int savedFromPosition = sharedPreferences.getInt(FROM_CURRENCY_KEY, 0);
        int savedToPosition = sharedPreferences.getInt(TO_CURRENCY_KEY, 1);
        fromCurrencySpinner.setSelection(savedFromPosition);
        toCurrencySpinner.setSelection(savedToPosition);


        updateFlag(fromFlag, savedFromPosition);
        updateFlag(toFlag, savedToPosition);


        convertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertCurrency();
            }
        });


        fromCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFlag(fromFlag, position);
                convertCurrency();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        toCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFlag(toFlag, position);
                convertCurrency();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        amountInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                convertCurrency();
            }
        });
    }


    private void convertCurrency() {
        String amountStr = amountInput.getText().toString();

        if (amountStr.isEmpty()) {
            resultText.setText("Wprowadź kwotę");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);


            String fromCurrency = fromCurrencySpinner.getSelectedItem().toString();
            String toCurrency = toCurrencySpinner.getSelectedItem().toString();


            double amountInPln = convertToPln(amount, fromCurrency);
            double result = convertFromPln(amountInPln, toCurrency);


            resultText.setText(String.format("%.2f %s = %.2f %s",
                    amount, fromCurrency, result, toCurrency));


            saveSelectedCurrencies();

        } catch (NumberFormatException e) {
            resultText.setText("Nieprawidłowa kwota");
        }
    }


    private double convertToPln(double amount, String fromCurrency) {
        switch (fromCurrency) {
            case "EUR": return amount * EUR_TO_PLN;
            case "USD": return amount * USD_TO_PLN;
            case "GBP": return amount * GBP_TO_PLN;
            case "PLN": return amount * PLN_TO_PLN;
            default: return amount;
        }
    }


    private double convertFromPln(double amountInPln, String toCurrency) {
        switch (toCurrency) {
            case "EUR": return amountInPln / EUR_TO_PLN;
            case "USD": return amountInPln / USD_TO_PLN;
            case "GBP": return amountInPln / GBP_TO_PLN;
            case "PLN": return amountInPln / PLN_TO_PLN;
            default: return amountInPln;
        }
    }


    private void saveSelectedCurrencies() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(FROM_CURRENCY_KEY, fromCurrencySpinner.getSelectedItemPosition());
        editor.putInt(TO_CURRENCY_KEY, toCurrencySpinner.getSelectedItemPosition());
        editor.apply();
    }

   
    private void updateFlag(ImageView flagView, int position) {
        if (position >= 0 && position < flagResources.length) {
            flagView.setImageResource(flagResources[position]);
        }
    }
}