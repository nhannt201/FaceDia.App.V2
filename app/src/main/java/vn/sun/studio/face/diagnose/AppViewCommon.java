package vn.sun.studio.face.diagnose;

import static android.content.ContentValues.TAG;
import static vn.sun.studio.face.diagnose.library.ViewHelper.rotateBitmap;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import org.json.JSONException;

import java.io.File;
import java.util.Objects;

import vn.sun.studio.face.diagnose.library.HistoryManager;
import vn.sun.studio.face.diagnose.library.HistoryObject;
import vn.sun.studio.face.diagnose.library.ResultCheckHelper;
import vn.sun.studio.face.diagnose.library.ResultDetailsHelper;
import vn.sun.studio.face.diagnose.library.ViewHelper;

public class AppViewCommon extends AppCompatActivity {
    Button btnMunCamBaNhon;
    Button btnMunDauDen;
    Button btnMunDauTrang;
    Button btnMunDinhRauDauDinh;
    Button btnMunMu;
    Button btnMunNotNangMunBoc;
    Button btnMunThit;
    Button btnMunTrungCa;

    private InterstitialAd mInterstitialAd;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_commons_ance);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        AdView mAdView2 = findViewById(R.id.adView2);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView2.loadAd(adRequest);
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

        ImageView imgFaceView = findViewById(R.id.imageDia);
        TextView diaContent = findViewById(R.id.diaContent);
        TextView commonDetails = findViewById(R.id.commonDetails);
        TextView extraDetails = findViewById(R.id.extraDetails);

        TextView toolbarTextView = findViewById(R.id.toolbarTextView);
        toolbarTextView.setText(getString(R.string.app_name) + " - " + getString(R.string.title_view_common));

        btnMunCamBaNhon = findViewById(R.id.btnMunCamBaNhon);
        btnMunCamBaNhon.setOnClickListener(v -> moveToDetails(0));

        btnMunDauDen = findViewById(R.id.btnMunDauDen);
        btnMunDauDen.setOnClickListener(v -> moveToDetails(1));

        btnMunDauTrang = findViewById(R.id.btnMunDauTrang);
        btnMunDauTrang.setOnClickListener(v -> moveToDetails(2));

        btnMunDinhRauDauDinh = findViewById(R.id.btnMunDinhRauDauDinh);
        btnMunDinhRauDauDinh.setOnClickListener(v -> moveToDetails(3));

        btnMunMu = findViewById(R.id.btnMunMu);
        btnMunMu.setOnClickListener(v -> moveToDetails(4));

        btnMunNotNangMunBoc = findViewById(R.id.btnMunNotNangMunBoc);
        btnMunNotNangMunBoc.setOnClickListener(v -> moveToDetails(5));

        btnMunThit = findViewById(R.id.btnMunThit);
        btnMunThit.setOnClickListener(v -> moveToDetails(6));

        btnMunTrungCa = findViewById(R.id.btnMunTrungCa);
        btnMunTrungCa.setOnClickListener(v -> moveToDetails(7));

        CardView anceButonList = findViewById(R.id.anceButonList);
        CardView anceExtend = findViewById(R.id.anceExtend);
        CardView anceCommon = findViewById(R.id.anceCommon);

        MobileAds.initialize(this, initializationStatus -> {
        });

        AdView mAdView = findViewById(R.id.adMobView);

        ImageView shareButton = findViewById(R.id.shareIcon);
        shareButton.setOnClickListener(v -> ViewHelper.shareLink(this));

        Bundle bundle = getIntent().getExtras();
        String json_result = bundle.getString("results");
        String json_result_acne = bundle.getString("results_check");
        int source = bundle.getInt("source");
        int camera_now = bundle.getInt("camera_now");
        String source_path = bundle.getString("source_path");
        boolean isHistory = bundle.getBoolean("isHistory");
        boolean hasAnce = bundle.getBoolean("hasAnce");

        File imgFaceFile = new File(Objects.requireNonNull(getExternalFilesDir(null)).getAbsolutePath() + "/cache/face.jpg");
        String selectImagePath = isHistory ? source_path : imgFaceFile.getAbsolutePath();
        if(!isHistory) {
            HistoryObject historyObject = new HistoryObject();
            historyObject.setResults(json_result);
            historyObject.setResultsCheck(json_result_acne);
            historyObject.setSource(source);
            historyObject.setImagePath(selectImagePath);
            historyObject.setCameraRotated(camera_now);
            historyObject.setHasAnce(hasAnce);

            HistoryManager.saveJsonToHistory(this, historyObject);
        }


            Bitmap imgFaceBitmap = BitmapFactory.decodeFile(selectImagePath);
            if (source == 1 && source_path != null) {
                imgFaceView.setImageBitmap(imgFaceBitmap);
            } else {
                Bitmap rotatedBitmap = rotateBitmap(imgFaceBitmap, camera_now == 0 ? 90 : -90);
                imgFaceView.setImageBitmap(rotatedBitmap);
            }





        try {
            ResultCheckHelper resultCheckHelper = new ResultCheckHelper(this, json_result_acne);
            //  if (!resultCheckHelper.hasAnce() && !hasAnce) { // api cũ check 2 nguồn no ance.
            if (!resultCheckHelper.hasAnce()) {
                diaContent.setText(getString(R.string.noAnce));
                anceButonList.setVisibility(View.INVISIBLE);
                anceExtend.setVisibility(View.INVISIBLE);
                anceCommon.setVisibility(View.INVISIBLE);
                mAdView.setVisibility(View.VISIBLE);
                mAdView.loadAd(adRequest);
                return;
            }

            ResultDetailsHelper detailsHelper = new ResultDetailsHelper(this, json_result);
            detailsHelper.filterResult();

            String diaContentText = resultCheckHelper.getCheckContent().concat(detailsHelper.getDiaContent());
            diaContent.setText(Html.fromHtml(diaContentText));

            commonDetails.setText(Html.fromHtml(detailsHelper.getCommonDia()));

            extraDetails.setText(Html.fromHtml(detailsHelper.getExtraText()));

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }


    private void moveToDetails(int id) {
        ViewHelper.moveToDetails(this, id);
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, AppHome.class);
        startActivity(intent);
    }
}
