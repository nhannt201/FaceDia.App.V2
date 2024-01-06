package vn.sun.studio.face.diagnose.library;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class ImagePicker {

    private static final int REQUEST_IMAGE_PICK = 100;

    private Activity activity;
    private OnImagePickedListener onImagePickedListener;
    private String currentPhotoPath;

    public ImagePicker(Activity activity, OnImagePickedListener onImagePickedListener) {
        this.activity = activity;
        this.onImagePickedListener = onImagePickedListener;
    }

    public void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        activity.startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    public void handleActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                Uri selectedImageUri = data.getData();
                String imagePath = ImageFilePath.getPath(activity, selectedImageUri);
                File imageFile = ImageFilePath.getFileFromUri(activity, selectedImageUri);
                if (onImagePickedListener != null) {
//                    onImagePickedListener.onImagePicked(imagePath);
                    try {
                        onImagePickedListener.onImagePicked(imageFile);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
//                    // Đọc dữ liệu từ file và gọi phương thức mới
//                    try {
//                        byte[] imageData = readBytesFromFile(imagePath);
//                        onImagePickedListener.onImagePicked(imageData);
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                    }
                }
            }
        }
    }

    // Phương thức để đọc dữ liệu từ file thành mảng byte
    private byte[] readBytesFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        FileInputStream fis = new FileInputStream(file);
        byte[] data = new byte[(int) file.length()];
        fis.read(data);
        fis.close();
        return data;
    }



    public interface OnImagePickedListener {
//        void onImagePicked(String imagePath);
//        void onImagePicked(byte[] imageData);
        void onImagePicked(File imageFile) throws IOException;
    }

}






 class ImageFilePath {

    public static String getPath(Context context, Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String filePath = cursor.getString(column_index);
            cursor.close();
            return filePath;
        }
        return uri.getPath();
    }

    public static File getFileFromUri(Context context, Uri uri) {
        String imagePath = getPath(context, uri);
        if (imagePath != null) {
            return new File(imagePath);
        }
        return null;
    }
}
