package vn.sun.studio.face.diagnose.library;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.PackageManager;

import org.junit.Test;

public class DeviceTest {

    @Test
    public void testHasCamera_returnsTrue() {
        // Tạo context giả lập và package manager giả lập để trả về kết quả là có camera
        Context context = mock(Context.class);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)).thenReturn(true);

        // Kiểm tra kết quả trả về của hàm hasCamera
        boolean hasCamera = Device.hasCamera(context);
        assertTrue(hasCamera);
    }

    @Test
    public void testHasCamera_returnsFalse() {
        // Tạo context giả lập và package manager giả lập để trả về kết quả là không có camera
        Context context = mock(Context.class);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)).thenReturn(false);

        // Kiểm tra kết quả trả về của hàm hasCamera
        boolean hasCamera = Device.hasCamera(context);
        assertFalse(hasCamera);
    }
}
