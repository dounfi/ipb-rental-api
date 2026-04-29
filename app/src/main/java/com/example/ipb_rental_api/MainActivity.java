package com.example.ipb_rental_api;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvBarang;
    private BarangAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private ExtendedFloatingActionButton fabAdd;
    private BarangApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvBarang = findViewById(R.id.rvBarang);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        fabAdd = findViewById(R.id.fabAdd);

        apiService = RetrofitClient.getApiService();

        rvBarang.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BarangAdapter(new ArrayList<>(), new BarangAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(BarangModel barang) {
                showFormBottomSheet(barang);
            }

            @Override
            public void onDeleteClick(BarangModel barang) {
                showDeleteConfirmation(barang);
            }
        });
        rvBarang.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::fetchData);
        fabAdd.setOnClickListener(v -> showFormBottomSheet(null));

        fetchData();
    }

    private void fetchData() {
        swipeRefresh.setRefreshing(true);
        apiService.getAllBarang().enqueue(new Callback<List<BarangModel>>() {
            @Override
            public void onResponse(Call<List<BarangModel>> call, Response<List<BarangModel>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setBarangList(response.body());
                } else {
                    Toast.makeText(MainActivity.this, "Gagal mengambil data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<BarangModel>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showFormBottomSheet(BarangModel barang) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_barang, null);
        bottomSheetDialog.setContentView(view);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextInputEditText etNama = view.findViewById(R.id.etNamaBarang);
        AutoCompleteTextView spinnerKategori = view.findViewById(R.id.spinnerKategori);
        TextInputEditText etHargaSewa = view.findViewById(R.id.etHargaSewa);
        TextInputEditText etStok = view.findViewById(R.id.etStok);
        AutoCompleteTextView spinnerStatus = view.findViewById(R.id.spinnerStatus);
        AutoCompleteTextView spinnerKondisi = view.findViewById(R.id.spinnerKondisi);
        TextInputEditText etDeskripsi = view.findViewById(R.id.etDeskripsi);
        MaterialButton btnSimpan = view.findViewById(R.id.btnSimpan);

        // Setup Dropdowns
        String[] kategoriOptions = {"Elektronik", "Perlengkapan Event", "Fotografi & Videografi", "Olahraga", "Umum"};
        String[] statusOptions = {"Tersedia", "Disewa"};
        String[] kondisiOptions = {"Baik", "Rusak"};

        spinnerKategori.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, kategoriOptions));
        spinnerStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, statusOptions));
        spinnerKondisi.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, kondisiOptions));

        boolean isEdit = barang != null;
        tvTitle.setText(isEdit ? "Update Data Barang" : "Tambah Barang Baru");

        if (isEdit) {
            etNama.setText(barang.getNamaBarang());
            spinnerKategori.setText(barang.getKategori(), false);
            etHargaSewa.setText(String.valueOf(barang.getHargaSewaPerHari()));
            etStok.setText(String.valueOf(barang.getStok()));
            spinnerStatus.setText(barang.getStatus(), false);
            spinnerKondisi.setText(barang.getKondisi(), false);
            etDeskripsi.setText(barang.getDeskripsi());
        }

        btnSimpan.setOnClickListener(v -> {
            String nama = etNama.getText().toString();
            String kategori = spinnerKategori.getText().toString();
            String hargaStr = etHargaSewa.getText().toString();
            String stokStr = etStok.getText().toString();
            String status = spinnerStatus.getText().toString();
            String kondisi = spinnerKondisi.getText().toString();
            String deskripsi = etDeskripsi.getText().toString();

            if (nama.isEmpty() || kategori.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty() || status.isEmpty() || kondisi.isEmpty()) {
                Toast.makeText(this, "Semua field (kecuali deskripsi) harus diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);

            BarangModel inputBarang = new BarangModel(nama, kategori, harga, stok, deskripsi, status, kondisi);
            if (isEdit) {
                updateBarang(barang.getId(), inputBarang);
            } else {
                addBarang(inputBarang);
            }
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    private void addBarang(BarangModel barang) {
        progressBar.setVisibility(View.VISIBLE);
        apiService.createBarang(barang).enqueue(new Callback<BarangModel>() {
            @Override
            public void onResponse(Call<BarangModel> call, Response<BarangModel> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Berhasil menambah barang", Toast.LENGTH_SHORT).show();
                    fetchData();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menambah barang", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BarangModel> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBarang(String id, BarangModel barang) {
        progressBar.setVisibility(View.VISIBLE);
        apiService.updateBarang(id, barang).enqueue(new Callback<BarangModel>() {
            @Override
            public void onResponse(Call<BarangModel> call, Response<BarangModel> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Berhasil update barang", Toast.LENGTH_SHORT).show();
                    fetchData();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal update barang", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BarangModel> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmation(BarangModel barang) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Barang")
                .setMessage("Apakah Anda yakin ingin menghapus " + barang.getNamaBarang() + "?")
                .setPositiveButton("Hapus Sekarang", (dialog, which) -> deleteBarang(barang.getId()))
                .setNegativeButton("Batal", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteBarang(String id) {
        progressBar.setVisibility(View.VISIBLE);
        apiService.deleteBarang(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Berhasil menghapus barang", Toast.LENGTH_SHORT).show();
                    fetchData();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menghapus barang", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
