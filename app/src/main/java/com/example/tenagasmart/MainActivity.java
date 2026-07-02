package com.example.tenagasmart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits, etRebate;
    private TextView tvResultCharges, tvResultFinalCost;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        etRebate = findViewById(R.id.etRebate);
        tvResultCharges = findViewById(R.id.tvResultCharges);
        tvResultFinalCost = findViewById(R.id.tvResultFinalCost);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnViewList = findViewById(R.id.btnViewList);
        Button btnAbout = findViewById(R.id.btnAbout);

        // Setup Spinner Months [cite: 13]
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> processCalculation());
        btnViewList.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ListActivity.class)));
        btnAbout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void processCalculation() {
        String unitsStr = etUnits.getText().toString().trim();
        String rebateStr = etRebate.getText().toString().trim();

        // Good Design Practice: Validasi Input [cite: 31, 50]
        if (unitsStr.isEmpty()) {
            etUnits.setError("Sila masukkan unit kWh");
            return;
        }
        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            etUnits.setError("Unit mestilah di antara 1 hingga 1000 kWh"); // Sesuai syarat min 1 max 1000 [cite: 14]
            return;
        }

        if (rebateStr.isEmpty()) {
            etRebate.setError("Sila masukkan rebate (0-5)");
            return;
        }
        double rebate = Double.parseDouble(rebateStr);
        if (rebate < 0 || rebate > 5) {
            etRebate.setError("Rebate mestilah di antara 0% hingga 5%"); // Sesuai syarat [cite: 14]
            return;
        }

        // Jalankan logik pengiraan [cite: 25, 26]
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        // Papar hasil pada halaman yang sama [cite: 32]
        tvResultCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvResultFinalCost.setText(String.format("Final Cost (After Rebate): RM %.2f", finalCost));

        // Simpan ke local database secara asynchronus
        Bill newBill = new Bill();
        newBill.month = spinnerMonth.getSelectedItem().toString();
        newBill.units = units;
        newBill.rebate = rebate;
        newBill.totalCharges = totalCharges;
        newBill.finalCost = finalCost;

        new Thread(() -> {
            db.billDao().insert(newBill);
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Data berjaya disimpan!", Toast.LENGTH_SHORT).show());
        }).start();
    }
}