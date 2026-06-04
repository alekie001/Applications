package com.visionboard.app.utils;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.visionboard.app.models.BibleVerse;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.List;

public class BibleVerseLoader {
    
    public static List<BibleVerse> loadVersesFromAssets(Context context, String filename) {
        try {
            InputStream inputStream = context.getAssets().open(filename);
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();
            
            String json = new String(buffer, "UTF-8");
            Gson gson = new Gson();
            Type listType = new TypeToken<List<BibleVerse>>() {}.getType();
            
            return gson.fromJson(json, listType);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
