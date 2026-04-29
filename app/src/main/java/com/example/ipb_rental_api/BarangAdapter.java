package com.example.ipb_rental_api;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class BarangAdapter extends RecyclerView.Adapter<BarangAdapter.BarangViewHolder> {

    private List<BarangModel> barangList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(BarangModel barang);
        void onDeleteClick(BarangModel barang);
    }

    public BarangAdapter(List<BarangModel> barangList, OnItemClickListener listener) {
        this.barangList = barangList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BarangViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_barang, parent, false);
        return new BarangViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BarangViewHolder holder, int position) {
        BarangModel barang = barangList.get(position);
        holder.tvNamaBarang.setText(barang.getNamaBarang());
        holder.tvKategori.setText(barang.getKategori());
        
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        holder.tvHargaSewa.setText(formatter.format(barang.getHargaSewaPerHari()) + " / hari");
        
        holder.tvStok.setText("Stok: " + barang.getStok());
        holder.tvDeskripsi.setText(barang.getDeskripsi());
        
        holder.chipKondisi.setText(barang.getKondisi());
        holder.chipStatus.setText(barang.getStatus());

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(barang));
        holder.btnHapus.setOnClickListener(v -> listener.onDeleteClick(barang));
    }

    @Override
    public int getItemCount() {
        return barangList.size();
    }

    public void setBarangList(List<BarangModel> barangList) {
        this.barangList = barangList;
        notifyDataSetChanged();
    }

    static class BarangViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaBarang, tvKategori, tvHargaSewa, tvStok, tvDeskripsi;
        Chip chipKondisi, chipStatus;
        Button btnEdit, btnHapus;

        public BarangViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaBarang = itemView.findViewById(R.id.tvNamaBarang);
            tvKategori = itemView.findViewById(R.id.tvKategori);
            tvHargaSewa = itemView.findViewById(R.id.tvHargaSewa);
            tvStok = itemView.findViewById(R.id.tvStok);
            tvDeskripsi = itemView.findViewById(R.id.tvDeskripsi);
            chipKondisi = itemView.findViewById(R.id.chipKondisi);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
