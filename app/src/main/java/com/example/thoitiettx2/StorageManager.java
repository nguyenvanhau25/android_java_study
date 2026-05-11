package com.example.thoitiettx2;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {

    private static final String FILE_NAME = "weather_data.json";

    private static final String TAG = "StorageManager";


    public static boolean saveToInternal(Context ctx, List<WeatherItem> list) {

        try {

            FileOutputStream fos = ctx.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);

            String json = new Gson().toJson(list);

            fos.write(json.getBytes());

            fos.close();

            return true;

        } catch (IOException e) {

            Log.e(TAG, "saveToInternal error: " + e.getMessage());

            return false;
        }
    }

    public static String readRawFromInternal(Context ctx) {
        StringBuilder sb = new StringBuilder();
        try {
            FileInputStream fis = ctx.openFileInput(FILE_NAME);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            fis.close();
        } catch (IOException e) {
            Log.e(TAG, "readRawFromInternal error: " + e.getMessage());
        }
        return sb.toString();
    }
    // Đọc Internal → trả về List (dùng khi load dữ liệu)
    public static List<WeatherItem> loadFromInternal(Context ctx) {
        try {
            String raw = readRawFromInternal(ctx);
            if (raw.isEmpty()) return new ArrayList<>();
            Type type = new TypeToken<List<WeatherItem>>() {}.getType();
            return new Gson().fromJson(raw, type);
        } catch (Exception e) {
            Log.e(TAG, "loadFromInternal error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static boolean isExternalAvailable() {

        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
    }

    public static boolean saveToExternal(Context ctx, List<WeatherItem> list) {

        if (!isExternalAvailable()) {

            return false;
        }

        try {

            File dir = ctx.getExternalFilesDir(null);
            if (dir == null) return false;

            File file = new File(dir, FILE_NAME);

            // Lưu tối đa 3 thông tin tổng hợp (theo yêu cầu đề)
            int soLuu = Math.min(list.size(), 3);
            List<WeatherItem> subList = list.subList(0, soLuu);

            OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file));
            writer.write(new Gson().toJson(subList));
            writer.close();

            Log.d(TAG, "saveToExternal: " + file.getAbsolutePath());
            return true;

        } catch (IOException e) {

            Log.e(TAG, "saveToExternal error: " + e.getMessage());

            return false;
        }
    }
    // Đọc lại từ External – trả về chuỗi JSON để hiển thị gợi ý
    public static String readRawFromExternal(Context ctx) {
        StringBuilder sb = new StringBuilder();
        try {
            File dir = ctx.getExternalFilesDir(null);
            if (dir == null) return "";
            File file = new File(dir, FILE_NAME);
            if (!file.exists()) return "";

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();

        } catch (IOException e) {
            Log.e(TAG, "readRawFromExternal error: " + e.getMessage());
        }
        return sb.toString();
    }
    // dọc từ external trả về list

    public static List<WeatherItem> loadFromExternal(Context ctx) {
        try {
            String raw = readRawFromExternal(ctx);
            if (raw.isEmpty()) return new ArrayList<>();
            Type type = new TypeToken<List<WeatherItem>>() {}.getType();
            return new Gson().fromJson(raw, type);
        } catch (Exception e) {
            Log.e(TAG, "loadFromExternal error: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}