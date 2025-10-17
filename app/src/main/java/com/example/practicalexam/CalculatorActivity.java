package com.example.midterm_practical;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    EditText numberView;
    TextView expressionView;
    Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9, buttonDot, backButton;
    Button addButton, subtractButton, multiplyButton, divideButton, equalsButton, clearButton, parenthesisButton, exponentButton;
    StringBuilder currentInput = new StringBuilder();
    StringBuilder expression = new StringBuilder();
    boolean isOpenParenthesis = true; // Tracks whether next parenthesis is '(' or ')'

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        try {
            getMenuInflater().inflate(R.menu.menu, menu);
            Log.d(TAG, "Menu inflated successfully");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to load menu: " + e.getMessage());
            Toast.makeText(this, "Failed to load menu", Toast.LENGTH_LONG).show();
            return false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.basic_menu:
                Toast.makeText(this, "Already in Calculator", Toast.LENGTH_SHORT).show();
                return true;
            case R.id.base_menu:
                Toast.makeText(this, "Opening Base Calculator", Toast.LENGTH_SHORT).show();
                Intent baseIntent = new Intent(this, BaseCalculator.class);
                startActivity(baseIntent);
                return true;
            case R.id.unit_menu:
                Toast.makeText(this, "Opening Unit Converter", Toast.LENGTH_SHORT).show();
                Intent unitIntent = new Intent(this, UnitConverter.class);
                startActivity(unitIntent);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "Starting onCreate");
        try {
            setContentView(R.layout.activity_main);
            Log.d(TAG, "Layout set successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to load layout: " + e.getMessage());
            Toast.makeText(this, "Failed to load layout: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        try {
            numberView = findViewById(R.id.displayTextView);
            expressionView = findViewById(R.id.expressionTextView);
            button0 = findViewById(R.id.zeroButton);
            button1 = findViewById(R.id.oneButton);
            button2 = findViewById(R.id.twoButton);
            button3 = findViewById(R.id.threeButton);
            button4 = findViewById(R.id.fourButton);
            button5 = findViewById(R.id.fiveButton);
            button6 = findViewById(R.id.sixButton);
            button7 = findViewById(R.id.sevenButton);
            button8 = findViewById(R.id.eightButton);
            button9 = findViewById(R.id.nineButton);
            buttonDot = findViewById(R.id.decimalButton);
            backButton = findViewById(R.id.backButton);
            addButton = findViewById(R.id.addButton);
            subtractButton = findViewById(R.id.subtractButton);
            multiplyButton = findViewById(R.id.multiplyButton);
            divideButton = findViewById(R.id.divideButton);
            equalsButton = findViewById(R.id.equalsButton);
            clearButton = findViewById(R.id.clearButton);
            parenthesisButton = findViewById(R.id.parenthesisButton);
            exponentButton = findViewById(R.id.exponentButton);
            Log.d(TAG, "UI elements initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize UI elements: " + e.getMessage());
            Toast.makeText(this, "Failed to initialize UI: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        button0.setOnClickListener(v -> appendDigit("0"));
        button1.setOnClickListener(v -> appendDigit("1"));
        button2.setOnClickListener(v -> appendDigit("2"));
        button3.setOnClickListener(v -> appendDigit("3"));
        button4.setOnClickListener(v -> appendDigit("4"));
        button5.setOnClickListener(v -> appendDigit("5"));
        button6.setOnClickListener(v -> appendDigit("6"));
        button7.setOnClickListener(v -> appendDigit("7"));
        button8.setOnClickListener(v -> appendDigit("8"));
        button9.setOnClickListener(v -> appendDigit("9"));

        buttonDot.setOnClickListener(v -> {
            if (currentInput.length() == 0) {
                currentInput.append("0.");
                numberView.setText("0.");
            } else if (!currentInput.toString().contains(".") &&
                    (currentInput.length() == 0 || !isOperator(String.valueOf(currentInput.charAt(currentInput.length() - 1)))) {
                currentInput.append(".");
                numberView.setText(currentInput.toString());
            }
            updateExpression();
            Log.d(TAG, "Decimal button clicked, text: " + numberView.getText());
        });

        parenthesisButton.setOnClickListener(v -> {
            if (isOpenParenthesis) {
                currentInput.append("(");
                parenthesisButton.setText(")");
            } else {
                currentInput.append(")");
                parenthesisButton.setText("(");
            }
            isOpenParenthesis = !isOpenParenthesis;
            numberView.setText(currentInput.toString());
            updateExpression();
            Log.d(TAG, "Parenthesis button clicked, text: " + numberView.getText());
        });

        exponentButton.setOnClickListener(v -> {
            currentInput.append("^");
            numberView.setText(currentInput.toString());
            updateExpression();
            Log.d(TAG, "Exponent button clicked, text: " + numberView.getText());
        });

        backButton.setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                char lastChar = currentInput.charAt(currentInput.length() - 1);
                currentInput.setLength(currentInput.length() - 1);
                numberView.setText(currentInput.length() == 0 ? "0" : currentInput.toString());
                if (lastChar == '(') {
                    isOpenParenthesis = false;
                    parenthesisButton.setText("(");
                } else if (lastChar == ')') {
                    isOpenParenthesis = true;
                    parenthesisButton.setText(")");
                }
            } else if (expression.length() > 0) {
                char lastChar = expression.charAt(expression.length() - 1);
                expression.setLength(expression.length() - 1);
                if (lastChar == '(' || lastChar == ')') {
                    isOpenParenthesis = !isOpenParenthesis;
                    parenthesisButton.setText(isOpenParenthesis ? "(" : ")");
                }
            }
            updateExpression();
            Log.d(TAG, "Back button clicked, text: " + numberView.getText());
        });

        addButton.setOnClickListener(v -> appendOperation('+'));
        subtractButton.setOnClickListener(v -> appendOperation('-'));
        multiplyButton.setOnClickListener(v -> appendOperation('*'));
        divideButton.setOnClickListener(v -> appendOperation('/'));

        equalsButton.setOnClickListener(v -> {
            try {
                // Append currentInput to expression before evaluating
                if (currentInput.length() > 0) {
                    expression.append(currentInput);
                }
                double result = evaluateExpression(expression.toString());
                numberView.setText(String.format("%.2f", result));
                expression.setLength(0);
                currentInput.setLength(0);
                currentInput.append(String.format("%.2f", result));
                expressionView.setText("");
                isOpenParenthesis = true;
                parenthesisButton.setText("(");
                Log.d(TAG, "Equals button clicked, result: " + result);
            } catch (Exception e) {
                Log.e(TAG, "Evaluation error: " + e.getMessage());
                Toast.makeText(MainActivity.this, "Invalid expression", Toast.LENGTH_SHORT).show();
                clearCalculator();
            }
        });

        clearButton.setOnClickListener(v -> {
            clearCalculator();
            Log.d(TAG, "Clear button clicked");
        });
    }

    private void appendDigit(String digit) {
        if (currentInput.toString().equals("0") && !digit.equals(".")) {
            currentInput.setLength(0);
        }
        currentInput.append(digit);
        numberView.setText(currentInput.toString());
        updateExpression();
        Log.d(TAG, "Digit " + digit + " appended, text: " + numberView.getText());
    }

    private void appendOperation(char op) {
        if (currentInput.length() > 0 && !isOperator(String.valueOf(currentInput.charAt(currentInput.length() - 1)))) {
            expression.append(currentInput);
            expression.append(op);
            currentInput.setLength(0);
            numberView.setText("");
            expressionView.setText(expression.toString());
            Log.d(TAG, "Operation " + op + " appended");
        }
    }

    private void updateExpression() {
        expressionView.setText(expression.toString() + currentInput.toString());
    }

    private void clearCalculator() {
        currentInput.setLength(0);
        expression.setLength(0);
        numberView.setText("0");
        expressionView.setText("");
        isOpenParenthesis = true;
        parenthesisButton.setText("(");
    }

    private double evaluateExpression(String expr) {
        List<String> tokens = tokenize(expr);
        List<String> rpn = toRPN(tokens);
        return evaluateRPN(rpn);
    }

    private List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        StringBuilder number = new StringBuilder();
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                number.append(c);
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '(' || c == ')') {
                if (number.length() > 0) {
                    tokens.add(number.toString());
                    number.setLength(0);
                }
                tokens.add(String.valueOf(c));
            } else if (Character.isWhitespace(c)) {
                if (number.length() > 0) {
                    tokens.add(number.toString());
                    number.setLength(0);
                }
            }
        }
        if (number.length() > 0) {
            tokens.add(number.toString());
        }
        return tokens;
    }

    private List<String> toRPN(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();
        for (String token : tokens) {
            if (isNumeric(token)) {
                output.add(token);
            } else if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }
                if (!operators.isEmpty()) {
                    operators.pop(); // Remove '('
                } else {
                    throw new IllegalArgumentException("Mismatched parentheses");
                }
            } else if (isOperator(token)) {
                while (!operators.isEmpty() && !operators.peek().equals("(") &&
                        getPrecedence(operators.peek()) >= getPrecedence(token)) {
                    output.add(operators.pop());
                }
                operators.push(token);
            }
        }
        while (!operators.isEmpty()) {
            String op = operators.pop();
            if (op.equals("(")) {
                throw new IllegalArgumentException("Mismatched parentheses");
            }
            output.add(op);
        }
        return output;
    }

    private double evaluateRPN(List<String> rpn) {
        Stack<Double> stack = new Stack<>();
        for (String token : rpn) {
            if (isNumeric(token)) {
                stack.push(Double.parseDouble(token));
            } else if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Invalid expression");
                }
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+":
                        stack.push(a + b);
                        break;
                    case "-":
                        stack.push(a - b);
                        break;
                    case "*":
                        stack.push(a * b);
                        break;
                    case "/":
                        if (b == 0) {
                            throw new ArithmeticException("Cannot divide by zero");
                        }
                        stack.push(a / b);
                        break;
                    case "^":
                        stack.push(Math.pow(a, b));
                        break;
                }
            }
        }
        if (stack.size() != 1) {
            throw new IllegalArgumentException("Invalid expression");
        }
        return stack.pop();
    }

    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isOperator(String str) {
        return str.equals("+") || str.equals("-") || str.equals("*") || str.equals("/") || str.equals("^");
    }

    private int getPrecedence(String op) {
        switch (op) {
            case "+":
            case "-":
                return 1;
            case "*":
            case "/":
                return 2;
            case "^":
                return 3;
            default:
                return 0;
        }
    }
}