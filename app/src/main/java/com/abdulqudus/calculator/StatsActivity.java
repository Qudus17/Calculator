package com.abdulqudus.calculator;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class StatsActivity extends AppCompatActivity {

    private EditText etInput;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        etInput = findViewById(R.id.et_stats_input);
        tvResult = findViewById(R.id.tv_stats_result);

        findViewById(R.id.btn_mean).setOnClickListener(v -> calculateStats(1));
        findViewById(R.id.btn_median).setOnClickListener(v -> calculateStats(2));
        findViewById(R.id.btn_std_dev).setOnClickListener(v -> calculateStats(3));
        findViewById(R.id.btn_variance).setOnClickListener(v -> calculateStats(4));
        findViewById(R.id.btn_min_max).setOnClickListener(v -> calculateStats(5));
        findViewById(R.id.btn_sum_stats).setOnClickListener(v -> calculateStats(6));
    }

    private void calculateStats(int type) {
        String input = etInput.getText().toString();
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String[] parts = input.split(",");
            List<Double> numbers = new ArrayList<>();
            for (String p : parts) {
                numbers.add(Double.parseDouble(p.trim()));
            }

            if (numbers.isEmpty()) return;

            String result = "";
            switch (type) {
                case 1: // Mean
                    result = "Mean: " + format(getMean(numbers));
                    break;
                case 2: // Median
                    result = "Median: " + format(getMedian(numbers));
                    break;
                case 3: // Std Dev
                    result = "Std Dev: " + format(getStdDev(numbers));
                    break;
                case 4: // Variance
                    result = "Variance: " + format(getVariance(numbers));
                    break;
                case 5: // Min/Max
                    result = "Min: " + format(Collections.min(numbers)) + "\nMax: " + format(Collections.max(numbers));
                    break;
                case 6: // Sum
                    result = "Sum: " + format(getSum(numbers));
                    break;
            }
            tvResult.setText(result);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input format. Use commas.", Toast.LENGTH_SHORT).show();
        }
    }

    private String format(double val) {
        if (val == (long) val) return String.valueOf((long) val);
        return String.format(Locale.US, "%.4f", val);
    }

    private double getSum(List<Double> data) {
        double sum = 0;
        for (double d : data) sum += d;
        return sum;
    }

    private double getMean(List<Double> data) {
        return getSum(data) / data.size();
    }

    private double getMedian(List<Double> data) {
        Collections.sort(data);
        int size = data.size();
        if (size % 2 == 0) {
            return (data.get(size / 2 - 1) + data.get(size / 2)) / 2;
        } else {
            return data.get(size / 2);
        }
    }

    private double getVariance(List<Double> data) {
        double mean = getMean(data);
        double temp = 0;
        for (double d : data) {
            temp += (d - mean) * (d - mean);
        }
        return temp / data.size();
    }

    private double getStdDev(List<Double> data) {
        return Math.sqrt(getVariance(data));
    }
}
