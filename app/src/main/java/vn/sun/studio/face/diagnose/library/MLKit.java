package vn.sun.studio.face.diagnose.library;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.common.MlKitException;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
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

    public MLKit(Context currentContext, ProgressDialog dialog, ImageView imageView, TextView notify, Runnable callBackCamera) {
        this.dialog = dialog;
        this.currentContext = currentContext;
        this.imageView = imageView;
        this.notify = notify;
        this.callBackCamera = callBackCamera;
    }

    public MLKit(Context currentContext, ProgressDialog dialog) {
        this.dialog = dialog;
        this.currentContext = currentContext;
    }

    public void runActionCheckFace(InputImage image, Runnable callStopDialog, Runnable callPassCheck) {
        // Uncomment if you want to check brightness
        // boolean isValidateBrightness = checkBrightness(image, callStopDialog);
        // if(isValidateBrightness) {
        //     detectFaces(image, callStopDialog, callPassCheck);
        // }
        detectFaces(image, callStopDialog, callPassCheck);
    }

    public void runActionCheckFace(InputImage image, Runnable callPassCheck) {
        // Uncomment if you want to check brightness
        // boolean isValidateBrightness = checkBrightness(image);
        // if(isValidateBrightness) {
        //     detectFaces(image, callPassCheck);
        // }
        detectFaces(image, callPassCheck);
    }

    private void detectFaces(InputImage image, Runnable callStopDialog, Runnable callPassCheck) {
        // Tùy chỉnh FaceDetectorOptions để cải thiện độ chính xác nếu cần
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE) // Sử dụng chế độ chính xác hơn
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .build();

        FaceDetector faceDetector = FaceDetection.getClient(options);

        // Xử lý hình ảnh
        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    if (faces.size() > 0) {
                        // Kiểm tra từng khuôn mặt được phát hiện
                        boolean isValidFace = false;
                        for (Face face : faces) {
                            Rect bounds = face.getBoundingBox();

                            // Tính diện tích của khuôn mặt và diện tích tổng của ảnh
                            float faceArea = bounds.width() * bounds.height();
                            float imageArea = image.getWidth() * image.getHeight();
                            float faceAreaRatio = faceArea / imageArea;

                            // Tính vị trí trung tâm của khuôn mặt
                            float faceCenterX = bounds.exactCenterX();
                            float faceCenterY = bounds.exactCenterY();
                            float imageCenterX = image.getWidth() / 2f;
                            float imageCenterY = image.getHeight() / 2f;

                            // Định nghĩa ngưỡng cho tỷ lệ diện tích và vị trí
                            float MIN_FACE_AREA_RATIO = 0.15f; // ít nhất 15% diện tích ảnh
                            float MAX_CENTER_OFFSET = 0.2f; // không quá 20% độ lệch từ trung tâm

                            // Kiểm tra tỷ lệ diện tích
                            boolean isLargeEnough = faceAreaRatio >= MIN_FACE_AREA_RATIO;

                            // Kiểm tra vị trí trung tâm
                            boolean isCentered = Math.abs(faceCenterX - imageCenterX) / imageCenterX <= MAX_CENTER_OFFSET &&
                                    Math.abs(faceCenterY - imageCenterY) / imageCenterY <= MAX_CENTER_OFFSET;

                            if (isLargeEnough && isCentered) {
                                isValidFace = true;
                                break; // Nếu tìm thấy một khuôn mặt hợp lệ, không cần kiểm tra thêm
                            }
                        }

                        if (isValidFace) {
                            // Khuôn mặt hợp lệ được phát hiện
                            Log.d("FaceDetection", "Valid face detected!");
                            callPassCheck.run();
                        } else {
                            // Khuôn mặt không hợp lệ (quá nhỏ hoặc không ở trung tâm)
                            Log.d("FaceDetection", "No valid face detected");
                            Toast.makeText(currentContext, R.string.no_face_near_camera,
                                    Toast.LENGTH_SHORT).show();
                            callStopDialog.run();
                            if (notify != null) notify.setText(R.string.no_face_near_camera);
                            if (imageView != null) imageView.setVisibility(View.VISIBLE);
                            callBackCamera.run();
                        }
                    } else {
                        // Không có khuôn mặt nào được phát hiện
                        Log.d("FaceDetection", "No face detected");
                        Toast.makeText(currentContext, R.string.no_face,
                                Toast.LENGTH_SHORT).show();
                        callStopDialog.run();
                        if (notify != null) notify.setText(R.string.no_face);
                        if (imageView != null) imageView.setVisibility(View.VISIBLE);
                        callBackCamera.run();
                    }
                })
                .addOnFailureListener(e -> {
                    // Xử lý ngoại lệ
                    if (e instanceof MlKitException) {
                        Log.e("FaceDetection", "ML Kit exception: " + e.getLocalizedMessage());
                    } else {
                        Log.e("FaceDetection", "Other exception: " + e.getLocalizedMessage());
                    }
                    // Hiển thị thông báo lỗi
                    Toast.makeText(currentContext, currentContext.getString(R.string.cannotcheckface), Toast.LENGTH_LONG).show();
                    // Tiếp tục mà không kiểm tra khuôn mặt
                    callPassCheck.run();
                });
    }

    private void detectFaces(InputImage image, Runnable callPassCheck) {
        // Tùy chỉnh FaceDetectorOptions để cải thiện độ chính xác nếu cần
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE) // Sử dụng chế độ chính xác hơn
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .build();

        FaceDetector faceDetector = FaceDetection.getClient(options);

        // Xử lý hình ảnh
        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    if (faces.size() > 0) {
                        // Kiểm tra từng khuôn mặt được phát hiện
                        boolean isValidFace = false;
                        for (Face face : faces) {
                            Rect bounds = face.getBoundingBox();

                            // Tính diện tích của khuôn mặt và diện tích tổng của ảnh
                            float faceArea = bounds.width() * bounds.height();
                            float imageArea = image.getWidth() * image.getHeight();
                            float faceAreaRatio = faceArea / imageArea;

                            // Tính vị trí trung tâm của khuôn mặt
                            float faceCenterX = bounds.exactCenterX();
                            float faceCenterY = bounds.exactCenterY();
                            float imageCenterX = image.getWidth() / 2f;
                            float imageCenterY = image.getHeight() / 2f;

                            // Định nghĩa ngưỡng cho tỷ lệ diện tích và vị trí
                            float MIN_FACE_AREA_RATIO = 0.15f; // ít nhất 15% diện tích ảnh
                            float MAX_CENTER_OFFSET = 0.2f; // không quá 20% độ lệch từ trung tâm

                            // Kiểm tra tỷ lệ diện tích
                            boolean isLargeEnough = faceAreaRatio >= MIN_FACE_AREA_RATIO;

                            // Kiểm tra vị trí trung tâm
                            boolean isCentered = Math.abs(faceCenterX - imageCenterX) / imageCenterX <= MAX_CENTER_OFFSET &&
                                    Math.abs(faceCenterY - imageCenterY) / imageCenterY <= MAX_CENTER_OFFSET;

                            if (isLargeEnough && isCentered) {
                                isValidFace = true;
                                break; // Nếu tìm thấy một khuôn mặt hợp lệ, không cần kiểm tra thêm
                            }
                        }

                        if (isValidFace) {
                            // Khuôn mặt hợp lệ được phát hiện
                            Log.d("FaceDetection", "Valid face detected!");
                            callPassCheck.run();
                        } else {
                            // Khuôn mặt không hợp lệ (quá nhỏ hoặc không ở trung tâm)
                            Log.d("FaceDetection", "No valid face detected");
                            Toast.makeText(currentContext, R.string.no_face_near_camera,
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Không có khuôn mặt nào được phát hiện
                        Log.d("FaceDetection", "No face detected");
                        Toast.makeText(currentContext, R.string.no_face,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    // Xử lý ngoại lệ
                    if (e instanceof MlKitException) {
                        Log.e("FaceDetection", "ML Kit exception: " + e.getLocalizedMessage());
                    } else {
                        Log.e("FaceDetection", "Other exception: " + e.getLocalizedMessage());
                    }
                    // Hiển thị thông báo lỗi
                    Toast.makeText(currentContext, currentContext.getString(R.string.cannotcheckface), Toast.LENGTH_LONG).show();
                    // Tiếp tục mà không kiểm tra khuôn mặt
                    callPassCheck.run();
                });
    }
}
