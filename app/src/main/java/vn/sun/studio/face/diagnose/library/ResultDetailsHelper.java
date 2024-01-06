package vn.sun.studio.face.diagnose.library;

import static vn.sun.studio.face.diagnose.library.ViewHelper.changeNumtoName;
import static vn.sun.studio.face.diagnose.library.ViewHelper.roundNumber;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import vn.sun.studio.face.diagnose.R;

public class ResultDetailsHelper {
        JSONObject resultDetails;
        List<JSONObject> expResultMore = new ArrayList<>();
        List<JSONObject> expResultMoreCan = new ArrayList<>();
        List<JSONObject> expResultMoreCanLittle = new ArrayList<>();
        Context context;

        public ResultDetailsHelper(Context context, String json_result) {
            this.context = context;
            try {
                this.resultDetails = new JSONObject(json_result);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }

        public String[] getResultByIndex(int index) throws JSONException {
            JSONArray probabilityArray = resultDetails.getJSONArray("probability");
            return probabilityArray.getString(index).
                    replace("[", "").
                    replace("]", "").
                    replace("\"", "").
                    split(",");
        }

        public void filterResult() throws JSONException {
            JSONArray probabilityArray = resultDetails.getJSONArray("probability");
            for (int i = 0; i < probabilityArray.length(); i++) {
                String[] arrProb = probabilityArray.getString(i)
                        .replace("[", "")
                        .replace("]", "")
                        .replace("\"", "")
                        .split(",");

                String anceDiaName = changeNumtoName(context, Integer.parseInt(arrProb[0]));
                String anceDiaPercent = String.valueOf(roundNumber(arrProb[1]));

                JSONObject objMap = new JSONObject();
                objMap.put("name", anceDiaName);
                objMap.put("percent", anceDiaPercent);

                if (roundNumber(arrProb[1]) > 10) {
                    expResultMore.add(objMap);
                } else if (roundNumber(arrProb[1]) > 5) {
                    expResultMoreCan.add(objMap);
                } else if (roundNumber(arrProb[1]) < 5 ) {
                    expResultMoreCanLittle.add(objMap);
                }

            }
        }

        public  List<JSONObject> getResultMore() {
            return expResultMore;
        }

        public  List<JSONObject> getResultMoreCan() {
            return expResultMoreCan;
        }

        public  List<JSONObject> getExpResultMoreCanLittle() {
            return expResultMoreCanLittle;
        }

        private StringBuilder getCommonTextBuilder() throws JSONException {
            StringBuilder commonTextBuilder = new StringBuilder();
            for (JSONObject jsonObject : getResultMore()) {
                String name = (String) jsonObject.get("name");
                String percent = (String) jsonObject.get("percent");
                commonTextBuilder.append("<br/>- ").append(name).append(" <b>(").append(percent).append("%)</b><br/>");
            }
            return commonTextBuilder;
        }

        private StringBuilder getMoreCanTextBuilder() throws JSONException {
            StringBuilder moreCanTextBuilder = new StringBuilder();
            for (JSONObject jsonObject : getResultMoreCan()) {
                String name = (String) jsonObject.get("name");
                String percent = (String) jsonObject.get("percent");
                moreCanTextBuilder.append("<br/>- ").append(name).append(" <b>(").append(percent).append("%)</b><br/>");
            }
            return moreCanTextBuilder;
        }

        private StringBuilder getMoreCanLittleTextBuilder() throws JSONException {
            StringBuilder moreCanLittleTextBuilder = new StringBuilder();
            for (JSONObject jsonObject : getExpResultMoreCanLittle()) {
                String name = (String) jsonObject.get("name");
                String percent = (String) jsonObject.get("percent");
                moreCanLittleTextBuilder.append("<br/>- ").append(name).append(" <b>(").append(percent).append("%)</b><br/>");
            }
            return moreCanLittleTextBuilder;
        }

        public String getExtraText() throws JSONException {
            String extraText = "<b>" + context.getString(R.string.moreCan) + ":</b><br/> " + getCommonTextBuilder() + "<br/>";
            if(getMoreCanTextBuilder().length() > 0) {
                extraText+= "<b>" + context.getString(R.string.moreCanExtra) + ":</b><br/> " + getMoreCanTextBuilder() + "<br/>";
            }
            if(getMoreCanLittleTextBuilder().length() > 0) {
                extraText += "\n\n<b>" + context.getString(R.string.lessCan) + ":</b><br/> " + getMoreCanLittleTextBuilder() + "<br/>";
            }
            return extraText;
        }

        public String getDiaContent() throws JSONException {
            String[] headResult =  getResultByIndex(0);
            double percentHeadResult = roundNumber(headResult[1]);
            String resultDia = "";
            if(percentHeadResult > 70) {
                resultDia += context.getString(R.string.more70) + " <b>" + changeNumtoName(context, Integer.parseInt(headResult[0])) + "</b> " + context.getString(R.string.range) + " <b>" + percentHeadResult + "%</b>. ";
            } else  if(percentHeadResult < 40) {
                resultDia += context.getString(R.string.less40) +" <b>" + changeNumtoName(context, Integer.parseInt(headResult[0])) + "</b>, " +  context.getString(R.string.rangePercent) + " <b>" + percentHeadResult + "%</b>. ";
            } else {
                resultDia += context.getString(R.string.both50) + " <b>" + changeNumtoName(context, Integer.parseInt(headResult[0])) + "</b> " + context.getString(R.string.range) + " <b>" + percentHeadResult + "%</b>. ";
            }
            resultDia += context.getString(R.string.scrollMore);
            return resultDia;
        }

        public String getCommonDia() throws JSONException {
            String[] headResult =  getResultByIndex(0);
            String[] secondResult = getResultByIndex(1);
            return context.getString(R.string.moreCanCommon) + " <b>" + changeNumtoName(context, Integer.parseInt(headResult[0])) + "</b> " + context.getString(R.string.and) + " <b>" + changeNumtoName(context, Integer.parseInt(secondResult[0])) + "</b>.";
        }

        public String getTopAnce() throws JSONException {
            String[] headResult =  getResultByIndex(0);
            String[] secondResult = getResultByIndex(1);
            return "<b>" + changeNumtoName(context, Integer.parseInt(headResult[0])) + "</b> " + context.getString(R.string.and) + " <b>" + changeNumtoName(context, Integer.parseInt(secondResult[0])) + "</b>.";
        }
}
