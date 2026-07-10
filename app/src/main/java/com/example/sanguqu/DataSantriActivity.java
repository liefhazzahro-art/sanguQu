package com.example.sanguqu;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataSantriActivity extends AppCompatActivity {

    // ⚠️ Gunakan BASE_URL Web App Google Apps Script Anda yang sama
    private final String BASE_URL = "https://script.google.com/macros/s/AKfycbz1PoUoaBYoI2dAtISZkoVzg1Y8h_lWjFYOqORHCTVuL7YkhPU_957PY0Cc84LVMULT5w/exec";

    private ImageView btnBack;
    private ListView lvDataSantri;
    private TextView tvTotalSantri;

    // Siapkan list penampung data global agar bisa di-update oleh Volley
    private List<Map<String, String>> dataList = new ArrayList<>();
    private SimpleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_santri);

        // 1. Inisialisasi Komponen View
        btnBack = findViewById(R.id.btnBack);
        lvDataSantri = findViewById(R.id.lvDataSantri);
        tvTotalSantri = findViewById(R.id.tvTotalSantri);

        // 2. Fungsi Tombol Kembali (Lambda Style v ->)
        btnBack.setOnClickListener(v -> finish());

        // 3. Setup Awal Adapter (Menggunakan list kosong terlebih dahulu)
        String[] from = {"nama_key", "detail_key"};
        int[] to = {android.R.id.text1, android.R.id.text2};

        adapter = new SimpleAdapter(
                this,
                dataList,
                android.R.layout.simple_list_item_2, // Template list bawaan Android
                from,
                to
        );
        lvDataSantri.setAdapter(adapter);

        // 4. Ambil data asli dari Google Sheets secara otomatis saat halaman dibuka
        ambilDataSantriDariSheets();
    }

    private void ambilDataSantriDariSheets() {
        String urlGet = BASE_URL + "?action=readSantri";

        Toast.makeText(this, "Memuat data santri...", Toast.LENGTH_SHORT).show();

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, urlGet, null,
                response -> {
                    try {
                        dataList.clear(); // Bersihkan data tiruan lama

                        // Mengupdate total text di Card atas sesuai jumlah baris riil di Google Sheets
                        tvTotalSantri.setText(response.length() + " Santri");

                        // Looping untuk membaca data JSON kiriman dari Google Sheets
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            String nama = obj.getString("nama");
                            String saldo = obj.getString("saldo");
                            String status = obj.getString("status");

                            Map<String, String> item = new HashMap<>();
                            item.put("nama_key", nama);
                            // Menggabungkan saldo dan status kehadiran di baris kedua (sub-item)
                            item.put("detail_key", "Sangu: Rp " + saldo + "  •  Status: " + status);
                            dataList.add(item);
                        }

                        // Beritahu adapter bahwa data telah berubah agar ListView diperbarui
                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(DataSantriActivity.this, "Format data dari server salah!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(DataSantriActivity.this, "Gagal terhubung ke Google Sheets!", Toast.LENGTH_LONG).show());

        // Jalankan antrean Volley
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonArrayRequest);
    }
}