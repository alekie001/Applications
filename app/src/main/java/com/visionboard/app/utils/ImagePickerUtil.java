package com.visionboard.app.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class ImagePickerUtil {
    
    public static Intent getImagePickerIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        return Intent.createChooser(intent, "Select Image");
    }
    
    public static Uri getImageUri(Context context, Intent data) {
        if (data != null && data.getData() != null) {
            return data.getData();
        }
        return null;
    }
}
