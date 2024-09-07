package vn.sun.studio.face.diagnose;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.io.File;
import java.util.Objects;

import vn.sun.studio.face.diagnose.library.PredictHelper;
import vn.sun.studio.face.diagnose.library.Uploader;
import vn.sun.studio.face.diagnose.library.ViewHelper;

public class AppPredict extends AppCompatActivity {
    private InterstitialAd mInterstitialAd;

    TextView processingTextView;

    int camera_now;
    int source;
    String uploadFilePath;

    String staticUploadPath;

    boolean hasAnce = false;

    ImageView imagePredict;

    Button cancelButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_predict);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        Bundle bundle = getIntent().getExtras();
        uploadFilePath = bundle.getString("uploadFilePath");
        camera_now = bundle.getInt("camera_now");
        source = bundle.getInt("source");

        File tempImage = new File(Objects.requireNonNull(getExternalFilesDir(null)).getAbsolutePath() + "/temp/face.jpg");
        staticUploadPath = tempImage.getAbsolutePath();

        processingTextView = findViewById(R.id.processingTextView);

        imagePredict = findViewById(R.id.boundingBoxImageView);
        File imgFaceFile = new File(uploadFilePath);
        if(imgFaceFile.exists()) {
            Bitmap imgFaceBitmap = BitmapFactory.decodeFile(imgFaceFile.getAbsolutePath());
            imagePredict.setImageBitmap(imgFaceBitmap);
        }
        if(camera_now > -1) {
            PredictHelper.rotateImageView(imagePredict, camera_now);
        }
        startUploadAndCheck();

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

        ImageView shareButton = findViewById(R.id.shareIcon);
        shareButton.setOnClickListener(v -> ViewHelper.shareLink(this));

        cancelButton = findViewById(R.id.cancelButton);
        cancelButton.setOnClickListener((v) -> {
            Intent intent = new Intent(AppPredict.this, AppDiagnose.class);
            ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                    this,
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );
            startActivity(intent, options.toBundle());
            finish();
        });

    }

    private void moveResultActivity(String json_result, String json_result_acne) {
        String selectPath = source  == 0 ? staticUploadPath : uploadFilePath;

        Intent intent = new Intent(AppPredict.this, AppViewCommon.class);
        intent.putExtra("results", json_result);
        intent.putExtra("results_check", json_result_acne);
        intent.putExtra("source", source);
        intent.putExtra("source_path", selectPath);
        intent.putExtra("camera_now", camera_now);
        intent.putExtra("hasAnce", hasAnce);
        intent.putExtra("isHistory", false);

        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );

        startActivity(intent, options.toBundle());
    }

    boolean calledAd = false;
    private void callAdMob(String json_result, String json_result_acne) {
        if(calledAd) return;

        if (mInterstitialAd != null) {
            mInterstitialAd.show(AppPredict.this);
            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback(){
                @Override
                public void onAdClicked() {
                    // Called when a click is recorded for an ad.
                    Log.d(TAG, "Ad was clicked.");
                }

                @Override
                public void onAdDismissedFullScreenContent() {
                    moveResultActivity(json_result, json_result_acne);
                    Log.d(TAG, "Ad dismissed fullscreen content.");
                    mInterstitialAd = null;
                }

                @Override
                public void onAdFailedToShowFullScreenContent(AdError adError) {
                    // Called when ad fails to show.
                    Log.e(TAG, "Ad failed to show fullscreen content.");
                    mInterstitialAd = null;
                }

                @Override
                public void onAdImpression() {
                    // Called when an impression is recorded for an ad.
                    Log.d(TAG, "Ad recorded an impression.");
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    // Called when ad is shown.
                    Log.d(TAG, "Ad showed fullscreen content.");
                }
            });
        } else {
            Log.d("TAG", "The interstitial ad wasn't ready yet.");
            moveResultActivity(json_result, json_result_acne);
        }
        calledAd = true;
    }

    private void showToastOnUIThread(final String message) {
        runOnUiThread(() -> Toast.makeText(AppPredict.this, message, Toast.LENGTH_SHORT).show());
    }

    private void startCheckAnce() {
            try {
                processingTextView.setText(getString(R.string.diagnosing_ance));
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        Runnable callStopDialog = () -> {};

        String selectPath = source  == 0 ? staticUploadPath : uploadFilePath;

        Runnable callBackError = () -> {
            showToastOnUIThread(getString(R.string.lb_err_rq));
            Intent intent = new Intent(AppPredict.this, AppDiagnose.class);
            ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                    this,
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );
            startActivity(intent, options.toBundle());
        };

        Runnable callBackNext = () -> {
                runOnUiThread(() -> processingTextView.setText(getString(R.string.shorting_result)));
        };

        Uploader uploader = new Uploader();

        Runnable callBackSuccess = () -> runOnUiThread(() -> callAdMob(uploader.json_result, uploader.json_result_acne));

        new Thread(() -> uploader.uploadFileAzure(selectPath, callBackError, callBackSuccess, callStopDialog, callBackNext)).start();
    }

    private void startUploadAndCheck() {
        processingTextView.setText(getString(R.string.connect_service));

        hasAnce = true;

        startCheckAnce();

        String selectPath = source  == 0 ? staticUploadPath : uploadFilePath;
        Bitmap originalBitmap = BitmapFactory.decodeFile(selectPath);
        PredictHelper.saveBitmapToFile(this, originalBitmap);
    }

//    private void startUploadAndPredict(ImageView imagePredict) {
//            processingTextView.setText(getString(R.string.connect_service));
//
//            Runnable callStopDialog = () -> {};
//
//
//        Runnable callBackError = () -> {
//            startCheckAnce();
//
//            String selectPath = source  == 0 ? staticUploadPath : uploadFilePath;
//            Bitmap originalBitmap = BitmapFactory.decodeFile(selectPath);
//            PredictHelper.saveBitmapToFile(this, originalBitmap);
//        };
//
//
//            Uploader uploader = new Uploader();
//            Runnable callBackSuccess = () -> {
//
//                    Runnable callNextAction = this::startCheckAnce;
//                    runOnUiThread(() -> {
//                        PredictHelper.setImageAndDraw(this, imagePredict, uploader.json_predict, uploadFilePath, processingTextView, callNextAction);
//                        hasAnce = PredictHelper.hasAnce(uploader.json_predict);
//                    });
//
//
//            };
//            new Thread(() -> uploader.uploadPredictAnce(uploadFilePath, callBackError, callBackSuccess, callStopDialog )).start();
//    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(getApplicationContext(), AppDiagnose.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_out_left,
                R.anim.slide_in_right
        );
        startActivity(intent, options.toBundle());
        finish();
    }
}