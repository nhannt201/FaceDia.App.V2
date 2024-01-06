package vn.sun.studio.face.diagnose;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import vn.sun.studio.face.diagnose.library.ViewHelper;

public class AppInformation extends AppCompatActivity  {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_information);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        TextView titleToolbar = findViewById(R.id.toolbarTextView);
        titleToolbar.setText(getString(R.string.toolbarTextView) + " - v" + BuildConfig.VERSION_NAME);

        ImageView shareButton = findViewById(R.id.shareIcon);
        shareButton.setOnClickListener(v -> ViewHelper.shareLink(this));
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        getOnBackPressedDispatcher().onBackPressed();
    }


}
