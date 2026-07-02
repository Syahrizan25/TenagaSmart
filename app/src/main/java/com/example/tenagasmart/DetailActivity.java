package com.example.tenagasmart;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private EditText etUnits, etRebate;
    private TextView tvMonth, tvTotalCharges, tvFinalCost;
    private AppDatabase db;
    private Bill currentBill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Record");
        }

        db = AppDatabase.getDatabase(this);

        tvMonth = findViewById(R.id.tvMonth);
        etUnits = findViewById(R.id.etUnitsDetail);
        etRebate = findViewById(R.id.etRebateDetail);
        tvTotalCharges = findViewById(R.id.tvTotalChargesDetail);
        tvFinalCost = findViewById(R.id.tvFinalCostDetail);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        int billId = getIntent().getIntExtra("BILL_ID", -1);

        new Thread(() -> {
            for (Bill b : db.billDao().getAllBills()) {
                if (b.id == billId) {
                    currentBill = b;
                    break;
                }
            }
            if (currentBill != null) {
                runOnUiThread(this::populateFields);
            }
        }).start();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());
    }

    // Pastikan fungsi ini ditutup dengan betul di atasnya sebelum bermula populateFields()

    private void populateFields() {
        if (currentBill != null) {
            tvMonth.setText("Month: " + currentBill.month);
            etUnits.setText(String.valueOf(currentBill.units));
            etRebate.setText(String.valueOf(currentBill.rebate));
            tvTotalCharges.setText(String.format("Total Charges: RM %.2f", currentBill.totalCharges));
            tvFinalCost.setText(String.format("Final Cost: RM %.2f", currentBill.finalCost));
        }
    }

    private void updateRecord() {
        String unitsStr = etUnits.getText().toString().trim();
        String rebateStr = etRebate.getText().toString().trim();

        if (unitsStr.isEmpty() || rebateStr.isEmpty()) {
            Toast.makeText(this, "Sila isi semua ruangan!", Toast.LENGTH_SHORT).show();
            return;
        }

        double units = Double.parseDouble(unitsStr);
        double rebate = Double.parseDouble(rebateStr);

        if (units < 1 || units > 1000 || rebate < 0 || rebate > 5) {
            Toast.makeText(this, "Ralat pada input unit (1-1000) atau rebate (0-5)!", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        currentBill.units = units;
        currentBill.rebate = rebate;
        currentBill.totalCharges = totalCharges;
        currentBill.finalCost = finalCost;

        new Thread(() -> {
            db.billDao().update(currentBill);
            runOnUiThread(() -> {
                Toast.makeText(DetailActivity.this, "Rekod dikemaskini!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private void deleteRecord() {
        new Thread(() -> {
            db.billDao().delete(currentBill);
            runOnUiThread(() -> {
                Toast.makeText(DetailActivity.this, "Rekod dipadam!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
