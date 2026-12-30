package com.nguyendinhhuy.talent_k24411T;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.nguyendinhhuy.talent_k24411T.domain.SimpleMathCalculator;

public class SimpleMathActivity extends AppCompatActivity {

    private EditText edtA;
    private EditText edtB;
    private TextView txtResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
        setContentView(R.layout.activity_simple_math);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left + dp(20), systemBars.top + dp(20), systemBars.right + dp(20), systemBars.bottom + dp(20));
            return insets;
        });

        edtA = findViewById(R.id.editTextNumber);
        edtB = findViewById(R.id.editTextNumber2);
        txtResult = findViewById(R.id.txtSimpleMathResult);

        findViewById(R.id.btnBackSimpleMath).setOnClickListener(v -> finish());
        findViewById(R.id.button11).setOnClickListener(v -> evaluate(SimpleMathCalculator.Operation.ADD));
        findViewById(R.id.button12).setOnClickListener(v -> evaluate(SimpleMathCalculator.Operation.SUBTRACT));
        findViewById(R.id.button13).setOnClickListener(v -> evaluate(SimpleMathCalculator.Operation.MULTIPLY));
        findViewById(R.id.button14).setOnClickListener(v -> evaluate(SimpleMathCalculator.Operation.DIVIDE));
    }

    private void evaluate(SimpleMathCalculator.Operation operation) {
        String strA = edtA.getText().toString().trim();
        String strB = edtB.getText().toString().trim();
        if (strA.isEmpty() || strB.isEmpty()) {
            Toast.makeText(this, R.string.simple_math_error_input, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double a = Double.parseDouble(strA);
            double b = Double.parseDouble(strB);
            SimpleMathCalculator.MathResult result = SimpleMathCalculator.compute(a, b, operation);
            if (!result.success) {
                txtResult.setText(R.string.simple_math_error_div_zero);
            } else {
                txtResult.setText(result.formatted);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.simple_math_error_input, Toast.LENGTH_SHORT).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
