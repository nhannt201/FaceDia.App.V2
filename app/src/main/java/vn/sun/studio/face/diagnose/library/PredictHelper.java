package vn.sun.studio.face.diagnose.library;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;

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
        return boundingBoxes.size() > 0;
    }

    public static void setImageAndDraw(Context context, ImageView imageView, String json_predict, String uploadFilePath, TextView processingTextView, Runnable callNextAction) {
        List<double[]> boundingBoxes = getBoundingBoxes(json_predict);

        Bitmap originalBitmap = BitmapFactory.decodeFile(uploadFilePath);
        Bitmap newBitmap = Bitmap.createBitmap(originalBitmap.getWidth(), originalBitmap.getHeight(), originalBitmap.getConfig());

        if(boundingBoxes.size() == 0) {
            saveBitmapToFile(context, newBitmap);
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

            handler.postDelayed(() -> {
                completedIterations.getAndIncrement();
                processingTextView.setText(context.getString(R.string.scanning_position_ance));

                double[] box = boundingBoxes.get(index);

                float predictionLeft = (float) box[0];
                float predictionTop = (float) box[1];
                float predictionRight = (float) box[2];
                float predictionBottom = (float) box[3];

                float viewWidth = originalBitmap.getWidth();
                float viewHeight = originalBitmap.getHeight();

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


    public static void rotateImageView(ImageView imageView, int camera_now) {
        float currentRotation = imageView.getRotation();

        boolean isHorizontal = currentRotation != 0;

        float targetAngle = isHorizontal ? 0 : camera_now == 0 ? 90 : -90;

        imageView.setRotation(targetAngle);
    }

    private static void saveBitmapToFile(Context context, Bitmap bitmap) {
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
