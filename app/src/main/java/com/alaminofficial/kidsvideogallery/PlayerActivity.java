package com.alaminofficial.kidsvideogallery;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class PlayerActivity extends AppCompatActivity {

    private ExoPlayer player;
    private PlayerView playerView;
    private View lockOverlay;
    private ImageButton btnChildLock, btnToggleList;
    private LinearLayout listContainer;
    private RecyclerView rvMiniVideos;

    private boolean isLocked = false;
    private boolean isFullScreen = false; // শুরুতে ডিফল্ট Portrait + নিচে লিস্ট

    private ArrayList<String> uriStrings;
    private ArrayList<String> titles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FullScreenHelper.enable(this);
        setContentView(R.layout.activity_player);

        // শুরুতে ডিফল্ট Portrait মোড সেট করা
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        playerView = findViewById(R.id.playerView);
        lockOverlay = findViewById(R.id.lockOverlay);
        btnChildLock = findViewById(R.id.btnChildLock);
        btnToggleList = findViewById(R.id.btnToggleList);
        listContainer = findViewById(R.id.listContainer);
        rvMiniVideos = findViewById(R.id.rvMiniVideos);

        uriStrings = getIntent().getStringArrayListExtra("PLAYLIST_URIS");
        titles = getIntent().getStringArrayListExtra("PLAYLIST_TITLES");
        int startIndex = getIntent().getIntExtra("START_INDEX", 0);

        if (titles == null) titles = new ArrayList<>();

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        if (uriStrings != null && !uriStrings.isEmpty()) {
            List<MediaItem> mediaItems = new ArrayList<>();
            for (String s : uriStrings) {
                mediaItems.add(MediaItem.fromUri(Uri.parse(s)));
            }
            player.setMediaItems(mediaItems, startIndex, 0);
            player.prepare();
            player.play();
        }

        rvMiniVideos.setLayoutManager(new LinearLayoutManager(this));
        rvMiniVideos.setAdapter(new MiniVideoAdapter());

        // বাটনে ক্লিক করলে Full Screen / Portrait List টগল হবে
        btnToggleList.setOnClickListener(v -> {
            if (isLocked) return;
            toggleFullScreen(!isFullScreen);
        });

        // চাইল্ড লক (২ সেকেন্ড চেপে ধরলে কাজ করবে)
        btnChildLock.setOnClickListener(v ->
                Toast.makeText(this, "লক/আনলক করতে বাটনটি ২ সেকেন্ড চেপে ধরুন", Toast.LENGTH_SHORT).show()
        );

        btnChildLock.setOnLongClickListener(v -> {
            isLocked = !isLocked;
            lockOverlay.setVisibility(isLocked ? View.VISIBLE : View.GONE);
            btnToggleList.setVisibility(isLocked ? View.GONE : View.VISIBLE);
            btnChildLock.setAlpha(isLocked ? 0.4f : 1.0f);
            if (isLocked) playerView.hideController();
            Toast.makeText(this, isLocked ? "স্ক্রিন লক হয়েছে" : "স্ক্রিন আনলক হয়েছে", Toast.LENGTH_SHORT).show();
            return true;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isLocked) return;
                if (isFullScreen) {
                    toggleFullScreen(false);
                } else {
                    finish();
                }
            }
        });
    }

    private void toggleFullScreen(boolean fullScreen) {
        this.isFullScreen = fullScreen;
        if (fullScreen) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            listContainer.setVisibility(View.GONE);
            btnToggleList.setImageResource(android.R.drawable.arrow_down_float);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            listContainer.setVisibility(View.VISIBLE);
            btnToggleList.setImageResource(android.R.drawable.arrow_up_float);
        }
        FullScreenHelper.enable(this);
    }

    // ফোন ফিজিক্যালি ঘোরালে Auto Rotation অনুযায়ী UI মানিয়ে নেবে
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (isLocked) return;

        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            isFullScreen = true;
            listContainer.setVisibility(View.GONE);
            btnToggleList.setImageResource(android.R.drawable.arrow_down_float);
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            isFullScreen = false;
            listContainer.setVisibility(View.VISIBLE);
            btnToggleList.setImageResource(android.R.drawable.arrow_up_float);
        }
        FullScreenHelper.enable(this);
    }

    class MiniVideoAdapter extends RecyclerView.Adapter<MiniVideoAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            String title = pos < titles.size() ? titles.get(pos) : ("ভিডিও " + (pos + 1));
            Uri uri = Uri.parse(uriStrings.get(pos));

            h.tvTitle.setText(BanglaNameMapper.toBanglaDigits(title));
            Glide.with(PlayerActivity.this).load(uri).centerCrop().into(h.ivThumb);

            h.itemView.setOnClickListener(v -> {
                player.seekTo(pos, 0);
                player.play();
            });
        }

        @Override
        public int getItemCount() {
            return uriStrings == null ? 0 : uriStrings.size();
        }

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

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}