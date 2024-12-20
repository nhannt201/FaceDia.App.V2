package vn.sun.studio.face.diagnose.library;

import static vn.sun.studio.face.diagnose.library.Feature.isJSONValid;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Random;

public class Uploader {
    int serverResponseCode = 0;
    public String json_result = "";
    public String json_predict = "";
    public String json_result_acne = "";
    String serverUrl = "https://api-v3.trungnhan.name.vn";
    String uploadPredict = "/predict";

    HttpURLConnection conn;
    DataOutputStream dos;
    String lineEnd = "\r\n";
    String twoHyphens = "--";
    String boundary = "*****";
    int bytesRead, bytesAvailable, bufferSize;
    byte[] buffer;
    int maxBufferSize = 1024 * 1024;

    int randomUploadFileName = new Random().nextInt(61) + 20;

    public void uploadSeverCheck(String tempFileScanURI, Runnable callBackError, Runnable callBackSuccess, Runnable callStopDialog) {
        File sourceFile = new File(tempFileScanURI);

        if (!sourceFile.isFile()) {
            callStopDialog.run();
            Log.e("uploadFile", "Source File not exist :" + tempFileScanURI);
            return;
        }

        try {
            FileInputStream fileInputStream = new FileInputStream(sourceFile);
            URL url = new URL(serverUrl + uploadPredict);
            conn = (HttpURLConnection) url.openConnection();
            conn.setDoInput(true); // Allow Inputs
            conn.setDoOutput(true); // Allow Outputs
            conn.setUseCaches(false); // Don't use a Cached Copy
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Connection", "Keep-Alive");
            conn.setRequestProperty("ENCTYPE", "multipart/form-data");
            conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
            conn.setRequestProperty("uploaded_file", tempFileScanURI);
            conn.setConnectTimeout(30000); // set timeout to 30 seconds
            dos = new DataOutputStream(conn.getOutputStream());

            // Thêm phần dữ liệu file vào yêu cầu
            dos.writeBytes(twoHyphens + boundary + lineEnd);
            dos.writeBytes("Content-Disposition: form-data; name=\"uploaded_file\";filename=\"face" + randomUploadFileName + ".jpg\"" + lineEnd);
            dos.writeBytes(lineEnd);

            bytesAvailable = fileInputStream.available();
            bufferSize = Math.min(bytesAvailable, maxBufferSize);
            buffer = new byte[bufferSize];

            bytesRead = fileInputStream.read(buffer, 0, bufferSize);

            while (bytesRead > 0) {
                dos.write(buffer, 0, bytesRead);
                bytesAvailable = fileInputStream.available();
                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                bytesRead = fileInputStream.read(buffer, 0, bufferSize);
            }

            dos.writeBytes(lineEnd);
            dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);

            serverResponseCode = conn.getResponseCode();

            if (serverResponseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                if (isJSONValid(response.toString())) {


                    // Nếu JSON hợp lệ, gọi callback success
                    JSONObject jsonObject = new JSONObject(response.toString());

                    JSONObject detectLabelObject = jsonObject.getJSONObject("detectLabel");

                    json_result = detectLabelObject.toString();

                    // Truy cập vào đối tượng detectBox
                    JSONObject detectBoxObject = jsonObject.getJSONObject("detectBox");

                    json_predict = detectBoxObject.toString();

                    JSONObject checkAnce = new JSONObject();

                    JSONArray predictedBoundingBoxes = detectBoxObject.optJSONArray("predictedBoundingBoxes");
                    JSONArray probability = detectLabelObject
                            .getJSONArray("probability");
                    String firstScore = probability.getJSONArray(0).getString(1);

                    if (predictedBoundingBoxes == null) {
                        checkAnce.put("acneLabel", detectLabelObject.getString("predictedLabel"));
                        checkAnce.put("score", firstScore);
                    } else {
                        checkAnce.put("acneLabel", "acne");
                        checkAnce.put("score", 1);

                    }


                    json_result_acne = checkAnce.toString();

                    callBackSuccess.run();

                } else {
                    // Nếu JSON không hợp lệ, gọi callback error
                    callStopDialog.run();
                    callBackError.run();
                }

            } else {
                callStopDialog.run();
                callBackError.run();
                Log.e("SERVER ERROR", "NOT RESPOND 200 - CODE RESPONSE: " + serverResponseCode);
            }

            fileInputStream.close();
            dos.flush();
            dos.close();

        } catch (MalformedURLException ex) {
            callStopDialog.run();
            callBackError.run();
            ex.printStackTrace();
            Log.e("Upload file error", ex.getMessage(), ex);
        } catch (java.net.SocketTimeoutException e) {
            callStopDialog.run();
            callBackError.run();
            e.printStackTrace();
        } catch (Exception e) {
            callStopDialog.run();
            callBackError.run();
            e.printStackTrace();
            Log.i("Err: ", "Got Exception : see logcat ");
            Log.e("UploadErr2021", "Exception : " + e.getMessage(), e);
        }
    }

}
