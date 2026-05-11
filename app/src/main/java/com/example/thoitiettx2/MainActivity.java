package com.example.thoitiettx2;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etMaKhuVuc, etNhietDo, etDoAm;
    private Spinner spKieuThoiTiet;
    private RecyclerView recyclerView;

    private List<WeatherItem> weatherList = new ArrayList<>();
    private WeatherAdapter adapter;
    private int selectedIndex = -1; // Chỉ mục item đang được chọn để sửa

    private final String[] kieuThoiTietOptions = {"Nắng nhẹ", "Nhiều mây", "Mưa"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ view
        etMaKhuVuc = findViewById(R.id.etMaKhuVuc);
        etNhietDo = findViewById(R.id.etNhietDo);
        etDoAm = findViewById(R.id.etDoAm);
        spKieuThoiTiet = findViewById(R.id.spKieuThoiTiet);
        recyclerView = findViewById(R.id.recyclerView);

        // Setup Spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, kieuThoiTietOptions);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spKieuThoiTiet.setAdapter(spinnerAdapter);

        // Load cache khi khởi động
        weatherList = CacheManager.loadFromCache(this);

        // Setup RecyclerView
        adapter = new WeatherAdapter(this, weatherList, position -> {
            // Khi chọn 1 mục trên RecyclerView -> hiển thị lên các điều khiển
            selectedIndex = position;
            WeatherItem item = weatherList.get(position);
            etMaKhuVuc.setText(item.getMaKhuVuc());
            etNhietDo.setText(String.valueOf(item.getNhietDo()));
            etDoAm.setText(String.valueOf(item.getDoAm()));

            for (int i = 0; i < kieuThoiTietOptions.length; i++) {
                if (kieuThoiTietOptions[i].equals(item.getKieuThoiTiet())) {
                    spKieuThoiTiet.setSelection(i);
                    break;
                }
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    // Inflate menu (Thêm, Sửa, Lưu)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Thêm
        if (id == R.id.menu_them) {
            String ma = etMaKhuVuc.getText().toString().trim();
            String nhietStr = etNhietDo.getText().toString().trim();
            String doAmStr = etDoAm.getText().toString().trim();
            String kieu = spKieuThoiTiet.getSelectedItem().toString();

            if (ma.isEmpty() || nhietStr.isEmpty() || doAmStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return true;
            }

            WeatherItem newItem = new WeatherItem(ma, Integer.parseInt(nhietStr), Integer.parseInt(doAmStr), kieu);
            weatherList.add(newItem);
            adapter.notifyItemInserted(weatherList.size() - 1);
            clearInputs();
            Toast.makeText(this, "Đã thêm!", Toast.LENGTH_SHORT).show();
            return true;
        }

        // Sửa
        if (id == R.id.menu_sua) {
            if (selectedIndex < 0 || selectedIndex >= weatherList.size()) {
                Toast.makeText(this, "Vui lòng chọn một mục để sửa!", Toast.LENGTH_SHORT).show();
                return true;
            }
            String ma = etMaKhuVuc.getText().toString().trim();
            String nhietStr = etNhietDo.getText().toString().trim();
            String doAmStr = etDoAm.getText().toString().trim();
            String kieu = spKieuThoiTiet.getSelectedItem().toString();

            if (ma.isEmpty() || nhietStr.isEmpty() || doAmStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return true;
            }

            WeatherItem edited = weatherList.get(selectedIndex);
            edited.setMaKhuVuc(ma);
            edited.setNhietDo(Integer.parseInt(nhietStr));
            edited.setDoAm(Integer.parseInt(doAmStr));
            edited.setKieuThoiTiet(kieu);
            adapter.notifyItemChanged(selectedIndex);
            selectedIndex = -1;
            clearInputs();
            Toast.makeText(this, "Đã cập nhật!", Toast.LENGTH_SHORT).show();
            return true;
        }
// xoa va cap nhat lai list
        if (id == R.id.menu_xoa) {
            if (selectedIndex < 0 || selectedIndex >= weatherList.size()) {
                Toast.makeText(this, "Vui lòng chọn 1 dòng để xóa!", Toast.LENGTH_SHORT).show();
                return true;
            }

            new AlertDialog.Builder(this).setTitle("Xác nhận").setMessage("Bạn có chắc chắn muốn xóa mục này không?").setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    weatherList.remove(selectedIndex);
                    adapter.notifyDataSetChanged();
                    selectedIndex = -1;
                    clearInputs();
                    Toast.makeText(MainActivity.this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton("Hủy", null).show();

            return true;
        }
        if (id == R.id.menu_thoat) {
            new AlertDialog.Builder(this).setTitle("Xác nhận thoát").setMessage("Bạn có chắc muốn thoát ứng dụng không?").setPositiveButton("Có", (d, w) -> finish()).setNegativeButton("Không", null).show();
            return true;
        }
        if (id == R.id.menu_thongke) {
            thongKe();
            return true;
        }
        if (id == R.id.menu_tinhtoan) {
            tinhToan();
            return true;
        }
        //  Lưu vào Cache
        if (id == R.id.menu_luu_cache) {
            CacheManager.saveToCache(this, weatherList);
            String noiDung = CacheManager.readRawFromCache(this);
            docVaHienThi("Cache Storage (SharedPreferences)", noiDung);
            Toast.makeText(this, "Đã lưu vào bộ nhớ tạm!", Toast.LENGTH_SHORT).show();
            return true;
        }
// Lưu - Internal Storage
        if (id == R.id.menu_luu_internal) {
            boolean ok = StorageManager.saveToInternal(this, weatherList);
            if (ok) {
                // Đọc lại nội dung vừa ghi → gợi ý hiển thị lại màn hình
                String noiDung = StorageManager.readRawFromInternal(this);
                docVaHienThi("Internal Storage", noiDung);
            } else {
                Toast.makeText(this, "Lỗi khi lưu Internal Storage!", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        // Lưu - External Storage
        if (id == R.id.menu_luu_external) {
            if (!StorageManager.isExternalAvailable()) {
                Toast.makeText(this, "External Storage không khả dụng!", Toast.LENGTH_SHORT).show();
                return true;
            }
            // Truyền context vào (đã sửa – bỏ static không có ctx)
            boolean ok = StorageManager.saveToExternal(this, weatherList);
            if (ok) {
                // Đọc lại nội dung vừa ghi → gợi ý hiển thị lại màn hình
                String noiDung = StorageManager.readRawFromExternal(this);
                docVaHienThi("External Storage", noiDung);
            } else {
                Toast.makeText(this, "Lỗi khi lưu External Storage!", Toast.LENGTH_SHORT).show();
            }
            return true;
        }


        return super.onOptionsItemSelected(item);
    }

    private void clearInputs() {
        etMaKhuVuc.setText("");
        etNhietDo.setText("");
        etDoAm.setText("");
        spKieuThoiTiet.setSelection(0);
    }

    //THỐNG KÊ: dùng vòng lặp – hiển thị lại giao diện
    private void thongKe() {
        if (weatherList.isEmpty()) {
            Toast.makeText(this, "Danh sách trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        int nangnhe = 0, nhieumay = 0, mua = 0;
        int tongNhiet = 0, tongDoAm = 0;

        // Vòng lặp thống kê (theo yêu cầu: thực hiện qua 1 vòng lặp)
        for (WeatherItem w : weatherList) {
            tongNhiet += w.getNhietDo();
            tongDoAm += w.getDoAm();
            switch (w.getKieuThoiTiet()) {
                case "Nắng nhẹ":
                    nangnhe++;
                    break;
                case "Nhiều mây":
                    nhieumay++;
                    break;
                case "Mưa":
                    mua++;
                    break;
            }
        }

        int n = weatherList.size();
        String ketQua = "Tổng số khu vực   : " + n + "\n" + "Nhiệt độ trung bình: " + (tongNhiet / n) + "°C\n" + "Độ ẩm trung bình  : " + (tongDoAm / n) + "%\n\n" + "Nắng nhẹ  : " + nangnhe + " khu vực\n" + "Nhiều mây : " + nhieumay + " khu vực\n" + "Mưa       : " + mua + " khu vực";

        // Hiển thị kết quả trở lại giao diện (TextView thống kê)
        TextView tvThongKe = findViewById(R.id.tvThongKe);
        tvThongKe.setText(ketQua);

        new AlertDialog.Builder(this).setTitle("Kết quả thống kê").setMessage(ketQua).setPositiveButton("Đóng", null)

                .show();
    }

    //3 lệnh if lồng nhau – xếp loại cảnh báo thời tiết
    private void tinhToan() {
        if (selectedIndex < 0 || selectedIndex >= weatherList.size()) {
            Toast.makeText(this, "Chọn 1 khu vực để tính toán!", Toast.LENGTH_SHORT).show();
            return;
        }
        WeatherItem w = weatherList.get(selectedIndex);

        // 3 lệnh if lồng nhau (theo yêu cầu đề)
        String mucDoNhiet, mucDoAm, canhBao;

        if (w.getNhietDo() >= 35) {
            if (w.getNhietDo() >= 40) {
                mucDoNhiet = "Cực nóng (>= 40°C)";
            } else {
                mucDoNhiet = "Nóng (35–39°C)";
            }
        } else if (w.getNhietDo() >= 25) {
            mucDoNhiet = "Ấm (25–34°C)";
        } else if (w.getNhietDo() >= 15) {
            mucDoNhiet = "Mát (15–24°C)";
        } else {
            mucDoNhiet = "Lạnh (< 15°C)";
        }

        if (w.getDoAm() >= 80) {
            mucDoAm = "Độ ẩm cao (>= 80%)";
        } else if (w.getDoAm() >= 50) {
            mucDoAm = "Độ ẩm TB (50–79%)";
        } else {
            mucDoAm = "Độ ẩm thấp (< 50%)";
        }

        // Chọn có 3 nhánh (theo yêu cầu)
        switch (w.getKieuThoiTiet()) {
            case "Nắng nhẹ":
                canhBao = "Thời tiết tốt, nên ra ngoài!";
                break;
            case "Nhiều mây":
                canhBao = "Thời tiết trung bình, có thể mang ô!";
                break;
            case "Mưa":
                canhBao = "Trời mưa, nhớ mang ô!";
                break;
            default:
                canhBao = "Không xác định";
        }

        String ketQua = "Mã khu vực : " + w.getMaKhuVuc() + "\n" + "Nhiệt độ   : " + w.getNhietDo() + "°C → " + mucDoNhiet + "\n" + "Độ ẩm      : " + w.getDoAm() + "% → " + mucDoAm + "\n" + "Kiểu TT    : " + w.getKieuThoiTiet() + "\n\n" + "⚡ Cảnh báo: " + canhBao;

        new AlertDialog.Builder(this).setTitle("Kết quả tính toán").setMessage(ketQua).setPositiveButton("Đóng", null).show();
    }

    private void docVaHienThi(String loai, String noiDung) {
        // Cập nhật TextView tóm tắt trên giao diện
        TextView tvThongKe = findViewById(R.id.tvThongKe);
        tvThongKe.setText(" Nội dung vừa lưu (" + loai + "):\n" + noiDung);

        // Hiện AlertDialog gợi ý nội dung
        new AlertDialog.Builder(this).setTitle("Nội dung vừa ghi – " + loai).setMessage(noiDung.isEmpty() ? "(Không có dữ liệu)" : noiDung).setPositiveButton("Đóng", null).show();
    }

}