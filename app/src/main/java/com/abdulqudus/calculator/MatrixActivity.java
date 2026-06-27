package com.abdulqudus.calculator;

import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MatrixActivity extends AppCompatActivity {

    private GridLayout gridMatrixA, gridMatrixB;
    private Spinner spinnerSize;
    private TextView tvResult;
    private int currentSize = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matrix);

        gridMatrixA = findViewById(R.id.grid_matrix_a);
        gridMatrixB = findViewById(R.id.grid_matrix_b);
        spinnerSize = findViewById(R.id.spinner_size);
        tvResult = findViewById(R.id.tv_matrix_result);

        spinnerSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSize = position + 2;
                setupGrids();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.btn_add_matrix).setOnClickListener(v -> calculateMatrix(1));
        findViewById(R.id.btn_sub_matrix).setOnClickListener(v -> calculateMatrix(5));
        findViewById(R.id.btn_mult_matrix).setOnClickListener(v -> calculateMatrix(2));
        findViewById(R.id.btn_det_matrix).setOnClickListener(v -> calculateMatrix(3));
        findViewById(R.id.btn_inv_matrix).setOnClickListener(v -> calculateMatrix(4));
        findViewById(R.id.btn_transpose_matrix).setOnClickListener(v -> calculateMatrix(6));

        setupGrids();
    }

    private void setupGrids() {
        gridMatrixA.removeAllViews();
        gridMatrixB.removeAllViews();
        gridMatrixA.setColumnCount(currentSize);
        gridMatrixB.setColumnCount(currentSize);

        for (int i = 0; i < currentSize * currentSize; i++) {
            gridMatrixA.addView(createMatrixEditText());
            gridMatrixB.addView(createMatrixEditText());
        }
    }

    private EditText createMatrixEditText() {
        EditText editText = new EditText(this);
        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        editText.setGravity(Gravity.CENTER);
        editText.setWidth(150);
        editText.setHint("0");
        return editText;
    }

    private double[][] getMatrix(GridLayout grid) {
        double[][] matrix = new double[currentSize][currentSize];
        for (int i = 0; i < grid.getChildCount(); i++) {
            EditText et = (EditText) grid.getChildAt(i);
            String val = et.getText().toString();
            matrix[i / currentSize][i % currentSize] = val.isEmpty() ? 0 : Double.parseDouble(val);
        }
        return matrix;
    }

    private void calculateMatrix(int type) {
        try {
            double[][] a = getMatrix(gridMatrixA);
            String resultText = "";

            if (type == 1) { // Add
                double[][] b = getMatrix(gridMatrixB);
                double[][] res = new double[currentSize][currentSize];
                for (int i = 0; i < currentSize; i++)
                    for (int j = 0; j < currentSize; j++)
                        res[i][j] = a[i][j] + b[i][j];
                resultText = matrixToString(res);
            } else if (type == 5) { // Subtract
                double[][] b = getMatrix(gridMatrixB);
                double[][] res = new double[currentSize][currentSize];
                for (int i = 0; i < currentSize; i++)
                    for (int j = 0; j < currentSize; j++)
                        res[i][j] = a[i][j] - b[i][j];
                resultText = matrixToString(res);
            } else if (type == 2) { // Multiply
                double[][] b = getMatrix(gridMatrixB);
                double[][] res = new double[currentSize][currentSize];
                for (int i = 0; i < currentSize; i++)
                    for (int j = 0; j < currentSize; j++)
                        for (int k = 0; k < currentSize; k++)
                            res[i][j] += a[i][k] * b[k][j];
                resultText = matrixToString(res);
            } else if (type == 3) { // Determinant
                resultText = "Determinant: " + String.format(Locale.US, "%.2f", determinant(a, currentSize));
            } else if (type == 4) { // Inverse
                double det = determinant(a, currentSize);
                if (Math.abs(det) < 1e-9) {
                    resultText = "Matrix is singular (no inverse)";
                } else {
                    resultText = matrixToString(inverse(a, currentSize));
                }
            } else if (type == 6) { // Transpose
                resultText = matrixToString(transpose(a, currentSize));
            }

            tvResult.setText("Result:\n" + resultText);
        } catch (Exception e) {
            Toast.makeText(this, "Check inputs", Toast.LENGTH_SHORT).show();
        }
    }

    private String matrixToString(double[][] m) {
        StringBuilder sb = new StringBuilder();
        for (double[] row : m) {
            for (double val : row) {
                sb.append(String.format(Locale.US, "%8.2f ", val));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private double determinant(double[][] m, int n) {
        if (n == 1) return m[0][0];
        if (n == 2) return m[0][0] * m[1][1] - m[0][1] * m[1][0];
        double res = 0;
        for (int j = 0; j < n; j++) {
            res += Math.pow(-1, j) * m[0][j] * determinant(getSubmatrix(m, 0, j, n), n - 1);
        }
        return res;
    }

    private double[][] getSubmatrix(double[][] m, int row, int col, int n) {
        double[][] res = new double[n - 1][n - 1];
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == row) continue;
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == col) continue;
                res[r][c++] = m[i][j];
            }
            r++;
        }
        return res;
    }

    private double[][] inverse(double[][] m, int n) {
        double det = determinant(m, n);
        double[][] adj = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[j][i] = Math.pow(-1, i + j) * determinant(getSubmatrix(m, i, j, n), n - 1);
            }
        }
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                adj[i][j] /= det;
        return adj;
    }

    private double[][] transpose(double[][] m, int n) {
        double[][] res = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                res[j][i] = m[i][j];
            }
        }
        return res;
    }
}
