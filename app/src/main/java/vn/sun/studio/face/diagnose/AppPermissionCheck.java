package vn.sun.studio.face.diagnose;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class AppPermissionCheck extends AppCompatActivity {
    private static final int MY_PERMISSIONS_REQUEST_CODE = 123;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_permission);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        TextView textView = findViewById(R.id.textYeuCau);
        textView.setMovementMethod(new ScrollingMovementMethod());
        Button btn_allow = findViewById(R.id.btn_allow);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            btn_allow.setOnClickListener(v -> checkPermission());
        }
    }

    private void showExplanation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            builder.setTitle(getString(R.string.title_get_permission_app))
                    .setMessage(getString(R.string.title_get_permission_msg_app))
                    .setPositiveButton(android.R.string.ok, (dialog, id) -> requestPermission());
        }
        builder.create().show();
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private void requestPermission() {
        List<String> permissionName = new ArrayList<>();
        permissionName.add(Manifest.permission.CAMERA);
        permissionName.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        permissionName.add(Manifest.permission.READ_MEDIA_IMAGES);
        permissionName.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        String[] permissionArray = permissionName.toArray(new String[permissionName.size()]);
        ActivityCompat.requestPermissions(this, permissionArray, MY_PERMISSIONS_REQUEST_CODE);
    }


    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    protected void checkPermission(){
        int permissionCheck = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                | ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                | ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                | ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            // Do something, when permissions not granted
            boolean shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)
                    || ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    || ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_IMAGES)
                    || ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);


            if (shouldShowRationale) {
                // If we should give explanation of requested permissions
                showExplanation();
            } else {
                // Directly request for required permissions, without explanation
                requestPermission();
            }
        }else {
            // Do something, when permissions are already granted
            if(hasCameraFront()) {
                Intent intent = new Intent(getApplicationContext(),  AppHome.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this,getString(R.string.msg_must_have_camera),Toast.LENGTH_SHORT).show();
            }
        }
    }



    private boolean hasCameraFront() {
        CameraManager cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            String[] cameraIds = cameraManager.getCameraIdList();
            for (String cameraId : cameraIds) {
                CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(cameraId);
                Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                    return true;
                }
            }
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
        return false;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == MY_PERMISSIONS_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // The permission has been granted, so you can continue
                // to use the features that require the permissions.
                Intent intent = new Intent(getApplicationContext(), AppHome.class);
                startActivity(intent);
            } else {
                // The permission has been denied, so you need to take
                // appropriate action.
                Toast.makeText(this, getString(R.string.msg_deny_permission), Toast.LENGTH_SHORT).show();
            }
        }
    }

}