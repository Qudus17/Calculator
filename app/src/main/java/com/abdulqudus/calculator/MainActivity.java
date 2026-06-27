package com.abdulqudus.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;
import net.objecthunter.exp4j.operator.Operator;

public class MainActivity extends AppCompatActivity {

    private TextView display;
    private StringBuilder currentExpression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        display = findViewById(R.id.display);

        setNumericOnClickListeners();
        setOperatorOnClickListeners();
        setScientificOnClickListeners();
        setUtilityOnClickListeners();

        if (findViewById(R.id.btn_matrix) != null) {
            findViewById(R.id.btn_matrix).setOnClickListener(v -> startActivity(new Intent(this, MatrixActivity.class)));
        }
        if (findViewById(R.id.btn_stats) != null) {
            findViewById(R.id.btn_stats).setOnClickListener(v -> startActivity(new Intent(this, StatsActivity.class)));
        }
        if (findViewById(R.id.btn_combinatorics) != null) {
            findViewById(R.id.btn_combinatorics).setOnClickListener(v -> startActivity(new Intent(this, CombinatoricsActivity.class)));
        }
    }

    private void setNumericOnClickListeners() {
        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            if (currentExpression.toString().equals("0")) {
                currentExpression.setLength(0);
            }
            currentExpression.append(b.getText().toString());
            display.setText(currentExpression.toString());
        };

        int[] numericButtons = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_dot
        };

        for (int id : numericButtons) {
            View btn = findViewById(id);
            if (btn != null) btn.setOnClickListener(listener);
        }
    }

    private void setOperatorOnClickListeners() {
        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            String text = b.getText().toString();
            currentExpression.append(text);
            display.setText(currentExpression.toString());
        };

        int[] operatorButtons = {
                R.id.btn_add, R.id.btn_subtract, R.id.btn_multiply, R.id.btn_divide,
                R.id.btn_power, R.id.btn_percent, R.id.btn_open_paren, R.id.btn_close_paren
        };

        for (int id : operatorButtons) {
            View btn = findViewById(id);
            if (btn != null) btn.setOnClickListener(listener);
        }
    }

    private void setScientificOnClickListeners() {
        if (findViewById(R.id.btn_sin) != null) findViewById(R.id.btn_sin).setOnClickListener(v -> appendFunction("sin("));
        if (findViewById(R.id.btn_cos) != null) findViewById(R.id.btn_cos).setOnClickListener(v -> appendFunction("cos("));
        if (findViewById(R.id.btn_tan) != null) findViewById(R.id.btn_tan).setOnClickListener(v -> appendFunction("tan("));
        if (findViewById(R.id.btn_sinh) != null) findViewById(R.id.btn_sinh).setOnClickListener(v -> appendFunction("sinh("));
        if (findViewById(R.id.btn_cosh) != null) findViewById(R.id.btn_cosh).setOnClickListener(v -> appendFunction("cosh("));
        if (findViewById(R.id.btn_tanh) != null) findViewById(R.id.btn_tanh).setOnClickListener(v -> appendFunction("tanh("));
        if (findViewById(R.id.btn_log) != null) findViewById(R.id.btn_log).setOnClickListener(v -> appendFunction("log10("));
        if (findViewById(R.id.btn_ln) != null) findViewById(R.id.btn_ln).setOnClickListener(v -> appendFunction("log("));
        if (findViewById(R.id.btn_sqrt) != null) findViewById(R.id.btn_sqrt).setOnClickListener(v -> appendFunction("sqrt("));
        
        if (findViewById(R.id.btn_pi) != null) findViewById(R.id.btn_pi).setOnClickListener(v -> {
            if (currentExpression.toString().equals("0")) currentExpression.setLength(0);
            currentExpression.append("pi");
            display.setText(currentExpression.toString());
        });

        if (findViewById(R.id.btn_exp) != null) findViewById(R.id.btn_exp).setOnClickListener(v -> {
            if (currentExpression.toString().equals("0")) currentExpression.setLength(0);
            currentExpression.append("e");
            display.setText(currentExpression.toString());
        });

        if (findViewById(R.id.btn_fact) != null) findViewById(R.id.btn_fact).setOnClickListener(v -> {
            currentExpression.append("!");
            display.setText(currentExpression.toString());
        });
    }

    private void setUtilityOnClickListeners() {
        if (findViewById(R.id.btn_clear) != null) findViewById(R.id.btn_clear).setOnClickListener(v -> {
            currentExpression.setLength(0);
            display.setText("0");
        });

        if (findViewById(R.id.btn_delete) != null) findViewById(R.id.btn_delete).setOnClickListener(v -> {
            if (currentExpression.length() > 0) {
                currentExpression.setLength(currentExpression.length() - 1);
                display.setText(currentExpression.length() == 0 ? "0" : currentExpression.toString());
            }
        });

        if (findViewById(R.id.btn_equals) != null) findViewById(R.id.btn_equals).setOnClickListener(v -> evaluateExpression());
    }

    private void appendFunction(String function) {
        if (currentExpression.toString().equals("0")) {
            currentExpression.setLength(0);
        }
        currentExpression.append(function);
        display.setText(currentExpression.toString());
    }

    private void evaluateExpression() {
        String expressionStr = currentExpression.toString();
        if (expressionStr.isEmpty()) return;

        try {
            // Basic validation for closing parentheses if user forgot
            int openBrackets = 0;
            for (char c : expressionStr.toCharArray()) {
                if (c == '(') openBrackets++;
                else if (c == ')') openBrackets--;
            }
            while (openBrackets > 0) {
                expressionStr += ")";
                openBrackets--;
            }

            // Custom Operators and Functions
            Operator factorial = new Operator("!", 1, true, Operator.PRECEDENCE_POWER + 1) {
                @Override
                public double apply(double... args) {
                    int arg = (int) args[0];
                    if ((double) arg != args[0]) throw new IllegalArgumentException("Operand for factorial must be an integer.");
                    if (arg < 0) throw new IllegalArgumentException("Operand for factorial must be non-negative.");
                    double result = 1;
                    for (int i = 1; i <= arg; i++) {
                        result *= i;
                    }
                    return result;
                }
            };

            Function nCr = new Function("nCr", 2) {
                @Override
                public double apply(double... args) {
                    int n = (int) args[0];
                    int r = (int) args[1];
                    return combinations(n, r);
                }
            };

            Function nPr = new Function("nPr", 2) {
                @Override
                public double apply(double... args) {
                    int n = (int) args[0];
                    int r = (int) args[1];
                    return permutations(n, r);
                }
            };

            Expression e = new ExpressionBuilder(expressionStr)
                    .operator(factorial)
                    .functions(nCr, nPr)
                    .build();
            
            double result = e.evaluate();
            
            String resultStr;
            if (result == (long) result) {
                resultStr = String.valueOf((long) result);
            } else {
                resultStr = String.valueOf(result);
            }
            
            display.setText(resultStr);
            currentExpression.setLength(0);
            currentExpression.append(resultStr);
        } catch (Exception ex) {
            Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private double combinations(int n, int r) {
        if (r < 0 || r > n) return 0;
        if (r == 0 || r == n) return 1;
        if (r > n / 2) r = n - r;
        double res = 1;
        for (int i = 1; i <= r; i++) {
            res = res * (n - i + 1) / i;
        }
        return res;
    }

    private double permutations(int n, int r) {
        if (r < 0 || r > n) return 0;
        double res = 1;
        for (int i = 0; i < r; i++) {
            res *= (n - i);
        }
        return res;
    }
}
