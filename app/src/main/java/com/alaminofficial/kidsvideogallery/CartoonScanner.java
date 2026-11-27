package com.alaminofficial.kidsvideogallery;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartoonScanner {

    public static List<CartoonCategory> loadCategories(Context context) {
        Map<String, CartoonCategory> map = new LinkedHashMap<>();
        ContentResolver resolver = context.getContentResolver();

        // ১. Movies/Cartoons/ এর ভেতরের সব ভিডিও স্ক্যান
        String[] videoProj = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.RELATIVE_PATH
        };
        try (Cursor c = resolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                videoProj,
                MediaStore.Video.Media.RELATIVE_PATH + " LIKE ?",
                new String[]{"Movies/Cartoons/%"},
                MediaStore.Video.Media.DISPLAY_NAME + " ASC")) {

            if (c != null) {
                int idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
                int nameCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
                int pathCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.RELATIVE_PATH);

                while (c.moveToNext()) {
                    String catName = extractCategory(c.getString(pathCol));
                    if (catName != null) {
                        Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, c.getLong(idCol));
                        String title = c.getString(nameCol).replaceFirst("[.][^.]+$", ""); // এক্সটেনশন বাদ দেওয়া

                        CartoonCategory cat = map.get(catName);
                        if (cat == null) {
                            cat = new CartoonCategory(catName);
                            map.put(catName, cat);
                        }
                        cat.videos.add(new VideoItem(title, uri));
                    }
                }
            }
        }

        // ২. প্রতিটি ক্যাটাগরি ফোল্ডারে thumbnail.png খোঁজা
        String[] imgProj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.RELATIVE_PATH
        };
        try (Cursor c = resolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                imgProj,
                MediaStore.Images.Media.RELATIVE_PATH + " LIKE ? AND " + MediaStore.Images.Media.DISPLAY_NAME + " = ?",
                new String[]{"Movies/Cartoons/%", "thumbnail.png"},
                null)) {

            if (c != null) {
                int idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                int pathCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.RELATIVE_PATH);

                while (c.moveToNext()) {
                    String catName = extractCategory(c.getString(pathCol));
                    if (catName != null && map.containsKey(catName)) {
                        map.get(catName).customThumbnailUri = ContentUris.withAppendedId(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(idCol));
                    }
                }
            }
        }

        return new ArrayList<>(map.values());
    }

    private static String extractCategory(String relativePath) {
        if (relativePath == null) return null;
        String[] parts = relativePath.replaceAll("^/+|/+$", "").split("/");
        for (int i = 0; i < parts.length; i++) {
            if ("Cartoons".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1];
            }
        }
        return null;
    }
}