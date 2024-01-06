package vn.sun.studio.face.diagnose.component;

import android.content.Context;
import android.graphics.PixelFormat;
import android.hardware.Camera;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import java.io.IOException;

public class cameraCustom extends SurfaceView implements SurfaceHolder.Callback {

    Camera camera;
    SurfaceHolder holder;

    public int camera_id = 0;
    private Camera.CameraInfo info;

    public cameraCustom(Context context, Camera camera, int camera_id) {
        super(context);
        this.camera = camera;
        this.camera_id = camera_id;
        //camera.autoFocus(context);
        holder = getHolder();
        holder.addCallback(this);
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
        try {
            this.camera.setPreviewDisplay(holder);
            this.camera.startPreview();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        try {
            release();
        } catch (RuntimeException e) {
            Log.e("Note Camera: ", "Khong co camera nao dang chay!");//, e);
        }

    }

    public void release() {
        if (camera != null) {
            camera.setPreviewCallback(null);
            camera.stopPreview();
            camera.release();
            camera = null;
        }

    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        try {
            Camera.Parameters parameters = camera.getParameters();
            android.hardware.Camera.CameraInfo info =
                    new android.hardware.Camera.CameraInfo();
            android.hardware.Camera.getCameraInfo(camera_id, info);
            this.getResources().getConfiguration().orientation = (this.getResources().getConfiguration().orientation + 45) / 90 * 90;
            int rotation = 0;
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                rotation = (info.orientation - this.getResources().getConfiguration().orientation + 360) % 360;
            } else {  // back-facing camera
                rotation = (info.orientation + this.getResources().getConfiguration().orientation) % 360;
            }
            // orientation of camera
            camera.setDisplayOrientation(90);
            parameters.setRotation(rotation);
            //}

            parameters.setPictureFormat(PixelFormat.JPEG);
            parameters.setJpegQuality(100);
            //parameters.setPictureSize( mSize.width, mSize.height);
            parameters.setPictureSize(640, 480);
            //Lay net tu dong
            if (parameters.getSupportedFocusModes().contains(
                    Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)) {
                parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
            }
            //Ket thuc lay net
            //Zoom anh
            // parameters.setZoom(parameters.getMaxZoom());
            //Het zoom
            camera.setParameters(parameters);
            try {
                camera.setPreviewDisplay(holder);
                camera.startPreview();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
