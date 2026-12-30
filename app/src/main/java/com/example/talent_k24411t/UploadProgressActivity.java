package com.example.talent_k24411t;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class UploadProgressActivity extends AppCompatActivity {

    private MaterialButton btnOpenTax;
    private MaterialButton btnExitApp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_upload_progress);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addViews();
        addEvents();
    }

    private void addViews() {
        btnOpenTax = findViewById(R.id.btnOpenTax);
        btnExitApp = findViewById(R.id.btnExitApp);
    }

    // Onclick XML for Assignment 1 (Calculator)
    public void openCalculator(View view) {
        Intent intent = new Intent(UploadProgressActivity.this, CalculatorActivity.class);
        startActivity(intent);
    }

    private void addEvents() {
        // Anonymous Listener for Assignment 2 (Amount Tax)
        btnOpenTax.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(UploadProgressActivity.this, AmountTaxActivity.class);
                startActivity(intent);
            }
        });

        // Anonymous Listener + AlertDialog for Exit Program
        btnExitApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showExitConfirmDialog();
            }
        });
    }

    private void showExitConfirmDialog() {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.str_confirm_exit_title)
                .setMessage(R.string.str_confirm_exit_message)
                .setPositiveButton(R.string.str_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        finishAffinity();
                    }
                })
                .setNegativeButton(R.string.str_no, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                    }
                })
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }
}
