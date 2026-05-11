package com.example.thoitiettx2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WeatherAdapter extends RecyclerView.Adapter<WeatherAdapter.ViewHolder> {
    private Context context;
    private List<WeatherItem> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public WeatherAdapter(Context context, List<WeatherItem> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_weather, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeatherItem item = list.get(position);
        holder.tvMaKhuVuc.setText("Mã khu vực: " + item.getMaKhuVuc());
        holder.tvNhietDo.setText("Nhiệt độ: " + item.getNhietDo());
        holder.tvDoAm.setText("Độ ẩm: " + item.getDoAm());
        holder.tvKieuThoiTiet.setText("Kiểu thời tiết: " + item.getKieuThoiTiet());

        // d) Hiển thị icon theo kiểu thời tiết
        switch (item.getKieuThoiTiet()) {
            case "Nắng nhẹ":
                holder.imgWeather.setImageResource(R.drawable.a);
                break;
            case "Nhiều mây":
                holder.imgWeather.setImageResource(R.drawable.b);
                break;
            case "Mưa":
                holder.imgWeather.setImageResource(R.drawable.t);
                break;
            default:
                holder.imgWeather.setImageResource(android.R.drawable.ic_menu_help);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgWeather;
        TextView tvMaKhuVuc, tvNhietDo, tvDoAm, tvKieuThoiTiet;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgWeather      = itemView.findViewById(R.id.imgWeather);
            tvMaKhuVuc      = itemView.findViewById(R.id.tvMaKhuVuc);
            tvNhietDo       = itemView.findViewById(R.id.tvNhietDo);
            tvDoAm          = itemView.findViewById(R.id.tvDoAm);
            tvKieuThoiTiet  = itemView.findViewById(R.id.tvKieuThoiTiet);
        }
    }
}
