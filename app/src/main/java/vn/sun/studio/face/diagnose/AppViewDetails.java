package vn.sun.studio.face.diagnose;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class AppViewDetails extends AppCompatActivity {

    ImageView anceImage;
    TextView anceName;
    TextView causeDetails;
    TextView solutionDetails;

    TextView toolbarTitle;

    private InterstitialAd mInterstitialAd;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_details_ance);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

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

        causeDetails = findViewById(R.id.causeDetails);
        solutionDetails = findViewById(R.id.solutionDetails);

        toolbarTitle = findViewById(R.id.toolbarTitle);

        anceImage = findViewById(R.id.anceImage);
        anceName = findViewById(R.id.anceName);

        Bundle bundle = getIntent().getExtras();
        int id = bundle.getInt("id");
        mappingParams(id);

        ImageView shareButton = findViewById(R.id.shareIcon);
        shareButton.setOnClickListener(v -> shareLink());

    }

    private void shareLink() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "https://play.google.com/store/apps/details?id=vn.sun.studio.face.diagnose");

        startActivity(Intent.createChooser(shareIntent, getString(R.string.shareLinkText)));
    }
    private void mappingParams(int id) {
        switch (id) {
            case 0:
                toolbarTitle.setText(getText(R.string.muncam_banhon));
                anceName.setText(getText(R.string.muncam_banhon));
                anceImage.setImageResource(R.drawable.muncam);
                causeDetails.setText(getText(R.string.cause_muncam_banhon));
                solutionDetails.setText(getText(R.string.solution_muncam_banhon));
                break;
            case 1:
                toolbarTitle.setText(getText(R.string.mundauden));
                anceName.setText(getText(R.string.mundauden));
                anceImage.setImageResource(R.drawable.dauden);
                causeDetails.setText(getText(R.string.cause_mundauden));
                solutionDetails.setText(getText(R.string.solution_mundauden));
                break;
            case 2:
                toolbarTitle.setText(getText(R.string.mundautrang));
                anceName.setText(getText(R.string.mundautrang));
                anceImage.setImageResource(R.drawable.dautrang);
                causeDetails.setText(getText(R.string.cause_mundautrang));
                solutionDetails.setText(getText(R.string.solution_mundautrang));
                break;
            case 3:
                toolbarTitle.setText(getText(R.string.mundinhrau));
                anceName.setText(getText(R.string.mundinhrau));
                anceImage.setImageResource(R.drawable.dinhrau);
                causeDetails.setText(getText(R.string.cause_mundaudinh));
                solutionDetails.setText(getText(R.string.solution_mundaudinh));
                break;
            case 4:
                toolbarTitle.setText(getText(R.string.munmu));
                anceName.setText(getText(R.string.munmu));
                anceImage.setImageResource(R.drawable.munmu);
                causeDetails.setText(getText(R.string.cause_munmu));
                solutionDetails.setText(getText(R.string.solution_munmu));
                break;
            case 5:
                toolbarTitle.setText(getText(R.string.munnotnang));
                anceName.setText(getText(R.string.munnotnang));
                anceImage.setImageResource(R.drawable.munboc);
                causeDetails.setText(getText(R.string.cause_munnotnang_munboc));
                solutionDetails.setText(getText(R.string.solution_munnotnang_munboc));
                break;
            case 6:
                toolbarTitle.setText(getText(R.string.munthit));
                anceName.setText(getText(R.string.munthit));
                anceImage.setImageResource(R.drawable.munthit);
                causeDetails.setText(getText(R.string.cause_munthit));
                solutionDetails.setText(getText(R.string.solution_munthit));
                break;
            case 7:
                toolbarTitle.setText(getText(R.string.muntrungca));
                anceName.setText(getText(R.string.muntrungca));
                anceImage.setImageResource(R.drawable.trungca);
                causeDetails.setText(getText(R.string.cause_muntrungca));
                solutionDetails.setText(getText(R.string.solution_muntrungca));
                break;

        }
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        getOnBackPressedDispatcher().onBackPressed();
    }
}
