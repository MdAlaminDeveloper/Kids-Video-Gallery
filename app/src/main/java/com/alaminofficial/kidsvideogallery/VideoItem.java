package com.alaminofficial.kidsvideogallery;

import android.net.Uri;
import java.io.Serializable;

public class VideoItem {
    public String title;
    public Uri uri;

    public VideoItem(String title, Uri uri) {
        this.title = title;
        this.uri = uri;
    }
}