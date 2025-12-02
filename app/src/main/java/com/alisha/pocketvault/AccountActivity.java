package com.alisha.pocketvault;

import static java.security.AccessController.getContext;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alisha.pocketvault.databinding.ActivityAccountBinding;
import com.alisha.pocketvault.databinding.ActivityMainBinding;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AccountActivity extends AppCompatActivity implements OnItemsClick{

    ActivityAccountBinding binding;
    private ExpenseAdapter expenseAdapter;
   // Intent intent;

    private long income = 0, expense = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAccountBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        expenseAdapter = new ExpenseAdapter(this, this);
        binding.recycler.setAdapter(expenseAdapter);
        binding.recycler.setLayoutManager(new LinearLayoutManager(this));

        Intent intent = new Intent(AccountActivity.this, AddExpenseActivity.class);

        binding.addIncome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                intent.putExtra("type", "Income");
                startActivity(intent);
            }
        });
        binding.addExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                intent.putExtra("type", "Expense");
                startActivity(intent);
            }
        });

        binding.Stats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent statsIntent = new Intent(AccountActivity.this, AnalysisActivity.class);
                startActivity(statsIntent);
            }
        });
    }


        @Override
        protected void onResume() {
            super.onResume();
            income = 0; expense = 0;
            getData();
        }

        private void getData() {
            FirebaseFirestore
                    .getInstance()
                    .collection("expenses")
                    .get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                            expenseAdapter.clear();
                            List<DocumentSnapshot> disList = queryDocumentSnapshots.getDocuments();
                            for (DocumentSnapshot ds : disList) {
                                ExpenseModel expenseModel = ds.toObject(ExpenseModel.class);

                                if (expenseModel.getType().equals("Income")) {
                                    income += expenseModel.getAmount();
                                } else if (expenseModel.getType().equals("Expense")) {
                                    expense += expenseModel.getAmount();
                                }

                                expenseAdapter.add(expenseModel);
                            }
                            setUpGraph();
                        }
                    });
        }

        private void setUpGraph() {
            List<PieEntry> pieEntryList = new ArrayList<>();
            List<Integer> colorsList = new ArrayList<>();
            if (income != 0) {
                pieEntryList.add(new PieEntry(income, "Income"));
                colorsList.add(ContextCompat.getColor(this, R.color.teal_700));
            }
            if (expense != 0) {
                pieEntryList.add(new PieEntry(expense, "Expense"));
                colorsList.add(ContextCompat.getColor(this, R.color.brown));
            }
            PieDataSet pieDataSet = new PieDataSet(pieEntryList, String.valueOf(income - expense));
            pieDataSet.setValueTextColor(ContextCompat.getColor(this, R.color.white));
            PieData pieData = new PieData(pieDataSet);

            binding.pieChart.setData(pieData);
            pieDataSet.setColors(colorsList);

            binding.pieChart.getLegend().setEnabled(false);

            binding.pieChart.invalidate();
        }

    @Override
    public void onClick(ExpenseModel expenseModel) {
        Intent intent = new Intent(AccountActivity.this, AddExpenseActivity.class);
        intent.putExtra("model", expenseModel);
        startActivity(intent);
    }
}
