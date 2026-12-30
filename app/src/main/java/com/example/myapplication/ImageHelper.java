package com.example.myapplication;

import android.content.Context;
import android.graphics.Bitmap;
import android.widget.ImageView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.Volley;

public class ImageHelper {

    private static RequestQueue requestQueue;

    public static void loadImage(Context context, String imagePathOrUrl, ImageView imageView, int fallbackDrawableId) {
        if (imagePathOrUrl == null || imagePathOrUrl.trim().isEmpty()) {
            imageView.setImageResource(fallbackDrawableId);
            return;
        }

        String path = imagePathOrUrl.trim();

        if (path.startsWith("http://") || path.startsWith("https://")) {
            if (requestQueue == null) {
                requestQueue = Volley.newRequestQueue(context.getApplicationContext());
            }

            ImageRequest imageRequest = new ImageRequest(
                    path,
                    response -> imageView.setImageBitmap(response),
                    0, 0,
                    ImageView.ScaleType.CENTER_CROP,
                    Bitmap.Config.RGB_565,
                    error -> imageView.setImageResource(fallbackDrawableId)
            );
            requestQueue.add(imageRequest);
        } else {
            int resId = context.getResources().getIdentifier(path, "drawable", context.getPackageName());
            if (resId != 0) {
                imageView.setImageResource(resId);
            } else {
                imageView.setImageResource(fallbackDrawableId);
            }
        }
    }
}
