package com.alisha.pocketvault;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;


public class AnalysisActivity extends AppCompatActivity {

    private EditText fromDatePicker, toDatePicker;
    private RadioButton incomeRadioButton, expenseRadioButton;
    private Button analyzeButton;
    private TextView resultIncome, resultExpense;
    private FirebaseFirestore firestore;
    private String userId;
    private long fromDateMillis, toDateMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analysis);

        // Initialize Firebase and get user ID
        firestore = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getUid();

        // Initialize UI components
        fromDatePicker = findViewById(R.id.fromDatePicker);
        toDatePicker = findViewById(R.id.toDatePicker);
        incomeRadioButton = findViewById(R.id.incomeRadioButton);
        expenseRadioButton = findViewById(R.id.expenseRadioButton);
        analyzeButton = findViewById(R.id.analyzeButton);
        resultIncome = findViewById(R.id.resultIncome);
        resultExpense = findViewById(R.id.resultExpense);

        // Date pickers for start and end dates
        fromDatePicker.setOnClickListener(v -> showDatePickerDialog(true));
        toDatePicker.setOnClickListener(v -> showDatePickerDialog(false));

        // Analyze button click listener
        analyzeButton.setOnClickListener(v -> {
            if (validateInputs()) {
                fetchAndAnalyzeData();
            }
        });
    }

    private void showDatePickerDialog(boolean isFromDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    String formattedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.getTime());
                    if (isFromDate) {
                        fromDatePicker.setText(formattedDate);
                        fromDateMillis = calendar.getTimeInMillis();
                    } else {
                        toDatePicker.setText(formattedDate);
                        toDateMillis = calendar.getTimeInMillis();
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private boolean validateInputs() {
        if (fromDatePicker.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please select a start date.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (toDatePicker.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please select an end date.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (fromDateMillis > toDateMillis) {
            Toast.makeText(this, "Start date cannot be after end date.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void fetchAndAnalyzeData() {
        CollectionReference expensesRef = firestore.collection("expenses");
        expensesRef.whereEqualTo("uid", userId)
                .whereGreaterThanOrEqualTo("time", fromDateMillis)
                .whereLessThanOrEqualTo("time", toDateMillis)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    long totalIncome = 0;
                    long totalExpense = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ExpenseModel expense = doc.toObject(ExpenseModel.class);
                        if (expense.getTime() >= fromDateMillis && expense.getTime() <= toDateMillis) {
                            if ("Income".equalsIgnoreCase(expense.getType())) {
                                totalIncome += expense.getAmount();
                            } else if ("Expense".equalsIgnoreCase(expense.getType())) {
                                totalExpense += expense.getAmount();
                            }
                        }
                    }

                    if (incomeRadioButton.isChecked()) {
                        resultIncome.setText(String.valueOf(totalIncome));
                        resultExpense.setText("0");
                    } else if (expenseRadioButton.isChecked()) {
                        resultExpense.setText(String.valueOf(totalExpense));
                        resultIncome.setText("0");
                    }else {
                        Toast.makeText(this, "Please select either income or expense.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("AnalysisActivity", "Error fetching data", e);
                });
    }
}