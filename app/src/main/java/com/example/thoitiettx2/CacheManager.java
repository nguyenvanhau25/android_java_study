package com.example.thoitiettx2;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CacheManager {

    private static final String PREF_NAME = "WeatherCache";
    private static final String KEY_DATA  = "weather_list";

    // Lưu vào Cache (SharedPreferences) – tối đa 3 mục
    public static void saveToCache(Context ctx, List<WeatherItem> list) {
        // Lưu tối đa 3 thông tin tổng hợp (theo yêu cầu đề)
        int soLuu = Math.min(list.size(), 3);
        List<WeatherItem> subList = list.subList(0, soLuu);

        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = new Gson().toJson(subList);
        prefs.edit().putString(KEY_DATA, json).apply();
    }

    // Đọc từ Cache → trả về List
    public static List<WeatherItem> loadFromCache(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_DATA, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<WeatherItem>>() {}.getType();
        return new Gson().fromJson(json, type);
    }

    // Đọc raw JSON từ Cache → trả về String để hiển thị gợi ý (docVaHienThi)
    public static String readRawFromCache(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_DATA, "");
        return json == null ? "" : json;
    }
}