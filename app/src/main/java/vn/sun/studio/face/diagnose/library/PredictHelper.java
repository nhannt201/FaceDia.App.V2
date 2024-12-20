package vn.sun.studio.face.diagnose.library;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.exifinterface.media.ExifInterface;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import vn.sun.studio.face.diagnose.R;

public class PredictHelper {
    public static List<double[]> getBoundingBoxes(String json_predict) {
        try {
            JSONObject predictObject = new JSONObject(json_predict);
            JSONArray predictedBoundingBoxes = predictObject.optJSONArray("predictedBoundingBoxes");

            if (predictedBoundingBoxes == null) {
                return new ArrayList<>();
            }

            double[] doubleArray = convertJSONArrayToDoubleArray(predictedBoundingBoxes);

            List<double[]> boundingBoxes = new ArrayList<>();

            int length = doubleArray.length;

            for (int i = 0; i < length; i += 4) {
                double[] fourElements = new double[4];

                for (int j = 0; j < 4 && i + j < length; j++) {
                    fourElements[j] = doubleArray[i + j];
                }

                boundingBoxes.add(fourElements);
            }

            return boundingBoxes;

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private static double[] convertJSONArrayToDoubleArray(JSONArray jsonArray) throws JSONException {
        int length = jsonArray.length();
        double[] doubleArray = new double[length];

        for (int i = 0; i < length; i++) {
            doubleArray[i] = jsonArray.getDouble(i);
        }

        return doubleArray;
    }

    public static boolean hasAnce(String json_predict) {
        List<double[]> boundingBoxes = getBoundingBoxes(json_predict);
        return !boundingBoxes.isEmpty();
    }

    public static void setImageAndDraw(Context context, ImageView imageView, String json_predict, String uploadFilePath, TextView processingTextView, Runnable callNextAction) {
        List<double[]> boundingBoxes = getBoundingBoxes(json_predict);

        Bitmap originalBitmap = BitmapFactory.decodeFile(uploadFilePath);

        // Đoạn mã mới thêm vào: Đọc EXIF và xoay bitmap cho đúng hướng.
        try {
            ExifInterface exif = new ExifInterface(uploadFilePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotationInDegrees = exifToDegrees(orientation);

            if (rotationInDegrees != 0) {
                Matrix matrix = new Matrix();
                matrix.preRotate(rotationInDegrees);
                originalBitmap = Bitmap.createBitmap(originalBitmap, 0, 0, originalBitmap.getWidth(), originalBitmap.getHeight(), matrix, true);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        Bitmap newBitmap = Bitmap.createBitmap(originalBitmap.getWidth(), originalBitmap.getHeight(), originalBitmap.getConfig());

        if(boundingBoxes.isEmpty()) {
            saveBitmapToFile(context, originalBitmap);
            callNextAction.run();
            return;
        }

        Paint paint = new Paint();
        paint.setColor(Color.GREEN);
        paint.setStrokeWidth(2);
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(100);

        final Canvas canvas = new Canvas(newBitmap);

        canvas.drawBitmap(originalBitmap, 0, 0, null);

        final Handler handler = new Handler();

        AtomicInteger completedIterations = new AtomicInteger();

        final int totalIterations = boundingBoxes.size();

        for (int i = 0; i < totalIterations; i++) {

            final int index = i;

            Bitmap finalOriginalBitmap = originalBitmap;
            handler.postDelayed(() -> {
                completedIterations.getAndIncrement();
                processingTextView.setText(context.getString(R.string.scanning_position_ance));

                double[] box = boundingBoxes.get(index);

                float predictionLeft = (float) box[0];
                float predictionTop = (float) box[1];
                float predictionRight = (float) box[2];
                float predictionBottom = (float) box[3];

                float viewWidth = finalOriginalBitmap.getWidth();
                float viewHeight = finalOriginalBitmap.getHeight();

                int normalizedBoxHeight = 600;
                int normalizedBoxWidth = 800;

                float top = viewHeight * predictionTop / normalizedBoxHeight;
                float bottom = viewHeight * predictionBottom / normalizedBoxHeight;
                float left = viewWidth * predictionLeft / normalizedBoxWidth;
                float right = viewWidth * predictionRight / normalizedBoxWidth;

                canvas.drawRect(left, top, right, bottom, paint);
                imageView.setImageBitmap(newBitmap);
                if(completedIterations.get() == totalIterations) {
                    saveBitmapToFile(context, newBitmap);
                    callNextAction.run();
                }

            }, i * 500L);

        }

    }

    public static int exifToDegrees(int exifOrientation) {
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_90) {
            return 90;
        } else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_180) {
            return 180;
        } else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_270) {
            return 270;
        }
        return 0;
    }


    public static Bitmap rotateBitmapIfNeeded(Bitmap bitmap, String imagePath) {
        try {
            ExifInterface exif = new ExifInterface(imagePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotationInDegrees = exifToDegrees(orientation);
            if (rotationInDegrees != 0) {
                Matrix matrix = new Matrix();
                matrix.preRotate(rotationInDegrees);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    public static void saveBitmapToFile(Context context, Bitmap bitmap) {
        String cacheFolder = context.getExternalFilesDir(null).getAbsolutePath() + "/cache/";
        File directory = new File(cacheFolder);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String fileName = "face.jpg";

        File file = new File(directory, fileName);

        try {
            FileOutputStream outputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
            outputStream.flush();
            outputStream.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
