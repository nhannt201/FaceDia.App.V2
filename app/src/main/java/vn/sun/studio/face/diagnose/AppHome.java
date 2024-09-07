package vn.sun.studio.face.diagnose;

import static android.content.ContentValues.TAG;
import static vn.sun.studio.face.diagnose.library.ViewHelper.shareLink;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import vn.sun.studio.face.diagnose.component.CardAdapter;
import vn.sun.studio.face.diagnose.library.HistoryManager;
import vn.sun.studio.face.diagnose.library.HistoryObject;
import vn.sun.studio.face.diagnose.library.ViewHelper;

public class AppHome extends AppCompatActivity  {
    public ActionBarDrawerToggle actionBarDrawerToggle;
    private RecyclerView recyclerView;
    private CardAdapter adapter;

    TextView txtClearAll;

    TextView txtNoRecentHistory;

    ImageView arrowLeft;

    ImageView arrowRight;

    private InterstitialAd mInterstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_home);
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

        ImageView shareButton = findViewById(R.id.shareIcon);
        shareButton.setOnClickListener(v -> shareLink(this));

        recyclerView = findViewById(R.id.recyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);

        arrowLeft = findViewById(R.id.arrowLeft);
        arrowLeft.setOnClickListener(v -> {
            int firstVisibleItemPosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            if (firstVisibleItemPosition > 0) {
                recyclerView.smoothScrollToPosition(firstVisibleItemPosition - 1);
            }
        });


        arrowRight = findViewById(R.id.arrowRight);
        arrowRight.setOnClickListener(v -> {
            int lastVisibleItemPosition = layoutManager.findLastCompletelyVisibleItemPosition();
            if (lastVisibleItemPosition < adapter.getItemCount() - 1) {
                recyclerView.smoothScrollToPosition(lastVisibleItemPosition + 1);
            }
        });

        txtClearAll = findViewById(R.id.txtClearAll);
        txtClearAll.setOnClickListener(v ->  showDeleteConfirmationDialog());

        txtNoRecentHistory = findViewById(R.id.txtNoRecentHistory);

        if(HistoryManager.hasHistoryFiles(this)) {
            List<HistoryObject> cardItemList = generateCardItems();

            if(cardItemList.size() == 0) {
                arrowLeft.setVisibility(View.INVISIBLE);
                arrowRight.setVisibility(View.INVISIBLE);
                txtNoRecentHistory.setVisibility(View.VISIBLE);
                return;
            }

            adapter = new CardAdapter(this, cardItemList);
            recyclerView.setAdapter(adapter);

            adapter.setOnItemClickListener(this::moveResultActivity);

            recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    int firstVisibleItemPosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                    int lastVisibleItemPosition = layoutManager.findLastCompletelyVisibleItemPosition();

                    if (firstVisibleItemPosition == 0) {
                        arrowLeft.setVisibility(View.INVISIBLE);
                    } else {
                        arrowLeft.setVisibility(View.VISIBLE);
                    }

                    if (lastVisibleItemPosition == layoutManager.getItemCount() - 1) {
                        arrowRight.setVisibility(View.INVISIBLE);
                    } else {
                        arrowRight.setVisibility(View.VISIBLE);
                    }
                }
            });

        } else {
            arrowLeft.setVisibility(View.INVISIBLE);
            arrowRight.setVisibility(View.INVISIBLE);
            txtNoRecentHistory.setVisibility(View.VISIBLE);
        }


        Button btnDiagnose = findViewById(R.id.btnDiagnose);
        btnDiagnose.setOnClickListener(v -> ViewHelper.moveToDiagnose(this));

        // Others
        Button rateButton = findViewById(R.id.rateAppButton);
        rateButton.setOnClickListener(v -> ViewHelper.rateApp(this));

        Button findNearSpaButton = findViewById(R.id.findNearSpaButton);
        findNearSpaButton.setOnClickListener(v -> ViewHelper.findNearSpa(this));

        Button infoAppButton = findViewById(R.id.infoAppButton);
        infoAppButton.setOnClickListener(v -> ViewHelper.moveToAppInfo(this));

    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(R.string.confirmDeleteContent)
                .setTitle(R.string.confirmDeleteTitle);

        builder.setPositiveButton(R.string.confirmButton, (dialog, id) -> {
            HistoryManager.cleanHistory(this);
            Intent intent = new Intent(this,  AppHome.class);
            ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                    this,
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );
            startActivity(intent, options.toBundle());
        });

        builder.setNegativeButton(R.string.cancelButton, (dialog, id) -> {
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void moveResultActivity(HistoryObject historyObject) {
        Intent intent = new Intent(AppHome.this, AppViewCommon.class);
        intent.putExtra("results", historyObject.getResults());
        intent.putExtra("results_check", historyObject.getResultsCheck());
        intent.putExtra("source", historyObject.getSource());
        intent.putExtra("source_path", historyObject.getImagePath());
        intent.putExtra("camera_now", historyObject.getCameraRotated());
        intent.putExtra("isHistory", true);
        intent.putExtra("hasAnce", historyObject.getHasAnce());
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        startActivity(intent, options.toBundle());
    }

    private List<HistoryObject> generateCardItems() {
        List<HistoryObject> cardItems = new ArrayList<>();

        List<HistoryObject> historyObjects = HistoryManager.readAllJsonFromHistory(this);

        if(historyObjects.isEmpty()) return cardItems;

        for (int i = 0; i < historyObjects.size(); i++) {
            HistoryObject object = historyObjects.get(i);
            try {
            String imagePath = object.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                File imgFile = new File(imagePath);
                if (imgFile.exists()) {
                    cardItems.add(object);
                }
            }
            } catch (NullPointerException ignored) {

            }
        }

        if(cardItems.size() > 0) {
            txtClearAll.setVisibility(View.VISIBLE);
        }

        return cardItems;
    }

    private long pressedTime;
    @Override
    public void onBackPressed() {
        if (pressedTime + 2000 > System.currentTimeMillis()) {
            super.onBackPressed();
            finish();
        } else {
            Toast.makeText(getBaseContext(), getString(R.string.lb_back_exit), Toast.LENGTH_SHORT).show();
        }
        pressedTime = System.currentTimeMillis();
    }
}
