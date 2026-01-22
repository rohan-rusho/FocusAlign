package com.andromo.dev832723.app944517;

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

    private EditText editTextTaskType, editTextTimeOfDay;
    private AppCompatButton btnCalcAlign, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTaskType = findViewById(R.id.editTextTaskType);
        editTextTimeOfDay = findViewById(R.id.editTextTimeOfDay);
        btnCalcAlign = findViewById(R.id.btnCalcAlign);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Alignment score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalcAlign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAlignment();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateAlignment() {
        String taskTypeStr = editTextTaskType.getText().toString().trim().toLowerCase();
        String timeOfDayStr = editTextTimeOfDay.getText().toString().trim().toLowerCase();

        if (taskTypeStr.isEmpty() || timeOfDayStr.isEmpty()) {
            Toast.makeText(this, "Enter both task type and time of day.", Toast.LENGTH_SHORT).show();
            return;
        }

        int score = 0;
        String verdict = "";
        // Simple rules
        // Deep work (focus): morning=10, afternoon=7, evening=4
        // Fast tasks: morning=7, afternoon=10, evening=7
        // Admin: morning=3, afternoon=6, evening=10

        if (taskTypeStr.equals("deep")) {
            if (timeOfDayStr.equals("morning")) { score = 10; verdict = "Perfect alignment!"; }
            else if (timeOfDayStr.equals("afternoon")) { score = 7; verdict = "Good alignment."; }
            else if (timeOfDayStr.equals("evening")) { score = 4; verdict = "Weak alignment."; }
            else verdict = "Unknown time of day.";
        } else if (taskTypeStr.equals("fast")) {
            if (timeOfDayStr.equals("morning")) { score = 7; verdict = "Good alignment."; }
            else if (timeOfDayStr.equals("afternoon")) { score = 10; verdict = "Perfect alignment!"; }
            else if (timeOfDayStr.equals("evening")) { score = 7; verdict = "Good alignment."; }
            else verdict = "Unknown time of day.";
        } else if (taskTypeStr.equals("admin")) {
            if (timeOfDayStr.equals("morning")) { score = 3; verdict = "Weak alignment."; }
            else if (timeOfDayStr.equals("afternoon")) { score = 6; verdict = "Okay alignment."; }
            else if (timeOfDayStr.equals("evening")) { score = 10; verdict = "Perfect alignment!"; }
            else verdict = "Unknown time of day.";
        } else {
            verdict = "Unknown task type.";
        }

        resultText = (score > 0) ? String.format("Alignment Score: %d/10\n%s", score, verdict) : verdict;
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FocusAlign Result", resultText);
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
        editTextTaskType.setText("");
        editTextTimeOfDay.setText("");
        resultText = "";
        textResult.setText("Alignment score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}