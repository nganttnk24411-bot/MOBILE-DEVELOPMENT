package com.example.talent_k24411t;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class SimpleProductActivity extends AppCompatActivity {

    EditText edtProductName;
    Button btnInsertProduct;

    ListView lvProduct;
    ArrayAdapter<String> productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_simple_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
    }

    private void addViews() {
        edtProductName = findViewById(R.id.edtProductName);
        btnInsertProduct = findViewById(R.id.btnInsertProduct);

        lvProduct = findViewById(R.id.lvProduct);
        productAdapter = new ArrayAdapter<>(
                SimpleProductActivity.this,
                android.R.layout.simple_list_item_1
        );

        String[] arrProduct = getResources().getStringArray(R.array.arr_product);
        productAdapter.addAll(arrProduct);
        lvProduct.setAdapter(productAdapter);
    }

    private void addEvents() {
        btnInsertProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String productName = edtProductName.getText().toString().trim();
                if (productName.isEmpty()) {
                    Toast.makeText(SimpleProductActivity.this, "Please enter product name", Toast.LENGTH_SHORT).show();
                    return;
                }
                productAdapter.add(productName);
                edtProductName.setText("");
                edtProductName.requestFocus();
            }
        });
    }
}
