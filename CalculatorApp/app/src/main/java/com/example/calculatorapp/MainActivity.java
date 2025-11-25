package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Declare UI components
    private EditText editTextNumber1, editTextNumber2;
    private Button btnAdd, btnSubtract, btnMultiply, btnDivide, btnClear;
    private TextView textViewResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        initializeViews();

        // Set up button click listeners
        setupButtonListeners();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        editTextNumber1 = findViewById(R.id.editTextNumber1);
        editTextNumber2 = findViewById(R.id.editTextNumber2);
        btnAdd = findViewById(R.id.btnAdd);
        btnSubtract = findViewById(R.id.btnSubtract);
        btnMultiply = findViewById(R.id.btnMultiply);
        btnDivide = findViewById(R.id.btnDivide);
        btnClear = findViewById(R.id.btnClear);
        textViewResult = findViewById(R.id.textViewResult);
    }

    /**
     * Set up click listeners for all buttons
     */
    private void setupButtonListeners() {
        // Add button
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performCalculation("+");
            }
        });

        // Subtract button
        btnSubtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performCalculation("-");
            }
        });

        // Multiply button
        btnMultiply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performCalculation("×");
            }
        });

        // Divide button
        btnDivide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performCalculation("÷");
            }
        });

        // Clear button
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });
    }

    /**
     * Validate and get input numbers
     * @return array of two doubles, or null if validation fails
     */
    private double[] getInputNumbers() {
        String input1 = editTextNumber1.getText().toString().trim();
        String input2 = editTextNumber2.getText().toString().trim();

        // Check if inputs are empty
        if (input1.isEmpty()) {
            editTextNumber1.setError(getString(R.string.error_empty_first));
            editTextNumber1.requestFocus();
            return null;
        }

        if (input2.isEmpty()) {
            editTextNumber2.setError("Please enter second number");
            editTextNumber2.requestFocus();
            return null;
        }

        try {
            double number1 = Double.parseDouble(input1);
            double number2 = Double.parseDouble(input2);
            return new double[]{number1, number2};
        } catch (NumberFormatException e) {
            showToast("Invalid number format");
            return null;
        }
    }

    /**
     * Perform calculation based on operator
     * @param operator the mathematical operator (+, -, ×, ÷)
     */
    private void performCalculation(String operator) {
        double[] numbers = getInputNumbers();

        if (numbers == null) {
            return; // Validation failed
        }

        double number1 = numbers[0];
        double number2 = numbers[1];
        double result = 0;
        boolean validOperation = true;

        // Perform calculation based on operator
        switch (operator) {
            case "+":
                result = number1 + number2;
                break;
            case "-":
                result = number1 - number2;
                break;
            case "×":
                result = number1 * number2;
                break;
            case "÷":
                if (number2 == 0) {
                    showToast(getString(R.string.error_divide_zero));
                    textViewResult.setText("Error");
                    validOperation = false;
                } else {
                    result = number1 / number2;
                }
                break;
            default:
                validOperation = false;
                break;
        }

        // Display result
        if (validOperation) {
            // Format result to remove unnecessary decimals
            if (result == (long) result) {
                textViewResult.setText(String.valueOf((long) result));
            } else {
                textViewResult.setText(String.format("%.2f", result));
            }
        }
    }

    /**
     * Clear all inputs and result
     */
    private void clearAll() {
        editTextNumber1.setText("");
        editTextNumber2.setText("");
        textViewResult.setText("0");
        editTextNumber1.requestFocus();
    }

    /**
     * Show toast message
     * @param message the message to display
     */
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}