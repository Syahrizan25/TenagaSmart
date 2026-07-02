package com.example.tenagasmart;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ListActivity extends AppCompatActivity {

    private ListView listView;
    private AppDatabase db;
    private List<Bill> billList = new ArrayList<>();
    private ArrayAdapter<Bill> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        // Aktifkan Back Button di Action Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Saved Bills");
        }

        db = AppDatabase.getDatabase(this);
        listView = findViewById(R.id.listView);

        // Custom Adapter untuk memaparkan Month dan Final Cost sahaja
        // GANTIKAN BLOK ADAPTER ANDA DENGAN KOD DI BAWAH:
        adapter = new ArrayAdapter<Bill>(this, android.R.layout.simple_list_item_2, android.R.id.text1, billList) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);

                Bill currentBill = billList.get(position);
                if (currentBill != null) {
                    text1.setText("Month: " + currentBill.month);
                    text2.setText(String.format("Final Cost: RM %.2f", currentBill.finalCost));
                }
                return view;
            }
        }; // Pastikan ada penutup }; di sini sebelum setAdapter

        listView.setAdapter(adapter);

        // Klik pada senarai untuk ke halaman butiran (Detail)
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Bill selectedBill = billList.get(position);
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selectedBill.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        new Thread(() -> {
            List<Bill> data = db.billDao().getAllBills();
            runOnUiThread(() -> {
                billList.clear();
                billList.addAll(data);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    // Fungsi klik Back Button pada Action Bar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}