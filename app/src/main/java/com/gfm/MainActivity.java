package com.gfm;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPort, editTextRange;
    private AppCompatButton btnCheck, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPortCheckResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPort = findViewById(R.id.editTextPort);
        editTextRange = findViewById(R.id.editTextRange);
        btnCheck = findViewById(R.id.btnCheckPort);
        btnCopy = findViewById(R.id.btnCopyPortCheck);
        btnShare = findViewById(R.id.btnSharePortCheck);
        btnReset = findViewById(R.id.btnResetPortCheck);
        resultCard = findViewById(R.id.resultCardPortCheck);
        textPortCheckResult = findViewById(R.id.textPortCheckResult);

        resultCard.setVisibility(View.VISIBLE);
        textPortCheckResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPort();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void checkPort() {
        String portStr = editTextPort.getText().toString().trim();
        String rangeStr = editTextRange.getText().toString().trim();

        if (portStr.isEmpty() || rangeStr.isEmpty()) {
            Toast.makeText(this, "Enter port and range.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int port = Integer.parseInt(portStr);
            String[] rangeParts = rangeStr.split("-");
            if (rangeParts.length != 2) {
                resultText = "Range format invalid (e.g. 1-65535).";
            } else {
                int min = Integer.parseInt(rangeParts[0].trim());
                int max = Integer.parseInt(rangeParts[1].trim());
                if (min > max) {
                    resultText = "Range min cannot be greater than max.";
                } else if (port >= min && port <= max) {
                    resultText = String.format("VALID: %d is in range %d-%d", port, min, max);
                } else {
                    resultText = String.format("INVALID: %d is out of range %d-%d", port, min, max);
                }
            }
            textPortCheckResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PortCheck Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPort.setText("");
        editTextRange.setText("");
        resultText = "";
        textPortCheckResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}