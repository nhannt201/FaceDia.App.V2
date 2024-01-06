package vn.sun.studio.face.diagnose.library;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import vn.sun.studio.face.diagnose.R;

public class ResultCheckHelper {
    String acneScore;
    boolean _hasAnce;
    Context context;
    public ResultCheckHelper(Context context, String json_result_acne) throws JSONException {
        JSONObject resultPreCheck = new JSONObject(json_result_acne);
        String acneLabel = resultPreCheck.getString("acneLabel");
        this._hasAnce = acneLabel.equals("acne");

        this.acneScore = resultPreCheck.getString("score");
        this.context = context;
    }

    public String getCheckContent() {
        return context.getString(R.string.firstCommon)+ " <b>" + ViewHelper.roundNumber(getAcneScore()) + "%</b>" + " " + context.getString(R.string.lastCommon)+ " ";
    }
    public boolean hasAnce() {
        return _hasAnce;
    }

    public String getAcneScore() {
        return acneScore;
    }
}
