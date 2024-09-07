package vn.sun.studio.face.diagnose;

import static android.content.ContentValues.TAG;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.mlkit.vision.common.InputImage;

import vn.sun.studio.face.diagnose.library.ImagePicker;
import vn.sun.studio.face.diagnose.library.MLKit;
import vn.sun.studio.face.diagnose.library.ViewHelper;

public class AppDiagnose extends AppCompatActivity  {
    private InterstitialAd mInterstitialAd;

    private RelativeLayout loadingScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_diagnose);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

         loadingScreen = findViewById(R.id.loading_screen);

        // Dia
        Button captureButton = findViewById(R.id.captureButton);
        captureButton.setOnClickListener(v -> moveToCapturePicture());

        Button galleryButton = findViewById(R.id.galleryButton);
        galleryButton.setOnClickListener(v -> selectImageFromGallery());

        MobileAds.initialize(this, initializationStatus -> {
        });

        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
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

        TextView txtGuide = findViewById(R.id.txtGuide);
        txtGuide.setText(R.string.text_guilde_diagnose);


    }

    private ImagePicker imagePicker;

    ProgressDialog dialog = null;


    private void showToastOnUIThread(final String message) {
        runOnUiThread(() -> Toast.makeText(AppDiagnose.this, message, Toast.LENGTH_SHORT).show());
    }

    private void startPredict(String uploadFilePath) {
        Intent intent = new Intent(AppDiagnose.this, AppPredict.class);
        intent.putExtra("uploadFilePath", uploadFilePath);
        intent.putExtra("camera_now", -1);
        intent.putExtra("source", 1);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        startActivity(intent, options.toBundle());
    }

    private void selectImageFromGallery() {
        imagePicker = new ImagePicker(this, imageFile -> {
          try {
              InputImage image = InputImage.fromFilePath(AppDiagnose.this, Uri.fromFile(imageFile));
              MLKit mlKit = new MLKit(AppDiagnose.this, dialog);
              Runnable callPassCheck = () -> {
                  loadingScreen.setVisibility(View.VISIBLE);
                  startPredict(imageFile.getAbsolutePath());
                  Log.i("ImagePickerPass", "Pass checked");
              };
              mlKit.runActionCheckFace(image, callPassCheck);
          }  catch (Exception e) {
              loadingScreen.setVisibility(View.GONE);
              showToastOnUIThread(getString(R.string.selectImageNotAllow));
              Log.i("ImagePickerPass", "Not Pass");
          }
        });

        // Mở hộp thoại chọn ảnh từ thư viện
        imagePicker.pickImageFromGallery();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Xử lý kết quả trả về từ hộp thoại chọn ảnh
        imagePicker.handleActivityResult(requestCode, resultCode, data);
    }

    private void moveToCapturePicture() {
        loadingScreen.setVisibility(View.VISIBLE);
        Intent intent = new Intent(getApplicationContext(),  AppTakeCapture.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        startActivity(intent, options.toBundle());
        loadingScreen.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(getApplicationContext(), AppHome.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        startActivity(intent, options.toBundle());
    }
}
