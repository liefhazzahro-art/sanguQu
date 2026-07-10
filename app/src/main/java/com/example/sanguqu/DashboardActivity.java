package com.example.sanguqu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class DashboardActivity extends AppCompatActivity {

    // ⚠️ Samakan dengan URL Web App Google Apps Script Anda
    private final String BASE_URL = "https://script.google.com/macros/s/AKfycbz1PoUoaBYoI2dAtISZkoVzg1Y8h_lWjFYOqORHCTVuL7YkhPU_957PY0Cc84LVMULT5w/exec";

    private TextView tvTotalAmount;
    private CardView menuDataSantri, menuPresensi, menuTopUp, menuLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // 1. Inisialisasi ID Komponen
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        menuDataSantri = findViewById(R.id.menuDataSantri);
        menuPresensi = findViewById(R.id.menuPresensi);
        menuTopUp = findViewById(R.id.menuTopUp);
        menuLogout = findViewById(R.id.menuLogout);

        // 2. Ambil Data Total Sangu Kelolaan secara Real-time dari Server
        ambilTotalKelolaanSangu();

        // 3. FUNGSI NAVIGASI: Menu Data Santri (Buka List Google Sheets)
        menuDataSantri.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, DataSantriActivity.class);
            startActivity(intent);
        });

        // 4. FUNGSI NAVIGASI: Menu Presensi (Membuka Kamera Scanner Portrait)
        menuPresensi.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, CaptureActivityPortrait.class);
            startActivity(intent);
        });

        // 5. FUNGSI NAVIGASI: Menu Top Up Sangu
        menuTopUp.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TopUpSanguActivity.class);
            startActivity(intent);
        });

        // 6. FUNGSI TOMBOL KELUAR: Kembali ke Halaman Login Utama
        menuLogout.setOnClickListener(v -> {
            Toast.makeText(DashboardActivity.this, "Keluar dari Mode Admin", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Menutup DashboardActivity agar tidak bisa di-back
        });
    }

    // Fungsi Mengambil Data Total Saldo Terakumulasi dari Server Google Sheets
    private void ambilTotalKelolaanSangu() {
        String urlSummary = BASE_URL + "?action=getTotalSangu"; // Sesuaikan action di Apps Script Anda jika berbeda

        StringRequest stringRequest = new StringRequest(Request.Method.GET, urlSummary,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.has("total_sangu")) {
                            String totalSangu = jsonObject.getString("total_sangu");
                            tvTotalAmount.setText(totalSangu); // Teks "Memuat..." otomatis terganti angka asli
                        } else {
                            tvTotalAmount.setText("Rp 0");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        tvTotalAmount.setText("Gagal Muat");
                    }
                },
                error -> {
                    error.printStackTrace();
                    tvTotalAmount.setText("Rp --.--- (Offline)");
                }
        );

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    // Opsional: Muat ulang data total kelolaan setiap kali admin kembali ke halaman ini
    @Override
    protected void onResume() {
        super.onResume();
        ambilTotalKelolaanSangu();
    }
}