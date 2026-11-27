package com.alaminofficial.kidsvideogallery;

import java.util.Locale;

public class BanglaNameMapper {

    public static String toBanglaCategory(String rawFolderName) {
        if (rawFolderName == null || rawFolderName.trim().isEmpty()) {
            return "কার্টুন সংগ্রহ";
        }

        String cleaned = rawFolderName.trim();

        // যদি নামের ভেতরে ইতোমধ্যে বাংলা অক্ষর থাকে, তবে সরাসরি সেটাই দেখাবে
        if (containsBangla(cleaned)) {
            return cleaned;
        }

        // আন্ডারস্কোর (_), হাইফেন (-), এবং CamelCase (যেমন TomAndJerry) আলাদা করে স্পেস দেওয়া
        cleaned = cleaned.replaceAll("[_-]+", " ");
        cleaned = cleaned.replaceAll("([a-z])([A-Z])", "$1 $2");
        cleaned = cleaned.replaceAll("\\s+", " ").trim();

        // প্রতিটি শব্দের প্রথম অক্ষর বড় হাতের করা
        String[] words = cleaned.split(" ");
        StringBuilder formatted = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                formatted.append(word.substring(0, 1).toUpperCase(Locale.ROOT));
                if (word.length() > 1) {
                    formatted.append(word.substring(1).toLowerCase(Locale.ROOT));
                }
                formatted.append(" ");
            }
        }

        String finalTitle = formatted.toString().trim();
        return toBanglaDigits(finalTitle) + " কার্টুন";
    }

    public static String toBanglaCount(int count) {
        return toBanglaDigits(count + " টি কার্টুন");
    }

    public static String toBanglaDigits(String input) {
        if (input == null) return "";
        return input
                .replace('0', '০')
                .replace('1', '১')
                .replace('2', '২')
                .replace('3', '৩')
                .replace('4', '৪')
                .replace('5', '৫')
                .replace('6', '৬')
                .replace('7', '৭')
                .replace('8', '৮')
                .replace('9', '৯');
    }

    private static boolean containsBangla(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF') {
                return true;
            }
        }
        return false;
    }
}