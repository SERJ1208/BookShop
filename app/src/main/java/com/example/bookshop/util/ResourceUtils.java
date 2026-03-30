package com.example.bookshop.util;

import android.content.Context;

import com.example.bookshop.R;

import java.util.Locale;

public class ResourceUtils {
    public static int resolveBookImage(Context context, String imageName) {
        int resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        return resId != 0 ? resId : R.drawable.ic_book_placeholder;
    }

    public static String formatPrice(double price) {
        return String.format(Locale.US, "%.0f ₽", price);
    }
}
