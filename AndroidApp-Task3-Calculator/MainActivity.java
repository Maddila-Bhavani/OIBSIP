package com.example.calculatorapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private final StringBuilder expression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);

        int[] tokenButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot, R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv
        };

        for (int id : tokenButtons) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                if ("Error".contentEquals(tvDisplay.getText())) {
                    expression.setLength(0);
                }
                expression.append(btn.getText().toString());
                tvDisplay.setText(expression.toString());
            });
        }

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            expression.setLength(0);
            tvDisplay.setText("0");
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (expression.length() > 0) {
                expression.deleteCharAt(expression.length() - 1);
            }
            tvDisplay.setText(expression.length() == 0 ? "0" : expression.toString());
        });

        findViewById(R.id.btnEq).setOnClickListener(v -> evaluate());
    }

    private void evaluate() {
        String raw = expression.toString().replace('×', '*').replace('÷', '/').replace('−', '-');
        if (raw.isEmpty()) {
            return;
        }

        try {
            int opIndex = -1;
            char op = 0;
            for (int i = 1; i < raw.length(); i++) {
                char c = raw.charAt(i);
                if (c == '+' || c == '-' || c == '*' || c == '/') {
                    opIndex = i;
                    op = c;
                    break;
                }
            }
            if (opIndex == -1 || opIndex == raw.length() - 1) {
                return;
            }

            double a = Double.parseDouble(raw.substring(0, opIndex));
            double b = Double.parseDouble(raw.substring(opIndex + 1));

            if (op == '/' && b == 0.0) {
                expression.setLength(0);
                tvDisplay.setText("Error");
                return;
            }

            double res = op == '+' ? a + b : op == '-' ? a - b : op == '*' ? a * b : a / b;
            String out = (res == (long) res) ? String.valueOf((long) res) : String.valueOf(res);
            expression.setLength(0);
            expression.append(out);
            tvDisplay.setText(out);
        } catch (Exception e) {
            expression.setLength(0);
            tvDisplay.setText("Error");
        }
    }
}
