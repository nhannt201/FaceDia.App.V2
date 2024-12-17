package vn.sun.studio.face.diagnose.library;

import static vn.sun.studio.face.diagnose.library.ViewHelper.changeNumtoName;
import static vn.sun.studio.face.diagnose.library.ViewHelper.roundNumber;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import vn.sun.studio.face.diagnose.R;

public class ResultDetailsHelper {
    private static final String TAG = "ResultDetailsHelper";

    private JSONObject resultDetails;
    private final List<JSONObject> expResultMore = new ArrayList<>();
    private final List<JSONObject> expResultMoreCan = new ArrayList<>();
    private final List<JSONObject> expResultMoreCanLittle = new ArrayList<>();
    private final Context context;

    public ResultDetailsHelper(Context context, String json_result) {
        this.context = context;
        try {
            this.resultDetails = new JSONObject(json_result);
        } catch (JSONException e) {
            Log.e(TAG, "Invalid JSON provided", e);
            // Khởi tạo resultDetails thành một JSONObject rỗng để tránh lỗi NullPointerException
            this.resultDetails = new JSONObject();
        }
    }

    /**
     * Lấy kết quả dựa trên chỉ số.
     * Nếu không tìm thấy, trả về một mảng rỗng.
     */
    public String[] getResultByIndex(int index) {
        try {
            JSONArray probabilityArray = resultDetails.getJSONArray("probability");
            if (index >= 0 && index < probabilityArray.length()) {
                String probString = probabilityArray.getString(index)
                        .replace("[", "")
                        .replace("]", "")
                        .replace("\"", "")
                        .trim();
                return probString.isEmpty() ? new String[0] : probString.split(",");
            } else {
                Log.w(TAG, "Index " + index + " out of bounds for probability array.");
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error getting result by index: " + index, e);
        }
        return new String[0];
    }

    /**
     * Lọc kết quả từ mảng "probability".
     * Nếu không tồn tại hoặc không đúng định dạng, sẽ không thêm gì vào các danh sách kết quả.
     */
    public void filterResult() {
        try {
            if (!resultDetails.has("probability")) {
                Log.w(TAG, "\"probability\" key does not exist in JSON.");
                return;
            }

            JSONArray probabilityArray = resultDetails.getJSONArray("probability");
            Log.d(TAG, "Probability Array Length: " + probabilityArray.length());

            for (int i = 0; i < probabilityArray.length(); i++) {
                try {
                    Object element = probabilityArray.get(i);
                    int num;
                    double probValue;

                    if (element instanceof JSONArray) {
                        JSONArray arrProb = (JSONArray) element;
                        if (arrProb.length() >= 2) {
                            num = arrProb.getInt(0);
                            probValue = arrProb.getDouble(1);
                        } else {
                            Log.w(TAG, "JSONArray at index " + i + " does not have enough elements.");
                            continue;
                        }
                    } else if (element instanceof String) {
                        String[] arrProb = ((String) element)
                                .replace("[", "")
                                .replace("]", "")
                                .replace("\"", "")
                                .split(",");
                        if (arrProb.length >= 2) {
                            num = Integer.parseInt(arrProb[0].trim());
                            probValue = Double.parseDouble(arrProb[1].trim());
                        } else {
                            Log.w(TAG, "String at index " + i + " does not have enough elements.");
                            continue;
                        }
                    } else {
                        Log.w(TAG, "Unsupported element type at index " + i + ": " + element.getClass().getSimpleName());
                        continue;
                    }

                    String anceDiaName = changeNumtoName(context, num);
                    String anceDiaPercent = String.valueOf(roundNumber(String.valueOf(probValue)));

                    JSONObject objMap = new JSONObject();
                    objMap.put("name", anceDiaName);
                    objMap.put("percent", anceDiaPercent);

                    if (probValue > 10) {
                        expResultMore.add(objMap);
                    } else if (probValue > 5) {
                        expResultMoreCan.add(objMap);
                    } else {
                        expResultMoreCanLittle.add(objMap);
                    }

                } catch (JSONException | NumberFormatException e) {
                    Log.e(TAG, "Error processing element at index " + i, e);
                    // Tiếp tục với phần tử tiếp theo
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing \"probability\" array.", e);
        }
    }

    public List<JSONObject> getResultMore() {
        return expResultMore;
    }

    public List<JSONObject> getResultMoreCan() {
        return expResultMoreCan;
    }

    public List<JSONObject> getExpResultMoreCanLittle() {
        return expResultMoreCanLittle;
    }

    private StringBuilder getCommonTextBuilder() {
        StringBuilder commonTextBuilder = new StringBuilder();
        for (JSONObject jsonObject : getResultMore()) {
            try {
                String name = jsonObject.optString("name", "N/A");
                String percent = jsonObject.optString("percent", "0");
                commonTextBuilder.append("<br/>- ").append(name)
                        .append(" <b>(").append(percent).append("%)</b><br/>");
            } catch (Exception e) {
                Log.e(TAG, "Error building common text.", e);
            }
        }
        return commonTextBuilder;
    }

    private StringBuilder getMoreCanTextBuilder() {
        StringBuilder moreCanTextBuilder = new StringBuilder();
        for (JSONObject jsonObject : getResultMoreCan()) {
            try {
                String name = jsonObject.optString("name", "N/A");
                String percent = jsonObject.optString("percent", "0");
                moreCanTextBuilder.append("<br/>- ").append(name)
                        .append(" <b>(").append(percent).append("%)</b><br/>");
            } catch (Exception e) {
                Log.e(TAG, "Error building more can text.", e);
            }
        }
        return moreCanTextBuilder;
    }

    private StringBuilder getMoreCanLittleTextBuilder() {
        StringBuilder moreCanLittleTextBuilder = new StringBuilder();
        for (JSONObject jsonObject : getExpResultMoreCanLittle()) {
            try {
                String name = jsonObject.optString("name", "N/A");
                String percent = jsonObject.optString("percent", "0");
                moreCanLittleTextBuilder.append("<br/>- ").append(name)
                        .append(" <b>(").append(percent).append("%)</b><br/>");
            } catch (Exception e) {
                Log.e(TAG, "Error building more can little text.", e);
            }
        }
        return moreCanLittleTextBuilder;
    }

    public String getExtraText() {
        StringBuilder extraTextBuilder = new StringBuilder();
        try {
            String commonText = getCommonTextBuilder().toString();
            if (!commonText.isEmpty()) {
                extraTextBuilder.append("<b>")
                        .append(context.getString(R.string.moreCan))
                        .append(":</b><br/> ")
                        .append(commonText)
                        .append("<br/>");
            }

            String moreCanText = getMoreCanTextBuilder().toString();
            if (!moreCanText.isEmpty()) {
                extraTextBuilder.append("<b>")
                        .append(context.getString(R.string.moreCanExtra))
                        .append(":</b><br/> ")
                        .append(moreCanText)
                        .append("<br/>");
            }

            String moreCanLittleText = getMoreCanLittleTextBuilder().toString();
            if (!moreCanLittleText.isEmpty()) {
                extraTextBuilder.append("\n\n<b>")
                        .append(context.getString(R.string.lessCan))
                        .append(":</b><br/> ")
                        .append(moreCanLittleText)
                        .append("<br/>");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error building extra text.", e);
        }
        return extraTextBuilder.toString();
    }

    public String getDiaContent() {
        StringBuilder resultDiaBuilder = new StringBuilder();
        try {
            String[] headResult = getResultByIndex(0);
            if (headResult.length < 2) {
                Log.w(TAG, "Head result does not have enough elements.");
                return "";
            }

            double percentHeadResult = roundNumber(String.valueOf(Double.parseDouble(headResult[1])));
            String anceDiaName = changeNumtoName(context, Integer.parseInt(headResult[0]));

            if (percentHeadResult > 70) {
                resultDiaBuilder.append(context.getString(R.string.more70))
                        .append(" <b>").append(anceDiaName).append("</b> ")
                        .append(context.getString(R.string.range))
                        .append(" <b>").append(percentHeadResult).append("%</b>. ");
            } else if (percentHeadResult < 40) {
                resultDiaBuilder.append(context.getString(R.string.less40))
                        .append(" <b>").append(anceDiaName).append("</b>, ")
                        .append(context.getString(R.string.rangePercent))
                        .append(" <b>").append(percentHeadResult).append("%</b>. ");
            } else {
                resultDiaBuilder.append(context.getString(R.string.both50))
                        .append(" <b>").append(anceDiaName).append("</b> ")
                        .append(context.getString(R.string.range))
                        .append(" <b>").append(percentHeadResult).append("%</b>. ");
            }

            resultDiaBuilder.append(context.getString(R.string.scrollMore));
        } catch (Exception e) {
            Log.e(TAG, "Error building dia content.", e);
        }
        return resultDiaBuilder.toString();
    }

    public String getCommonDia() {
        StringBuilder commonDiaBuilder = new StringBuilder();
        try {
            String[] headResult = getResultByIndex(0);
            String[] secondResult = getResultByIndex(1);

            if (headResult.length < 1 || secondResult.length < 1) {
                Log.w(TAG, "Head or second result does not have enough elements.");
                return "";
            }

            String headName = changeNumtoName(context, Integer.parseInt(headResult[0]));
            String secondName = changeNumtoName(context, Integer.parseInt(secondResult[0]));

            commonDiaBuilder.append(context.getString(R.string.moreCanCommon))
                    .append(" <b>").append(headName).append("</b> ")
                    .append(context.getString(R.string.and))
                    .append(" <b>").append(secondName).append("</b>.");
        } catch (Exception e) {
            Log.e(TAG, "Error building common dia.", e);
        }
        return commonDiaBuilder.toString();
    }

    public String getTopAnce() {
        StringBuilder topAnceBuilder = new StringBuilder();
        try {
            String[] headResult = getResultByIndex(0);
            String[] secondResult = getResultByIndex(1);

            if (headResult.length < 1 || secondResult.length < 1) {
                Log.w(TAG, "Head or second result does not have enough elements.");
                return "";
            }

            String headName = changeNumtoName(context, Integer.parseInt(headResult[0]));
            String secondName = changeNumtoName(context, Integer.parseInt(secondResult[0]));

            topAnceBuilder.append("<b>").append(headName).append("</b> ")
                    .append(context.getString(R.string.and))
                    .append(" <b>").append(secondName).append("</b>.");
        } catch (Exception e) {
            Log.e(TAG, "Error building top ance.", e);
        }
        return topAnceBuilder.toString();
    }
}
