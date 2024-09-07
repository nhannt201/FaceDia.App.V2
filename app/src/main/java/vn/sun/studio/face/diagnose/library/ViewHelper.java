package vn.sun.studio.face.diagnose.library;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;

import androidx.core.app.ActivityOptionsCompat;

import vn.sun.studio.face.diagnose.AppDiagnose;
import vn.sun.studio.face.diagnose.AppInformation;
import vn.sun.studio.face.diagnose.AppViewDetails;
import vn.sun.studio.face.diagnose.R;

public class ViewHelper {
    public static double roundNumber(String number) {
        return (double) Math.round(Double.parseDouble(number) * 100 * 10) / 10;
    }

    public static String changeNumtoName(Context context, int num) {
        switch (num) {
            case 0:
                return context.getString(R.string.muncam_banhon);
            case 1:
                return context.getString(R.string.mundauden);
            case 2:
                return context.getString(R.string.mundautrang);
            case 3:
                return context.getString(R.string.mundinhrau);
            case 4:
                return context.getString(R.string.munmu);
            case 5:
                return context.getString(R.string.munnotnang);
            case 6:
                return context.getString(R.string.munthit);
            case 7:
                return context.getString(R.string.muntrungca);
        }
        return "";
    }

    public static void shareLink(Context context) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "https://play.google.com/store/apps/details?id=vn.sun.studio.face.diagnose");

        context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.shareLinkText)));
    }

    public static void moveToDiagnose(Context context) {
        Intent intent = new Intent(context.getApplicationContext(),  AppDiagnose.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                context,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        context.startActivity(intent,  options.toBundle());
    }

    public static void moveToAppInfo(Context context) {
        Intent intent = new Intent(context.getApplicationContext(),  AppInformation.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                context,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        context.startActivity(intent, options.toBundle());
    }

    public static void findNearSpa(Context context) {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=spa");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        context.startActivity(mapIntent);
    }

    public static void rateApp(Context context) {
        try {
            Intent rateIntent = rateIntentForUrl(context, "market://details");
            context.startActivity(rateIntent);
        } catch (ActivityNotFoundException e) {
            Intent rateIntent = rateIntentForUrl(context, "https://play.google.com/store/apps/details");
            context.startActivity(rateIntent);
        }
    }

    private static Intent rateIntentForUrl(Context context, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format("%s?id=%s", url, context.getPackageName())));
        int flags = Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_MULTIPLE_TASK;
        flags |= Intent.FLAG_ACTIVITY_NEW_DOCUMENT;
        intent.addFlags(flags);
        return intent;
    }

    public static void moveToDetails(Context context, int id) {
        Intent intent = new Intent(context, AppViewDetails.class);
        intent.putExtra("id", id);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(
                context,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        );
        context.startActivity(intent, options.toBundle());
    }

    public static Bitmap rotateBitmap(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

}
