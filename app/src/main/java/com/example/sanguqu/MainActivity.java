package com.example.sanguqu;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.android.volley.DefaultRetryPolicy; // <-- Import Tambahan untuk Timeout
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;

public class MainActivity extends AppCompatActivity {

    private final String BASE_URL = "https://script.google.com/macros/s/AKfycbz1PoUoaBYoI2dAtISZkoVzg1Y8h_lWjFYOqORHCTVuL7YkhPU_957PY0Cc84LVMULT5w/exec";

    private EditText etEmail, etPassword;
    private Spinner spinner_role;
    private AppCompatButton btnMasukDashboard;
    private ProgressBar progressBar;
    private ImageView ivMataPassword;

    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 🛠️ Hubungan ID disesuaikan penuh dengan logcat & kustom XML terbaru
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spinner_role = findViewById(R.id.spinner_role);                 // Tipe data: Spinner
        btnMasukDashboard = findViewById(R.id.btnMasukDashboard);       // Tipe data: AppCompatButton
        progressBar = findViewById(R.id.progressBar);
        ivMataPassword = findViewById(R.id.ivMataPassword);

        // Mengatur opsi role di dalam Spinner
        String[] pilihanRole = {"Santri / Wali", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, pilihanRole);
        spinner_role.setAdapter(adapter);

        // Aksi menyembunyikan/melihat isi password lewat ikon mata
        ivMataPassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivMataPassword.setAlpha(0.5f);
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivMataPassword.setAlpha(1.0f);
            }
            isPasswordVisible = !isPasswordVisible;
            etPassword.setSelection(etPassword.getText().length());
        });

        // Trigger validasi login ke Google Sheets via Volley
        btnMasukDashboard.setOnClickListener(v -> {
            String emailUser = etEmail.getText().toString().trim();
            String passwordUser = etPassword.getText().toString().trim();

            if (emailUser.isEmpty() || passwordUser.isEmpty()) {
                Toast.makeText(MainActivity.this, "Email/Username & Password tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            } else {
                prosesLoginKeSheets(emailUser, passwordUser);
            }
        });
    }

    private void prosesLoginKeSheets(String user, String pass) {
        btnMasukDashboard.setEnabled(false);
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        String urlLogin = BASE_URL + "?action=login&username=" + Uri.encode(user) + "&password=" + Uri.encode(pass);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, urlLogin, null,
                response -> {
                    btnMasukDashboard.setEnabled(true);
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    try {
                        String status = response.getString("status");
                        String message = response.getString("message");

                        if ("success".equals(status)) {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();

                            String roleDariDatabase = response.getString("role");
                            String namaSantri = response.getString("nama_santri");

                            if ("admin".equalsIgnoreCase(roleDariDatabase)) {
                                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Intent intent = new Intent(MainActivity.this, UserDashboardActivity.class);
                                intent.putExtra("NAMA_SANTRI", namaSantri);
                                startActivity(intent);
                                finish();
                            }
                        } else {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Gagal menguraikan respons JSON!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    btnMasukDashboard.setEnabled(true);
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    error.printStackTrace();
                    Toast.makeText(MainActivity.this, "Koneksi internet bermasalah!", Toast.LENGTH_SHORT).show();
                }
        );

        // ⏱️ TAMBAHAN BARU: Mengatur waktu tunggu Volley menjadi 15 detik sebelum memicu eror koneksi
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                15000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonObjectRequest);
    }
}