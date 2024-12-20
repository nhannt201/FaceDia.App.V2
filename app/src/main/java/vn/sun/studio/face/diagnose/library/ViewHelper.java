package vn.sun.studio.face.diagnose.library;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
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

    /**
     * Phương thức mới để chuyển đổi giá trị "key" từ JSON sang tên hiển thị tương ứng.
     */
    public static String changeKeyToName(Context context, String key) {
        switch (key) {
            case "MunMu":
                return context.getString(R.string.munmu);
            case "MunDauDen":
                return context.getString(R.string.mundauden);
            case "MunDauTrang":
                return context.getString(R.string.mundautrang);
            case "MunTrungCa":
                return context.getString(R.string.muntrungca);
            case "MunDinhRau_DauDinh":
                return context.getString(R.string.mundinhrau);
            case "MunThit":
                return context.getString(R.string.munthit);
            case "MunNotNang_MunBoc":
                return context.getString(R.string.munnotnang);
            case "MunCam_MunBaNhon":
                return context.getString(R.string.muncam_banhon);
            default:
                return context.getString(R.string.khongxacdinh);
        }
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



}
