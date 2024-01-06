package vn.sun.studio.face.diagnose.library;

import android.content.Context;
import android.content.pm.PackageManager;

public class Device {

    public static boolean hasCamera(Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY);
    }
}
