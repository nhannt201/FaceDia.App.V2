package vn.sun.studio.face.diagnose;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;

public class AppLoading extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_loading);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        checkRedirect();
    }

    private void goGetPermission() {
        Intent goGetPermission = new Intent(getApplicationContext(), AppPermissionCheck.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                this,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        startActivity(goGetPermission, options.toBundle());
    }

    private void checkRedirect() {
        Thread myThread = new Thread(() -> {
            try {
                Thread.sleep(1000);
                int permissionCheck = ContextCompat.checkSelfPermission(AppLoading.this, Manifest.permission.CAMERA);
                if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                    goGetPermission();
                } else {
                    // Do something, when permissions are already granted
                    Intent goHome = new Intent(getApplicationContext(), AppHome.class);
                    ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                            this,
                            R.anim.slide_in_right,
                            R.anim.slide_out_left
                    );
                    startActivity(goHome, options.toBundle());
                }

                finish();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        myThread.start();
    }

}