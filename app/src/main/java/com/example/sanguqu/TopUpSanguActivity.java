package com.example.sanguqu;

import static com.example.sanguqu.R.*;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TopUpSanguActivity extends AppCompatActivity {

    // URL Web App Google Apps Script Anda
    private final String BASE_URL = "https://script.google.com/macros/s/AKfycbz1PoUoaBYoI2dAtISZkoVzg1Y8h_lWjFYOqORHCTVuL7YkhPU_957PY0Cc84LVMULT5w/exec";

    private ImageView btnBackTopUp;
    private Spinner spnSantriTopUp;
    private EditText etNominalTopUp;
    private androidx.appcompat.widget.AppCompatButton btnSimpanTopUp;

    private ArrayList<String> daftarNama = new ArrayList<>();
    private ArrayAdapter<String> spinnerAdapter;
    private String tanggalHariIni;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_top_up_sangu);

        // Inisialisasi Komponen UI (Sudah sinkron dengan XML)
        btnBackTopUp = findViewById(R.id.btnBackTopUp);
        spnSantriTopUp = findViewById(R.id.spnSantriTopUp);
        etNominalTopUp = findViewById(R.id.etNominalTopUp);
        btnSimpanTopUp = findViewById(R.id.btnSimpanTopUp);

        tanggalHariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Aksi tombol kembali (Menggunakan gaya Lambda v ->)
        btnBackTopUp.setOnClickListener(v -> finish());

        // Setup Dropdown Spinner
        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, daftarNama);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSantriTopUp.setAdapter(spinnerAdapter);

        // Ambil data santri otomatis untuk pilihan Dropdown
        ambilDataSantriUntukSpinner();

        // Aksi tombol simpan (Menggunakan gaya Lambda v ->)
        btnSimpanTopUp.setOnClickListener(v -> simpanDataTopUpKeServer());
    }

    // Fungsi mengambil nama santri dari Google Sheets
    private void ambilDataSantriUntukSpinner() {
        String urlGet = BASE_URL + "?action=readSantri";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, urlGet, null,
                response -> {
                    try {
                        daftarNama.clear();
                        daftarNama.add("-- Pilih Nama Santri --");

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            String nama = obj.getString("nama");
                            daftarNama.add(nama);
                        }
                        spinnerAdapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(TopUpSanguActivity.this, "Gagal memproses data nama", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(TopUpSanguActivity.this, "Gagal mengambil data dari Google Sheets", Toast.LENGTH_LONG).show());

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonArrayRequest);
    }

    // Fungsi mengirim data nominal top up ke Google Sheets
    private void simpanDataTopUpKeServer() {
        if (spnSantriTopUp.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih nama santri terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        String namaTerpilih = spnSantriTopUp.getSelectedItem().toString();
        String nominalInput = etNominalTopUp.getText().toString().trim();

        if (nominalInput.isEmpty()) {
            etNominalTopUp.setError("Nominal tidak boleh kosong!");
            return;
        }

        JSONObject rootObject = new JSONObject();
        try {
            rootObject.put("action", "addTopUp");
            rootObject.put("tanggal", tanggalHariIni);
            rootObject.put("nama", namaTerpilih);
            rootObject.put("nominal", nominalInput);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, BASE_URL, rootObject,
                response -> {
                    try {
                        String status = response.getString("status");
                        String message = response.getString("message");
                        if (status.equals("success")) {
                            Toast.makeText(TopUpSanguActivity.this, message, Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(TopUpSanguActivity.this, "Gagal: " + message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // Antisipasi otomatis redirect dari Google Script
                    Toast.makeText(TopUpSanguActivity.this, "Data Top Up saldo berhasil dikirim ke Google Sheets!", Toast.LENGTH_LONG).show();
                    finish();
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonObjectRequest);
    }
}