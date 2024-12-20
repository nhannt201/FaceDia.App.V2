package vn.sun.studio.face.diagnose.library;

import android.app.ProgressDialog;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.common.MlKitException;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import vn.sun.studio.face.diagnose.R;

public class MLKit extends AppCompatActivity {
    ProgressDialog dialog = null;
    Context currentContext;
    ImageView imageView = null;

    Runnable callBackCamera;

    TextView notify = null;

    public MLKit( Context currentContext, ProgressDialog dialog, ImageView imageView, TextView notify, Runnable callBackCamera) {
        this.dialog = dialog;
        this.currentContext = currentContext;
        this.imageView= imageView;
        this.notify = notify;
        this.callBackCamera = callBackCamera;
    }

    public MLKit( Context currentContext, ProgressDialog dialog) {
        this.dialog = dialog;
        this.currentContext = currentContext;
    }

    public void runActionCheckFace(InputImage image, Runnable callStopDialog, Runnable callPassCheck) {
//       boolean isValidateBrightness = checkBrightness(image, callStopDialog);
//       if(isValidateBrightness) {
//           detectFaces(image, callStopDialog, callPassCheck);
//       }
        detectFaces(image, callStopDialog, callPassCheck);
    };

    public void runActionCheckFace(InputImage image, Runnable callPassCheck) {
//        boolean isValidateBrightness = checkBrightness(image);
//        if(isValidateBrightness) {
//            detectFaces(image, callPassCheck);
//        }
        detectFaces(image, callPassCheck);
    };


//    @SuppressLint("ResourceType")
//    private boolean checkBrightness(InputImage image, Runnable callStopDialog) {
//        Bitmap getBitmap = image.getBitmapInternal();
//        int rgbBrightness = Feature.calculateBrightness(getBitmap);
//        Log.i("Brightness Image:", String.valueOf(rgbBrightness));
//        // Khong du sang.
//        if (rgbBrightness < 20) {
//            Toast.makeText(currentContext, R.string.msg_image_not_brightness,
//                    Toast.LENGTH_SHORT).show();
//            callStopDialog.run();
//            if(notify != null) notify.setText(R.string.lb_image_not_brightness);
//            if(imageView != null)  imageView.setVisibility(View.VISIBLE);
//            callBackCamera.run();
//            return false;
//
//        } else if (rgbBrightness > 230) {
//            Toast.makeText(currentContext, R.string.msg_image_brightness,
//                    Toast.LENGTH_SHORT).show();
//            callStopDialog.run();
//            if(notify != null)  notify.setText(R.string.lb_image_brightness);
//            if(imageView != null)   imageView.setVisibility(View.VISIBLE);
//            callBackCamera.run();
//            return false;
//        }
//        return  true;
//    }
//
//    @SuppressLint("ResourceType")
//    private boolean checkBrightness(InputImage image) {
//        Bitmap getBitmap = image.getBitmapInternal();
//        int rgbBrightness = Feature.calculateBrightness(getBitmap);
//        Log.i("Brightness Image:", String.valueOf(rgbBrightness));
//        // Khong du sang.
//        if (rgbBrightness < 20) {
//            Toast.makeText(currentContext, R.string.msg_image_not_brightness,
//                    Toast.LENGTH_SHORT).show();
//            return false;
//
//        } else if (rgbBrightness > 230) {
//            Toast.makeText(currentContext, R.string.msg_image_brightness,
//                    Toast.LENGTH_SHORT).show();
//            return false;
//        }
//        return  true;
//    }


    private void detectFaces(InputImage image, Runnable callStopDialog, Runnable callPassCheck) {
        // Create a face detector with option
                FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                        .build();

        FaceDetector faceDetector = FaceDetection.getClient(options);

        // Process the image
        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    // Task completed successfully
                    if (faces.size() > 0) {
                        // Face detected
                        Log.d("FaceDetection", "Face detected!");
                        callPassCheck.run();
                    } else {
                        // No face detected
                        Log.d("FaceDetection", "No face detected");
                        Toast.makeText(currentContext, R.string.no_face,
                                Toast.LENGTH_SHORT).show();
                        callStopDialog.run();
                        notify.setText(R.string.no_face);
                        imageView.setVisibility(View.VISIBLE);
                        callBackCamera.run();

                    }
                })
                .addOnFailureListener(e -> {
                    // Task failed with an exception
                    if (e instanceof MlKitException) {
                        Log.e("FaceDetection", "ML Kit exception: " + e.getLocalizedMessage());
                    } else {
                        Log.e("FaceDetection", "Other exception: " + e.getLocalizedMessage());
                    }
                    // Continue next steps:
                    // Cannot check face
                    Toast.makeText(currentContext, getString(R.string.cannotcheckface), Toast.LENGTH_LONG).show();
                    // Continue without check face
                    callPassCheck.run();
                });
    }

    private void detectFaces(InputImage image, Runnable callPassCheck) {
        // Create a face detector with option
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .build();

        FaceDetector faceDetector = FaceDetection.getClient(options);

        // Process the image
        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    // Task completed successfully
                    if (faces.size() > 0) {
                        // Face detected
                        Log.d("FaceDetection", "Face detected!");
                        callPassCheck.run();
                    } else {
                        // No face detected
                        Log.d("FaceDetection", "No face detected");
                        Toast.makeText(currentContext, R.string.no_face,
                                Toast.LENGTH_SHORT).show();

                    }
                })
                .addOnFailureListener(e -> {
                    // Task failed with an exception
                    if (e instanceof MlKitException) {
                        Log.e("FaceDetection", "ML Kit exception: " + e.getLocalizedMessage());
                    } else {
                        Log.e("FaceDetection", "Other exception: " + e.getLocalizedMessage());
                    }
                    // Continue next steps:
                    // Cannot check face
                    Toast.makeText(currentContext, getString(R.string.cannotcheckface), Toast.LENGTH_LONG).show();
                    // Continue without check face
                    callPassCheck.run();
                });
    }

}
