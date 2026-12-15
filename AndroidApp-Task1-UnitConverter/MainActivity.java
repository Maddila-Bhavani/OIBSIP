package com.example.unitconverterapp;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spCategory, spFrom, spTo;
    private EditText etValue;
    private Button btnConvert;
    private TextView tvResult;

    private final String[] categories = {"Length", "Weight", "Temperature"};
    private final String[] lengthUnits = {"Meters", "Kilometers", "Centimeters", "Inches"};
    private final String[] weightUnits = {"Kilograms", "Grams", "Pounds"};
    private final String[] tempUnits = {"Celsius", "Fahrenheit", "Kelvin"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spCategory = findViewById(R.id.spCategory);
        spFrom = findViewById(R.id.spFrom);
        spTo = findViewById(R.id.spTo);
        etValue = findViewById(R.id.etValue);
        btnConvert = findViewById(R.id.btnConvert);
        tvResult = findViewById(R.id.tvResult);

        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String[] selected = position == 0 ? lengthUnits : (position == 1 ? weightUnits : tempUnits);
                ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_dropdown_item, selected);
                spFrom.setAdapter(unitAdapter);
                spTo.setAdapter(unitAdapter);
                if (selected.length > 1) {
                    spTo.setSelection(1);
                }
                tvResult.setText("Result: --");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnConvert.setOnClickListener(v -> convertValue());
    }

    private void convertValue() {
        String input = etValue.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        double value;
        try {
            value = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid numeric input", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = spCategory.getSelectedItem().toString();
        String from = spFrom.getSelectedItem().toString();
        String to = spTo.getSelectedItem().toString();
        double output;

        if (category.equals("Length")) {
            double meters = from.equals("Kilometers") ? value * 1000.0
                    : from.equals("Centimeters") ? value / 100.0
                    : from.equals("Inches") ? value * 0.0254 : value;
            output = to.equals("Kilometers") ? meters / 1000.0
                    : to.equals("Centimeters") ? meters * 100.0
                    : to.equals("Inches") ? meters / 0.0254 : meters;
        } else if (category.equals("Weight")) {
            double kg = from.equals("Grams") ? value / 1000.0
                    : from.equals("Pounds") ? value * 0.45359237 : value;
            output = to.equals("Grams") ? kg * 1000.0
                    : to.equals("Pounds") ? kg / 0.45359237 : kg;
        } else {
            double celsius = from.equals("Fahrenheit") ? (value - 32.0) * 5.0 / 9.0
                    : from.equals("Kelvin") ? value - 273.15 : value;
            output = to.equals("Fahrenheit") ? (celsius * 9.0 / 5.0) + 32.0
                    : to.equals("Kelvin") ? celsius + 273.15 : celsius;
        }

        tvResult.setText(String.format(Locale.getDefault(), "%.4f %s", output, to));
    }
}
