package com.example.sanguqu;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class UserDashboardActivity extends AppCompatActivity {

    // ⚠️ Gunakan URL Web App Google Apps Script Anda yang aktif
    private final String BASE_URL = "https://script.google.com/macros/s/AKfycbz1PoUoaBYoI2dAtISZkoVzg1Y8h_lWjFYOqORHCTVuL7YkhPU_957PY0Cc84LVMULT5w/exec";

    private TextView tvNamaSantriUser, tvSaldoSantriUser, tvStatusAbsenUser;
    private ImageView btnKeluar;
    private String namaSantriTerpilih = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // 1. Hubungkan ID Komponen UI
        tvNamaSantriUser = findViewById(R.id.tvNamaSantriUser);
        tvSaldoSantriUser = findViewById(R.id.tvSaldoSantriUser);
        tvStatusAbsenUser = findViewById(R.id.tvStatusAbsenUser);
        btnKeluar = findViewById(R.id.btnKeluar);

        // 2. Ambil parameter nama login awal dari Intent
        if (getIntent().hasExtra("NAMA_SANTRI")) {
            namaSantriTerpilih = getIntent().getStringExtra("NAMA_SANTRI");
            tvNamaSantriUser.setText(namaSantriTerpilih);
        } else {
            tvNamaSantriUser.setText("Data Tidak Ditemukan");
            tvSaldoSantriUser.setText("Rp 0");
            tvStatusAbsenUser.setText("[ - ]");
            Toast.makeText(this, "Sesi tidak valid, silakan login ulang", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 3. Aksi Tombol Logout Akun Wali Santri
        btnKeluar.setOnClickListener(v -> {
            Toast.makeText(UserDashboardActivity.this, "Berhasil keluar akun", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(UserDashboardActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // 4. Mekanisme Auto-Refresh Data Secara Real-time Saat Tampilan Dibuka
    @Override
    protected void onResume() {
        super.onResume();
        if (!namaSantriTerpilih.isEmpty()) {
            ambilDataTerbaruDariSheets(namaSantriTerpilih);
        }
    }

    // Fungsi Request API Mengambil Status Saldo & Presensi Terbaru Milik Santri Tertentu
    private void ambilDataTerbaruDariSheets(String nama) {
        // Mengamankan string nama dari spasi/karakter khusus saat dikirim melalui URL
        String urlGetDetail = BASE_URL + "?action=getSantriStatus&nama=" + Uri.encode(nama);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, urlGetDetail, null,
                response -> {
                    try {
                        // Ambil variabel saldo dan status absensi terupdate dari response server
                        String saldoTerbaru = response.getString("saldo");
                        String statusAbsenTerbaru = response.getString("status_presensi");

                        // Pasang ke UI layar
                        tvSaldoSantriUser.setText(saldoTerbaru);
                        tvStatusAbsenUser.setText("[ " + statusAbsenTerbaru + " ]");

                    } catch (JSONException e) {
                        e.printStackTrace();
                        tvSaldoSantriUser.setText("Gagal Parse");
                        tvStatusAbsenUser.setText("[ ERROR ]");
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(UserDashboardActivity.this, "Gagal sinkronisasi data terbaru", Toast.LENGTH_SHORT).show();
                    tvSaldoSantriUser.setText("Rp --.---");
                    tvStatusAbsenUser.setText("[ OFFLINE ]");
                }
        );

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonObjectRequest);
    }
}