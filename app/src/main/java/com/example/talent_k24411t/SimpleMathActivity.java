package com.example.talent_k24411t;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.talent_k24411t.utils.MyUtils;

public class SimpleMathActivity extends AppCompatActivity {

    EditText hsa, hsb;
    Button btnAdd, btnSub, btnDiv, btnMulti;
    TextView result;

    View.OnClickListener myClickListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_simple_math);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addView();
        addEvents();
    }

    private void addView() {
        hsa = findViewById(R.id.valueA);
        hsb = findViewById(R.id.valueB);
        btnAdd = findViewById(R.id.btnAdd);
        btnSub = findViewById(R.id.btnSub);
        btnMulti = findViewById(R.id.btnMulti);
        btnDiv = findViewById(R.id.btnDiv);
        result = findViewById(R.id.valueResult);
    }

    private void addEvents() {
        myClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (view.equals(btnAdd)) {
                    processSimpleMath("+");
                } else if (view.equals(btnSub)) {
                    processSimpleMath("-");
                } else if (view.equals(btnMulti)) {
                    processSimpleMath("*");
                } else if (view.equals(btnDiv)) {
                    processSimpleMath("/");
                }
            }
        };

        // cuz myClickListener is sharing events:
        btnAdd.setOnClickListener(myClickListener);
        btnSub.setOnClickListener(myClickListener);
        btnMulti.setOnClickListener(myClickListener);
        btnDiv.setOnClickListener(myClickListener);
    }

    public void processSimpleMath(String op) {
        String strA = hsa.getText().toString().trim();
        String strB = hsb.getText().toString().trim();

        if (strA.isEmpty() || strB.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ A và B", Toast.LENGTH_SHORT).show();
            return;
        }

        double a = Double.parseDouble(strA);
        double b = Double.parseDouble(strB);

        try {
            double kq = MyUtils.doSimpleMath(a, b, op);
            if (kq == (long) kq) {
                result.setText((long) kq + ""); // concat numeric to string
            } else {
                result.setText(kq + ""); // concat numeric to string
            }
        } catch (ArithmeticException e) {
            result.setText("Không thể chia cho 0");
        }
    }
}
