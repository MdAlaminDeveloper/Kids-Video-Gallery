package com.alaminofficial.kidsvideogallery;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "KidsCartoonPrefs";
    private static final String KEY_GUIDE_SHOWN = "folder_guide_shown_v1";

    private static final int[] BACK_LAYER_COLORS = {
            0xFFFFB703, // হলুদ-কমলা
            0xFF38BDF8, // স্কাই ব্লু
            0xFFF472B6, // পিঙ্ক
            0xFF4ADE80, // সবুজ
            0xFFA78BFA  // হালকা পার্পল
    };

    private RecyclerView rvCategories;
    private long backPressedTime = 0;

    private final ActivityResultLauncher<String[]> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), r -> loadData());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FullScreenHelper.enable(this);
        setContentView(R.layout.activity_main);

        rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new GridLayoutManager(this, 2));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                long currentTime = System.currentTimeMillis();
                if (currentTime - backPressedTime < 2000) {
                    finish();
                } else {
                    backPressedTime = currentTime;
                    Toast.makeText(
                            MainActivity.this,
                            "অ্যাপ থেকে বের হতে আবার Back চাপুন",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });

        checkPermissions();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            FullScreenHelper.enable(this);
        }
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED) {
                loadData();
            } else {
                permLauncher.launch(new String[]{
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_IMAGES
                });
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                loadData();
            } else {
                permLauncher.launch(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE});
            }
        }
    }

    private void loadData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<CartoonCategory> list = CartoonScanner.loadCategories(this);
            runOnUiThread(() -> {
                rvCategories.setAdapter(new CategoryAdapter(list));
                showFirstTimeFolderGuideIfNeeded();
            });
        });
    }

    private void showFirstTimeFolderGuideIfNeeded() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_GUIDE_SHOWN, false)) {
            return;
        }

        String message = "ফোনের File Manager খুলে নিচের নিয়মে কার্টুন রাখুন:\n\n"
                + "১. Internal Storage-এ যান\n"
                + "২. Movies ফোল্ডার না থাকলে তৈরী করুন \n "
                + "৩. Cartoons ফোল্ডার তৈরি করুন\n"
                + "৪. Cartoons এর ভেতরে আলাদা নামে ফোল্ডার বানান (যেমন: Meena, TomAndJerry)\n"
                + "৫. ওই ফোল্ডারে কার্টুন ভিডিও (.mp4) এবং কভার ছবির জন্য thumbnail.png রাখুন\n\n"
                + "নতুন ফোল্ডার বা ভিডিও রাখলে অ্যাপটি নিজে থেকেই ক্যাটাগরি সাজিয়ে নেবে।";

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("📁 ফোল্ডার সেটিংস নির্দেশিকা")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("ঠিক আছে", (d, which) -> {
                    prefs.edit().putBoolean(KEY_GUIDE_SHOWN, true).apply();
                    d.dismiss();
                })
                .create();

        dialog.show();

        Typeface banglaRegular = ResourcesCompat.getFont(this, R.font.hind_siliguri_regular);
        Typeface banglaBold = ResourcesCompat.getFont(this, R.font.hind_siliguri_regular);

        if (banglaRegular != null) {
            TextView msgView = dialog.findViewById(android.R.id.message);
            if (msgView != null) {
                msgView.setTypeface(banglaRegular);
                msgView.setTextSize(15f);
                msgView.setLineSpacing(6f, 1.1f);
            }
        }
        if (banglaBold != null && dialog.getButton(AlertDialog.BUTTON_POSITIVE) != null) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTypeface(banglaBold);
        }
    }

    class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {
        List<CartoonCategory> items;

        CategoryAdapter(List<CartoonCategory> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            CartoonCategory cat = items.get(pos);
            h.tvName.setText(BanglaNameMapper.toBanglaCategory(cat.name));
            h.tvCount.setText(BanglaNameMapper.toBanglaCount(cat.videos.size()));

            if (h.cardBackLayer != null) {
                h.cardBackLayer.setCardBackgroundColor(BACK_LAYER_COLORS[pos % BACK_LAYER_COLORS.length]);
            }

            Glide.with(MainActivity.this)
                    .load(cat.getDisplayThumbnail())
                    .centerCrop()
                    .into(h.ivThumb);

            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(MainActivity.this, VideoListActivity.class);
                i.putExtra("CATEGORY_NAME", cat.name);
                startActivity(i);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            CardView cardBackLayer;
            ImageView ivThumb;
            TextView tvName, tvCount;

            VH(View v) {
                super(v);
                cardBackLayer = v.findViewById(R.id.cardBackLayer);
                ivThumb = v.findViewById(R.id.ivCatThumb);
                tvName = v.findViewById(R.id.tvCatName);
                tvCount = v.findViewById(R.id.tvCatCount);
            }
        }
    }
}