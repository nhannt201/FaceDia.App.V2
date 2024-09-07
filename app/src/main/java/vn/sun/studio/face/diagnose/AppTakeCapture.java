package vn.sun.studio.face.diagnose;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.Camera;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.mlkit.vision.common.InputImage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import vn.sun.studio.face.diagnose.animation.MyBounceInterpolator;
import vn.sun.studio.face.diagnose.component.cameraCustom;
import vn.sun.studio.face.diagnose.library.Device;
import vn.sun.studio.face.diagnose.library.MLKit;
import vn.sun.studio.face.diagnose.library.Network;

public class AppTakeCapture extends AppCompatActivity {
    Camera camera;
    FrameLayout frameLayout;
    cameraCustom showCamera;
    ImageView imageView;
    ProgressDialog dialog = null;
    Button btnCapure;
    Button btnRotate;
    int camera_now = 1;
    TextView notify;
    public static final int CAMERA_FACING_FRONT = 1;
    public static final int CAMERA_FACING_BACK = 0;
    private InterstitialAd mInterstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_take_capture);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        frameLayout = findViewById(R.id.frameLayout);
        imageView = findViewById(R.id.face_front);

        btnCapure = findViewById(R.id.takepicture);
        btnCapure.setOnClickListener(v ->  takeCapture());

        btnRotate = findViewById(R.id.btnRotate);
        btnRotate.setOnClickListener(v -> xoayCamera());

        notify = findViewById(R.id.guide_taken);

        //Khoi tao camera
        InitializationCamera(this);

        //Hieu ung button
        final Animation myAnim = AnimationUtils.loadAnimation(this, R.anim.bounce);
        MyBounceInterpolator interpolator = new MyBounceInterpolator(0.2, 20);
        myAnim.setInterpolator(interpolator);
        btnCapure.startAnimation(myAnim);

        // Start Google Admob
        MobileAds.initialize(this, initializationStatus -> {});
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this,"ca-app-pub-9135456019257946/1810948144", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        Log.i(TAG, "onAdLoaded");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.d(TAG, loadAdError.toString());
                        mInterstitialAd = null;
                    }
                });

    }

    public void callBackCamera() {
        releaseCameraAndPreview();
        try {
            new Handler(Looper.getMainLooper()).post(() -> {
                InputStream inputStream = getResources().openRawResource(R.raw.yourface);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                imageView.setImageBitmap(bitmap);

                camera_now = 0;
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT); //sau nay them check camera sau!
                showCamera = new cameraCustom(AppTakeCapture.this, camera, CAMERA_FACING_FRONT);
                frameLayout.setVisibility(View.VISIBLE);
                frameLayout.addView(showCamera);
            });

        } catch (Exception e) {
            if(e.getMessage() != null) {
                Log.e("loi chon anh2", e.getMessage());
            }
            runOnUiThread(() -> Toast.makeText(AppTakeCapture.this, getString(R.string.failloadcamera), Toast.LENGTH_SHORT).show());
        }
    }

    public void xoayCamera() {
        try {
            camera.stopPreview();
            camera.release();
            if (camera_now == 1) {
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_BACK);
                showCamera = new cameraCustom(this, camera, CAMERA_FACING_BACK);
                camera_now = 0;
            } else {
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT);
                showCamera = new cameraCustom(this, camera, CAMERA_FACING_FRONT);
                camera_now = 1;
            }
            frameLayout.addView(showCamera);

        } catch (NullPointerException e) {
            Log.e("NullPointerException", "Lỗi xoay camera - NullPointerException; ", e);
            runOnUiThread(() -> Toast.makeText(AppTakeCapture.this, getString(R.string.lb_err_xoaycamera),
                    Toast.LENGTH_LONG).show());
        } catch (Exception e) {
            Log.e("Exception", "ErrorXoayCamera; ", e);
            runOnUiThread(() -> Toast.makeText(AppTakeCapture.this, getString(R.string.lb_err_xoaycamera),
                    Toast.LENGTH_LONG).show());
        }

    }

    Camera.PictureCallback mPictureCallBack = new Camera.PictureCallback() {
        @Override
        public void onPictureTaken(byte[] data, Camera camera) {
            File pic_file = getOutputTempFile();
            if (pic_file != null) {
                try {
                    FileOutputStream fos = new FileOutputStream(pic_file);
                    fos.write(data);
                    fos.close();

                    // prepare check and upload
                    try {
                        File filept = new File(Objects.requireNonNull(getExternalFilesDir(null)).getAbsolutePath() + "/temp/face.jpg");
                        imageView.setVisibility(View.INVISIBLE);
                        camera.stopPreview();

                        InputImage image = InputImage.fromFilePath(AppTakeCapture.this, Uri.fromFile(filept));
                        alreadyDetectFace(image);

                    } catch (IOException e) {
                        e.printStackTrace();
                    }


                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private File getOutputTempFile() {
            String state = Environment.getExternalStorageState();
            if (!state.equals(Environment.MEDIA_MOUNTED)) {
                return null;
            } else {
                File folder_sv = new File(Objects.requireNonNull(getExternalFilesDir(null)).getAbsolutePath() + "/temp"); //+ File.separator
                if (!folder_sv.exists()) {
                    folder_sv.mkdirs();
                }
                return new File(folder_sv, "face.jpg");
            }
        }

    };

    public void takeCapture() {
        if (camera != null) {
            Network network = new Network();
            if (network.isNetworkAvailable(this)) {
                try {
                    if (notify.getText().toString().contains(getString(R.string.wait_dia))) {
                        Log.e("ClickTakeCamera", getString(R.string.wait_dia));
                    } else {
                        camera.takePicture(null, null, mPictureCallBack);
                    }
                } catch (Exception e) {
                    callBackCamera();
                }

            } else {
                Toast.makeText(AppTakeCapture.this, getString(R.string.lb_need_Intenet),
                        Toast.LENGTH_LONG).show();
            }

        }
    }

    @SuppressLint("ResourceType")
    private void alreadyDetectFace(InputImage image) {
        Runnable callBackCameraRunnable = this::callBackCamera;
        MLKit mlKit = new MLKit(this, dialog, imageView, notify, callBackCameraRunnable);

        File tempImage = new File(Objects.requireNonNull(getExternalFilesDir(null)).getAbsolutePath() + "/temp/face.jpg");
        String uploadFilePath = tempImage.getAbsolutePath();
        Runnable callPassCheck = () -> startPredict(uploadFilePath);

        Runnable callStopDialog = () -> dismissWithCheck(dialog);
        mlKit.runActionCheckFace(image, callStopDialog, callPassCheck);
    }

    private void startPredict(String uploadFilePath) {
        Intent intent = new Intent(AppTakeCapture.this, AppPredict.class);
        intent.putExtra("uploadFilePath", uploadFilePath);
        intent.putExtra("camera_now", camera_now);
        intent.putExtra("source", 0);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        startActivity(intent, options.toBundle());
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            InitializationCamera(this);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
       Intent intent = new Intent(AppTakeCapture.this, AppHome.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
       startActivity(intent, options.toBundle());
    }

    @Override
    protected void onStop() {
        super.onStop();
        releaseCameraAndPreview();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseCameraAndPreview();
    }

    private void releaseCameraAndPreview() {
        try {
            if (camera != null) {
                camera.stopPreview();
                camera.release();
                camera = null;
            }
        } catch (Exception ignored) {
            camera = null;
        }
    }

    public void dismissWithCheck(Dialog dialog) {
        if (dialog != null) {
            if (dialog.isShowing()) {

                //get the Context object that was used to great the dialog
                Context context = ((ContextWrapper) dialog.getContext()).getBaseContext();

                // if the Context used here was an activity AND it hasn't been finished or destroyed
                // then dismiss it
                if (context instanceof Activity) {

                    // Api >=17
                    if (!((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        dismissWithTryCatch(dialog);
                    }
                } else
                    // if the Context used wasn't an Activity, then dismiss it too
                    dismissWithTryCatch(dialog);
            }
            dialog = null;
        }
    }

    public void dismissWithTryCatch(Dialog dialog) {
        try {
            dialog.dismiss();
        } catch (final Exception e) {
            // Do nothing.
        } finally {
            dialog = null;
        }
    }

    public void InitializationCamera(Context context) {
        //Check co camera hay khong
        boolean backCameraId = false;
        boolean frontCameraId = false;

        if (Device.hasCamera(context)) { //Neu co camere va khong chon thu vien
            CameraManager manager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
            try {
                for (String cameraId : manager.getCameraIdList()) {
                    CameraCharacteristics cameraCharacteristics = manager.getCameraCharacteristics(cameraId);
                    Integer facing = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                    if (facing == CameraMetadata.LENS_FACING_BACK)
                        backCameraId = true; //co camera sau
                    if (facing == CameraMetadata.LENS_FACING_FRONT)
                        frontCameraId = true; //co camera truoc
                    // break; //ngung vong lap
                }
            } catch (CameraAccessException e) {
                e.printStackTrace();
            }
            try {
                if ((frontCameraId) && (backCameraId)) { //co ca 2 camera
                    camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT); //sau nay them check camera sau!
                    showCamera = new cameraCustom(context, camera, CAMERA_FACING_FRONT);
                }
                if (!(backCameraId) && (frontCameraId)) { //chi co camera truoc
                    camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT); //sau nay them check camera sau!
                    showCamera = new cameraCustom(context, camera, CAMERA_FACING_FRONT);
                    btnRotate.setVisibility(View.INVISIBLE);
                }
                if (!(frontCameraId) && (backCameraId)) { //chi co camera sau
                    camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_BACK); //sau nay them check camera sau!
                    showCamera = new cameraCustom(context, camera, CAMERA_FACING_BACK);
                    btnRotate.setVisibility(View.INVISIBLE);
                }

                frameLayout.addView(showCamera);

            } catch (Exception e) {
                Toast.makeText(context, context.getString(R.string.failloadcamera), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }

        } else {
            //Neu khong co camera
            Toast.makeText(context, context.getString(R.string.nocamera), Toast.LENGTH_SHORT).show();
            btnRotate.setVisibility(View.INVISIBLE);
            btnCapure.setVisibility(View.INVISIBLE);
        }
    }

}