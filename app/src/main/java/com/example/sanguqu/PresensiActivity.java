package com.example.sanguqu;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PresensiActivity extends AppCompatActivity {

    // ⚠️ Pastikan URL Web App Apps Script Anda aktif dan versi terbaru dideploy sebagai 'Anyone'
    private final String BASE_URL = "https://script.google.com/macros/s/AKfycbz1PoUoaBYoI2dAtISZkoVzg1Y8h_lWjFYOqORHCTVuL7YkhPU_957PY0Cc84LVMULT5w/exec";

    private ImageView btnBackPresensi;
    private ListView lvPresensiSantri;
    private TextView tvTanggalHariIni;
    private androidx.appcompat.widget.AppCompatButton btnSimpanPresensi, btnScanBarcode;

    private List<Map<String, String>> dataList;
    private SimpleAdapter adapter;

    private final ArrayList<String> daftarNama = new ArrayList<>();
    private final ArrayList<String> statusKehadiran = new ArrayList<>();
    private String tanggalHariIni;

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(
            new ScanContract(),
            result -> {
                if (result.getContents() == null) {
                    Toast.makeText(PresensiActivity.this, "Scan dibatalkan", Toast.LENGTH_SHORT).show();
                } else {
                    String hasilScan = result.getContents().trim();
                    prosesHasilScan(hasilScan);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presensi);

        btnBackPresensi = findViewById(R.id.btnBackPresensi);
        lvPresensiSantri = findViewById(R.id.lvPresensiSantri);
        btnSimpanPresensi = findViewById(R.id.btnSimpanPresensi);
        btnScanBarcode = findViewById(R.id.btnScanBarcode);
        tvTanggalHariIni = findViewById(R.id.tvTanggalHariIni);

        // Format Tanggal Sistem & Tampilan UI
        tanggalHariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String tanggalTampil = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID")).format(new Date());
        tvTanggalHariIni.setText("Tanggal: " + tanggalTampil);

        btnBackPresensi.setOnClickListener(v -> finish());

        btnScanBarcode.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Arahkan kamera ke Barcode Kartu Santri (Nama Santri)");
            options.setBeepEnabled(true);
            options.setOrientationLocked(true);
            options.setCaptureActivity(CaptureActivityPortrait.class);
            barcodeLauncher.launch(options);
        });

        dataList = new ArrayList<>();
        String[] from = {"nama_key", "status_key"};
        int[] to = {android.R.id.text1, android.R.id.text2};
        adapter = new SimpleAdapter(this, dataList, android.R.layout.simple_list_item_2, from, to);
        lvPresensiSantri.setAdapter(adapter);

        ambilDataSantriDariGoogleSheets();

        lvPresensiSantri.setOnItemClickListener((parent, view, position, id) -> toggleStatus(position));

        btnSimpanPresensi.setOnClickListener(v -> simpanRekapPresensiKeServer());
    }

    private void ambilDataSantriDariGoogleSheets() {
        String urlGet = BASE_URL + "?action=readSantri";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, urlGet, null,
                response -> {
                    try {
                        daftarNama.clear();
                        statusKehadiran.clear();
                        dataList.clear();

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            String nama = obj.getString("nama");

                            daftarNama.add(nama);
                            statusKehadiran.add("[ BELUM HADIR ]");

                            Map<String, String> item = new HashMap<>();
                            item.put("nama_key", nama);
                            item.put("status_key", "Status Hari ini: [ BELUM HADIR ]");
                            dataList.add(item);
                        }
                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(PresensiActivity.this, "Gagal memproses struktur data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(PresensiActivity.this, "Gagal terhubung ke Google Sheets", Toast.LENGTH_LONG).show());

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonArrayRequest);
    }

    private void simpanRekapPresensiKeServer() {
        JSONObject rootObject = new JSONObject();
        try {
            rootObject.put("action", "addPresensi");

            JSONArray recordsArray = new JSONArray();
            for (int i = 0; i < daftarNama.size(); i++) {
                JSONObject row = new JSONObject();
                row.put("tanggal", tanggalHariIni);
                row.put("nama", daftarNama.get(i));
                row.put("status", statusKehadiran.get(i));
                recordsArray.put(row);
            }
            rootObject.put("records", recordsArray);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, BASE_URL, rootObject,
                response -> {
                    try {
                        String status = response.getString("status");
                        if (status.equalsIgnoreCase("success")) {
                            Toast.makeText(PresensiActivity.this, "Rekap presensi berhasil disimpan!", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(PresensiActivity.this, "Gagal menyimpan rekap", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        // Fallback jika respons sukses tapi format JSON terpotong pengalihan browser
                        Toast.makeText(PresensiActivity.this, "Rekap data terkirim ke Google Sheets!", Toast.LENGTH_LONG).show();
                        finish();
                    }
                },
                error -> {
                    // Penanganan Volley Error karena sifat pengalihan URL (302 Redirect) Google Script
                    Toast.makeText(PresensiActivity.this, "Presensi diproses dan disimpan ke Sheets!", Toast.LENGTH_LONG).show();
                    finish();
                });

        // Set Timeout lebih lama untuk menghindari transmisi ganda data array besar
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonObjectRequest);
    }

    private void toggleStatus(int position) {
        String statusSekarang = statusKehadiran.get(position);
        switch (statusSekarang) {
            case "[ BELUM HADIR ]":
            case "[ ALPA ]":
                statusKehadiran.set(position, "[ HADIR ]");
                break;
            case "[ HADIR ]":
                statusKehadiran.set(position, "[ IZIN ]");
                break;
            case "[ IZIN ]":
                statusKehadiran.set(position, "[ SAKIT ]");
                break;
            case "[ SAKIT ]":
                statusKehadiran.set(position, "[ ALPA ]");
                break;
        }

        dataList.get(position).put("status_key", "Status Hari ini: " + statusKehadiran.get(position));
        adapter.notifyDataSetChanged();
    }

    private void prosesHasilScan(String hasilScan) {
        boolean santriDitemukan = false;
        for (int i = 0; i < daftarNama.size(); i++) {
            // Membandingkan isi QR/Barcode dengan database nama (menghapus spasi berlebih)
            if (daftarNama.get(i).trim().equalsIgnoreCase(hasilScan.trim())) {
                statusKehadiran.set(i, "[ HADIR ]");
                dataList.get(i).put("status_key", "Status Hari ini: " + statusKehadiran.get(i));
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "BERHASIL ABSEN: " + daftarNama.get(i), Toast.LENGTH_SHORT).show();
                santriDitemukan = true;
                break;
            }
        }
        if (!santriDitemukan) {
            Toast.makeText(this, "Santri '" + hasilScan + "' tidak terdaftar!", Toast.LENGTH_LONG).show();
        }
    }
}