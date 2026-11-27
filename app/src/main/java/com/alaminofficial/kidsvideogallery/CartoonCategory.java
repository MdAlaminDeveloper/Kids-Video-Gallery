package com.alaminofficial.kidsvideogallery;

import android.net.Uri;
import java.util.ArrayList;
import java.util.List;

public class CartoonCategory {
    public String name;
    public Uri customThumbnailUri;
    public List<VideoItem> videos = new ArrayList<>();

    public CartoonCategory(String name) {
        this.name = name;
    }

    public Uri getDisplayThumbnail() {
        if (customThumbnailUri != null) return customThumbnailUri;
        return videos.isEmpty() ? null : videos.get(0).uri;
    }
}