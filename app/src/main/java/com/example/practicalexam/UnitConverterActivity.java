package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class UnitConverterActivity extends AppCompatActivity {

    private static final String TAG = "UnitConverterActivity"; // Log tag for debugging
    private EditText inputValue; // Input field for the value to convert
    private Spinner conversionTypeSpinner; // Spinner for selecting conversion category (Temperature, Length, Weight)
    private Spinner fromUnitSpinner; // Spinner for selecting the source unit
    private Spinner toUnitSpinner; // Spinner for selecting the target unit
    private Button convertButton; // Button to trigger conversion
    private TextView resultText; // TextView to display the conversion result

    // Inflate a menu for navigation
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    // Handle menu item selections
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Intent intent;
        switch (item.getItemId()) {
            case R.id.basicCalMenu:
                return true; // Already in CalculatorActivity
            case R.id.baseNumberMenu:
                intent = new Intent(this, BaseCalculatorActivity.class);
                startActivity(intent);
                return true;
            case R.id.converterMenu:
                intent = new Intent(this, UnitConverterActivity.class);
                startActivity(intent);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            // Set the layout for the activity
            setContentView(R.layout.activity_converter);
            Log.d(TAG, "Layout loaded successfully");
        } catch (Exception e) {
            // Handle layout loading errors and exit the activity
            Toast.makeText(this, "Failed to load layout: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize UI elements with null checks for safety
        inputValue = findViewById(R.id.inputValue);
        if (inputValue == null) Log.e(TAG, "inputValue not found");
        conversionTypeSpinner = findViewById(R.id.conversionTypeSpinner);
        if (conversionTypeSpinner == null) Log.e(TAG, "conversionTypeSpinner not found");
        fromUnitSpinner = findViewById(R.id.fromUnitSpinner);
        if (fromUnitSpinner == null) Log.e(TAG, "fromUnitSpinner not found");
        toUnitSpinner = findViewById(R.id.toUnitSpinner);
        if (toUnitSpinner == null) Log.e(TAG, "toUnitSpinner not found");
        convertButton = findViewById(R.id.convertButton);
        if (convertButton == null) Log.e(TAG, "convertButton not found");
        resultText = findViewById(R.id.resultText);
        if (resultText == null) Log.e(TAG, "resultText not found");

        // Set up Conversion Type Spinner with exactly three categories
        ArrayList<String> conversionTypes = new ArrayList<>();
        conversionTypes.add("Temperature"); // Temperature conversions (Celsius, Fahrenheit, Kelvin)
        conversionTypes.add("Length"); // Length conversions (Meters, Feet, Inches)
        conversionTypes.add("Weight"); // Weight conversions (Kilograms, Pounds, Ounces)
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, conversionTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        conversionTypeSpinner.setAdapter(typeAdapter);

        // Update unit spinners when a conversion type is selected
        conversionTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(); // Populate from/to unit spinners based on selected category
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No action needed if nothing is selected
            }
        });

        // Initial setup of unit spinners based on default conversion type
        updateUnitSpinners();

        // Convert button listener to perform the conversion
        convertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertValue(); // Trigger conversion logic
            }
        });
    }

    // Updates the from and to unit spinners based on the selected conversion type
    private void updateUnitSpinners() {
        String conversionType = conversionTypeSpinner.getSelectedItem().toString();
        ArrayList<String> units = new ArrayList<>();
        // Populate unit list based on conversion type
        switch (conversionType) {
            case "Temperature":
                units.add("Celsius");
                units.add("Fahrenheit");
                units.add("Kelvin");
                break;
            case "Length":
                units.add("Meters");
                units.add("Feet");
                units.add("Inches");
                break;
            case "Weight":
                units.add("Kilograms");
                units.add("Pounds");
                units.add("Ounces");
                break;
        }

        // Set the unit list to both from and to spinners to allow reverse conversions
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fromUnitSpinner.setAdapter(unitAdapter);
        toUnitSpinner.setAdapter(unitAdapter);
    }

    // Performs the conversion based on user input and selections
    private void convertValue() {
        String inputStr = inputValue.getText().toString().trim();
        // Check for empty input
        if (inputStr.isEmpty()) {
            Toast.makeText(this, "Please enter a value", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Parse input as a BigDecimal for precise arithmetic
            BigDecimal value = new BigDecimal(inputStr);
            String fromUnit = fromUnitSpinner.getSelectedItem().toString();
            String toUnit = toUnitSpinner.getSelectedItem().toString();
            String conversionType = conversionTypeSpinner.getSelectedItem().toString();
            // Perform the conversion
            BigDecimal result = convert(value, fromUnit, toUnit, conversionType);
            // Display result rounded to 2 decimal places with the target unit
            resultText.setText("Result: " + result.setScale(2, RoundingMode.HALF_UP).toString() + " " + toUnit);
        } catch (NumberFormatException e) {
            // Handle invalid numeric input
            Toast.makeText(this, "Invalid input: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException e) {
            // Handle unsupported conversion units
            Toast.makeText(this, "Conversion not supported: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Converts the value based on the conversion type and units
    private BigDecimal convert(BigDecimal value, String fromUnit, String toUnit, String conversionType) {
        // Return unchanged value if units are the same
        if (fromUnit.equals(toUnit)) return value;

        // Delegate to specific conversion method based on type
        switch (conversionType) {
            case "Temperature":
                return convertTemperature(value, fromUnit, toUnit);
            case "Length":
                return convertLength(value, fromUnit, toUnit);
            case "Weight":
                return convertWeight(value, fromUnit, toUnit);
            default:
                throw new IllegalArgumentException("Unknown conversion type");
        }
    }

    // Converts temperature between Celsius, Fahrenheit, and Kelvin
    private BigDecimal convertTemperature(BigDecimal value, String fromUnit, String toUnit) {
        BigDecimal celsius;
        // Convert input to Celsius as an intermediate step
        if ("Celsius".equals(fromUnit)) {
            celsius = value;
        } else if ("Fahrenheit".equals(fromUnit)) {
            // °C = (°F - 32) * 5/9
            celsius = value.subtract(new BigDecimal("32")).multiply(new BigDecimal("5")).divide(new BigDecimal("9"), 10, RoundingMode.HALF_UP);
        } else if ("Kelvin".equals(fromUnit)) {
            // °C = K - 273.15
            celsius = value.subtract(new BigDecimal("273.15"));
        } else {
            throw new IllegalArgumentException("Unknown from unit: " + fromUnit);
        }

        // Convert from Celsius to target unit
        if ("Celsius".equals(toUnit)) {
            return celsius;
        } else if ("Fahrenheit".equals(toUnit)) {
            // °F = (°C * 9/5) + 32
            return celsius.multiply(new BigDecimal("9")).divide(new BigDecimal("5"), 10, RoundingMode.HALF_UP).add(new BigDecimal("32"));
        } else if ("Kelvin".equals(toUnit)) {
            // K = °C + 273.15
            return celsius.add(new BigDecimal("273.15"));
        } else {
            throw new IllegalArgumentException("Unknown to unit: " + toUnit);
        }
    }

    // Converts length between Meters, Feet, and Inches
    private BigDecimal convertLength(BigDecimal value, String fromUnit, String toUnit) {
        BigDecimal meters;
        // Convert input to Meters as an intermediate step
        if ("Meters".equals(fromUnit)) {
            meters = value;
        } else if ("Feet".equals(fromUnit)) {
            // m = ft * 0.3048
            meters = value.multiply(new BigDecimal("0.3048"));
        } else if ("Inches".equals(fromUnit)) {
            // m = in * 0.0254
            meters = value.multiply(new BigDecimal("0.0254"));
        } else {
            throw new IllegalArgumentException("Unknown from unit: " + fromUnit);
        }

        // Convert from Meters to target unit
        if ("Meters".equals(toUnit)) {
            return meters;
        } else if ("Feet".equals(toUnit)) {
            // ft = m / 0.3048
            return meters.divide(new BigDecimal("0.3048"), 10, RoundingMode.HALF_UP);
        } else if ("Inches".equals(toUnit)) {
            // in = m / 0.0254
            return meters.divide(new BigDecimal("0.0254"), 10, RoundingMode.HALF_UP);
        } else {
            throw new IllegalArgumentException("Unknown to unit: " + toUnit);
        }
    }

    // Converts weight between Kilograms, Pounds, and Ounces
    private BigDecimal convertWeight(BigDecimal value, String fromUnit, String toUnit) {
        BigDecimal kilograms;
        // Convert input to Kilograms as an intermediate step
        if ("Kilograms".equals(fromUnit)) {
            kilograms = value;
        } else if ("Pounds".equals(fromUnit)) {
            // kg = lb * 0.45359237
            kilograms = value.multiply(new BigDecimal("0.45359237"));
        } else if ("Ounces".equals(fromUnit)) {
            // kg = oz * 0.0283495
            kilograms = value.multiply(new BigDecimal("0.0283495"));
        } else {
            throw new IllegalArgumentException("Unknown from unit: " + fromUnit);
        }

        // Convert from Kilograms to target unit
        if ("Kilograms".equals(toUnit)) {
            return kilograms;
        } else if ("Pounds".equals(toUnit)) {
            // lb = kg / 0.45359237
            return kilograms.divide(new BigDecimal("0.45359237"), 10, RoundingMode.HALF_UP);
        } else if ("Ounces".equals(toUnit)) {
            // oz = kg / 0.0283495
            return kilograms.divide(new BigDecimal("0.0283495"), 10, RoundingMode.HALF_UP);
        } else {
            throw new IllegalArgumentException("Unknown to unit: " + toUnit);
        }
    }
}