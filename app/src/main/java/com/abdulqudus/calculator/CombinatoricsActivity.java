package com.abdulqudus.calculator;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class CombinatoricsActivity extends AppCompatActivity {

    private EditText etN, etR;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_combinatorics);

        etN = findViewById(R.id.et_n);
        etR = findViewById(R.id.et_r);
        tvResult = findViewById(R.id.tv_comb_result);

        findViewById(R.id.btn_calc_nCr).setOnClickListener(v -> calculate(true));
        findViewById(R.id.btn_calc_nPr).setOnClickListener(v -> calculate(false));
    }

    private void calculate(boolean isCombination) {
        String nStr = etN.getText().toString();
        String rStr = etR.getText().toString();

        if (nStr.isEmpty() || rStr.isEmpty()) {
            Toast.makeText(this, "Please enter both n and r", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int n = Integer.parseInt(nStr);
            int r = Integer.parseInt(rStr);

            if (n < 0 || r < 0) {
                Toast.makeText(this, "n and r must be non-negative", Toast.LENGTH_SHORT).show();
                return;
            }
            if (r > n) {
                Toast.makeText(this, "r cannot be greater than n", Toast.LENGTH_SHORT).show();
                return;
            }

            double result = isCombination ? combinations(n, r) : permutations(n, r);
            String type = isCombination ? "nCr" : "nPr";
            tvResult.setText(String.format(Locale.US, "Result (%s): %s", type, format(result)));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private String format(double val) {
        if (val == (long) val) return String.valueOf((long) val);
        return String.format(Locale.US, "%.4f", val);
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
