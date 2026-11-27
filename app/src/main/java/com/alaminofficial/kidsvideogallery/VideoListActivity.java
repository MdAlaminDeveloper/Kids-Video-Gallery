package com.alaminofficial.kidsvideogallery;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class VideoListActivity extends AppCompatActivity {

    private RecyclerView rvVideos;
    private String categoryName;
    private List<VideoItem> videoList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_list);

        categoryName = getIntent().getStringExtra("CATEGORY_NAME");
        TextView tvHeader = findViewById(R.id.tvCategoryHeader);
        tvHeader.setText(categoryName);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvVideos = findViewById(R.id.rvVideos);
        rvVideos.setLayoutManager(new LinearLayoutManager(this));

        Executors.newSingleThreadExecutor().execute(() -> {
            List<CartoonCategory> all = CartoonScanner.loadCategories(this);
            for (CartoonCategory cat : all) {
                if (cat.name.equals(categoryName)) {
                    videoList = cat.videos;
                    break;
                }
            }
            runOnUiThread(() -> rvVideos.setAdapter(new VideoAdapter()));
        });
    }


    class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            VideoItem video = videoList.get(pos);
            h.tvTitle.setText(video.title);
            Glide.with(VideoListActivity.this).load(video.uri).centerCrop().into(h.ivThumb);

            h.itemView.setOnClickListener(v -> {
                ArrayList<String> uriStrings = new ArrayList<>();
                for (VideoItem item : videoList) uriStrings.add(item.uri.toString());

                Intent intent = new Intent(VideoListActivity.this, PlayerActivity.class);
                intent.putStringArrayListExtra("PLAYLIST_URIS", uriStrings);
                intent.putExtra("START_INDEX", pos);
                startActivity(intent);
            });
        }

        @Override public int getItemCount() { return videoList.size(); }

        class VH extends RecyclerView.ViewHolder {
            ImageView ivThumb;
            TextView tvTitle;
            VH(View v) {
                super(v);
                ivThumb = v.findViewById(R.id.ivVideoThumb);
                tvTitle = v.findViewById(R.id.tvVideoTitle);
            }
        }
    }
}