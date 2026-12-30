package com.nguyendinhhuy.talent_k24411T;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainFunctionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
        setContentView(R.layout.activity_main_function);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scrollMenu), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void openCalculatorApp(View view) {
        startActivity(new Intent(this, CalculatorActivity.class));
    }

    public void openAmountTaxApp(View view) {
        startActivity(new Intent(this, AmountTaxActivity.class));
    }

    public void openLoginApp(View view) {
        startActivity(new Intent(this, LoginActivity.class));
    }

    public void openBmiApp(View view) {
        startActivity(new Intent(this, MainActivity.class));
    }

    public void openSimpleMathApp(View view) {
        startActivity(new Intent(this, SimpleMathActivity.class));
    }

    public void openAboutUsApp(View view) {
        startActivity(new Intent(this, AboutUsActivity.class));
    }
}
