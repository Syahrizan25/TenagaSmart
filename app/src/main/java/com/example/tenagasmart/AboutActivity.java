package com.example.tenagasmart;

import android.os.Bundle;
import android.text.util.Linkify;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // 1. AKTIFKAN BUTANG BACK PADA TITLE BAR
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Developer Profile");
        }

        TextView tvGithub = findViewById(R.id.tvGithub);
        tvGithub.setText("https://github.com/username-anda/projek-ict602");
        Linkify.addLinks(tvGithub, Linkify.WEB_URLS);
    }

    // 2. LOGIK JIKA BUTANG BACK DITEKAN
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Menutup halaman ini dan kembali ke halaman utama
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}