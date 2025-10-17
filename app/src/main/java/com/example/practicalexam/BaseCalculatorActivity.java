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
import java.math.BigInteger;

public class BaseCalculatorActivity extends AppCompatActivity {

    private static final String TAG = "BaseCalculatorActivity"; // Log tag for debugging
    private EditText inputNumber; // Input field for the number to convert
    private Spinner baseSpinner; // Spinner for selecting the input base
    private Button convertButton, clearButton, backspaceButton; // Action buttons
    private Button[] numberButtons; // Array of number pad buttons (0-9, A-F, .)
    private TextView decimalResult, binaryResult, octalResult, hexResult; // Result displays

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
            setContentView(R.layout.activity_base_calculator);
            Log.d(TAG, "Layout loaded successfully");
        } catch (Exception e) {
            // Handle layout loading errors
            Toast.makeText(this, "Failed to load layout: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize UI elements with null checks for safety
        inputNumber = findViewById(R.id.inputNumber1);
        if (inputNumber == null) Log.e(TAG, "inputNumber not found");
        baseSpinner = findViewById(R.id.baseSpinner1);
        if (baseSpinner == null) Log.e(TAG, "baseSpinner not found");
        convertButton = findViewById(R.id.convertButton);
        if (convertButton == null) Log.e(TAG, "convertButton not found");
        clearButton = findViewById(R.id.buttonC);
        if (clearButton == null) Log.e(TAG, "clearButton not found");
        backspaceButton = findViewById(R.id.buttonBackspace);
        if (backspaceButton == null) Log.e(TAG, "backspaceButton not found");
        decimalResult = findViewById(R.id.decimalResult);
        if (decimalResult == null) Log.e(TAG, "decimalResult not found");
        binaryResult = findViewById(R.id.binaryResult);
        if (binaryResult == null) Log.e(TAG, "binaryResult not found");
        octalResult = findViewById(R.id.octalResult);
        if (octalResult == null) Log.e(TAG, "octalResult not found");
        hexResult = findViewById(R.id.hexResult);
        if (hexResult == null) Log.e(TAG, "hexResult not found");

        // Initialize number buttons array (0-9, A-F, ., excluding C as it's the clear button)
        numberButtons = new Button[]{
                findViewById(R.id.button0), findViewById(R.id.button1), findViewById(R.id.button2),
                findViewById(R.id.button3), findViewById(R.id.button4), findViewById(R.id.button5),
                findViewById(R.id.button6), findViewById(R.id.button7), findViewById(R.id.button8),
                findViewById(R.id.button9), findViewById(R.id.buttonA), findViewById(R.id.buttonB),
                findViewById(R.id.buttonC), findViewById(R.id.buttonD), findViewById(R.id.buttonE),
                findViewById(R.id.buttonF), findViewById(R.id.buttonDot)
        };

        // Set up Spinner with base options
        String[] bases = {"Decimal", "Binary", "Octal", "Hexadecimal"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bases);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        baseSpinner.setAdapter(adapter);

        // Update button states based on the initial base selection
        updateButtonStates(baseSpinner.getSelectedItem().toString());

        // Spinner listener to update button states and clear results when base changes
        baseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateButtonStates(parent.getSelectedItem().toString());
                clearResults(); // Clear results to avoid displaying stale data
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No action needed if nothing is selected
            }
        });

        // Set listeners for number buttons (0-9, A-F, .)
        for (Button button : numberButtons) {
            if (button != null && button.getId() != R.id.buttonC) { // Exclude clear button
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Append button text to input, replacing initial "0" if necessary
                        String currentText = inputNumber.getText().toString();
                        String buttonText = ((Button) v).getText().toString();
                        if (currentText.equals("0")) {
                            inputNumber.setText(buttonText.equals(".") ? "0." : buttonText);
                        } else {
                            inputNumber.setText(currentText + buttonText);
                        }
                    }
                });
            }
        }

        // Convert button listener to parse input and display conversions
        convertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input = inputNumber.getText().toString().trim();
                String base = baseSpinner.getSelectedItem().toString();

                // Validate input
                if (input.isEmpty()) {
                    Toast.makeText(BaseCalculatorActivity.this, "Number required", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    // Parse the input number in the selected base
                    BigInteger result = parseNumber(input, base);
                    // Display the number in all bases
                    displayResults(result);
                } catch (IllegalArgumentException e) {
                    Toast.makeText(BaseCalculatorActivity.this, "Invalid input: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Clear button (C) listener to reset input and results
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                inputNumber.setText("");
                clearResults();
            }
        });

        // Backspace button listener to remove the last character
        backspaceButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String currentText = inputNumber.getText().toString();
                if (!currentText.isEmpty()) {
                    inputNumber.setText(currentText.substring(0, currentText.length() - 1));
                }
                clearResults(); // Clear results to avoid stale data
            }
        });
    }

    // Updates the enabled state of number pad buttons based on the selected base
    private void updateButtonStates(String base) {
        // Define which buttons are enabled for each base
        boolean[] enabledStates;
        switch (base) {
            case "Binary":
                // Only 0 and 1 are valid
                enabledStates = new boolean[]{true, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false};
                break;
            case "Octal":
                // 0-7 are valid
                enabledStates = new boolean[]{true, true, true, true, true, true, true, true, true, false, false, false, false, false, false, false, false};
                break;
            case "Decimal":
                // 0-9 and decimal point are valid
                enabledStates = new boolean[]{true, true, true, true, true, true, true, true, true, true, false, false, false, false, false, false, true};
                break;
            case "Hexadecimal":
                // 0-9, A-F, and decimal point are valid
                enabledStates = new boolean[]{true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true};
                break;
            default:
                // Default to all enabled (fallback)
                enabledStates = new boolean[]{true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true};
        }

        // Apply enabled states to buttons
        for (int i = 0; i < numberButtons.length; i++) {
            if (numberButtons[i] != null) {
                numberButtons[i].setEnabled(enabledStates[i]);
            }
        }
    }

    // Clears all result TextViews to their default state
    private void clearResults() {
        decimalResult.setText("Decimal: ");
        binaryResult.setText("Binary: ");
        octalResult.setText("Octal: ");
        hexResult.setText("Hex: ");
    }

    // Parses the input string based on the selected base, handling negative numbers
    private BigInteger parseNumber(String input, String base) throws NumberFormatException {
        input = input.trim().toUpperCase();
        if (input.isEmpty()) throw new NumberFormatException("Empty input");

        switch (base) {
            case "Decimal":
                // Validate decimal input (digits, optional minus, optional decimal point)
                if (!input.matches("-?\\d+\\.?\\d*")) throw new NumberFormatException("Invalid Decimal: Use digits (0-9) and optional decimal point");
                try {
                    // Convert to BigInteger, truncating decimal part
                    BigDecimal decimal = new BigDecimal(input);
                    return decimal.toBigInteger();
                } catch (NumberFormatException e) {
                    throw new NumberFormatException("Invalid Decimal input");
                }
            case "Binary":
                // Validate binary input (0-1, optional minus)
                if (!input.matches("-?[01]+")) throw new NumberFormatException("Invalid Binary: Use 0-1");
                return new BigInteger(input.replace("-", ""), 2).multiply(input.startsWith("-") ? BigInteger.valueOf(-1) : BigInteger.ONE);
            case "Octal":
                // Validate octal input (0-7, optional minus)
                if (!input.matches("-?[0-7]+")) throw new NumberFormatException("Invalid Octal: Use 0-7");
                return new BigInteger(input.replace("-", ""), 8).multiply(input.startsWith("-") ? BigInteger.valueOf(-1) : BigInteger.ONE);
            case "Hexadecimal":
                // Validate hexadecimal input (0-9, A-F, optional minus)
                if (!input.matches("-?[0-9A-F]+")) throw new NumberFormatException("Invalid Hex: Use 0-9, A-F");
                return new BigInteger(input.replace("-", ""), 16).multiply(input.startsWith("-") ? BigInteger.valueOf(-1) : BigInteger.ONE);
            default:
                throw new NumberFormatException("Unknown base");
        }
    }

    // Displays the converted number in all bases
    private void displayResults(BigInteger result) {
        decimalResult.setText("Decimal: " + result.toString());
        binaryResult.setText("Binary: " + result.toString(2));
        octalResult.setText("Octal: " + result.toString(8));
        hexResult.setText("Hex: " + result.toString(16).toUpperCase());
    }
}