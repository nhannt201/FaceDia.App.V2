package vn.sun.studio.face.diagnose.library;

import static vn.sun.studio.face.diagnose.library.Feature.isJSONValid;

import android.util.Log;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Random;

public class Uploader  {
    int serverResponseCode = 0;
    public String json_result = "";
    public String json_result_acne = "";
    String severUrl = "https://facedia-api.azurewebsites.net";
    String upLoadServerAnalytics =  "/uploadgetresults";
    String upLoadServerCheckAcne = "/getcheckacne";

    String severMLUrl = "https://api.trungnhan.name.vn";
    String uploadPredict = "/predict";

    public String json_predict = "";

    HttpURLConnection conn;
    DataOutputStream dos;
    String lineEnd = "\r\n";
    String twoHyphens = "--";
    String boundary = "*****";
    int bytesRead, bytesAvailable, bufferSize;
    byte[] buffer;
    int maxBufferSize = 1024 * 1024;

    int randomUploadFileName = new Random().nextInt(61) + 20;

    public void uploadFileAzure(String tempFileScanURI, Runnable callBackError, Runnable callBackSuccess, Runnable callStopDialog, Runnable callBackNext) {
        File sourceFile = new File(tempFileScanURI);

        if (!sourceFile.isFile()) {
            callStopDialog.run();
            Log.e("uploadFile", "Source File not exist :" +  tempFileScanURI);
        } else {
            try {
                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                URL url = new URL(severUrl + upLoadServerAnalytics);
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true); // Allow Inputs
                conn.setDoOutput(true); // Allow Outputs
                conn.setUseCaches(false); // Don't use a Cached Copy
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
                conn.setRequestProperty("uploaded_file", tempFileScanURI);
                conn.setConnectTimeout(30000); //set timeout to 30 seconds
                dos = new DataOutputStream(conn.getOutputStream());

                dos.writeBytes(twoHyphens + boundary + lineEnd);
                dos.writeBytes("Content-Disposition: form-data; name=uploaded_file;filename=face" + randomUploadFileName + ".jpg" + lineEnd);

                dos.writeBytes(lineEnd);

                bytesAvailable = fileInputStream.available();

                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                buffer = new byte[bufferSize];

                bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                while (bytesRead > 0) {

                    dos.write(buffer, 0, bufferSize);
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
                    json_result = response.toString();

                    if (isJSONValid(json_result)) {
                        callBackNext.run();
                        try {
                            Thread.sleep(3000); // Chờ 3 giây
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        uploadFileAzureCheckAcne(tempFileScanURI, callBackError, callBackSuccess, callStopDialog);
                    } else {
                        callStopDialog.run();
                        callBackError.run();
                    }

                } else {
                    callStopDialog.run();
                    callBackError.run();
                    Log.e("SERVER ERROR", "NOT RESPOND 200 - CODE RESOND: " + serverResponseCode);

                }

                fileInputStream.close();
                dos.flush();
                dos.close();

            } catch (MalformedURLException ex) {
                callBackError.run();
                callStopDialog.run();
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
                Log.e("UploadErr2021", "Exception : " +
                        e.getMessage(), e);
            }

        }
    }


    public void uploadFileAzureCheckAcne(String tempFileScanURI, Runnable callBackError, Runnable callBackSuccess, Runnable callStopDialog) {
        File sourceFile = new File(tempFileScanURI);
        if (!sourceFile.isFile()) {
            callStopDialog.run();
            Log.e("uploadFile", "Source File not exist :" +  tempFileScanURI);
        } else {
            try {

                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                URL url = new URL(severUrl + upLoadServerCheckAcne);
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true);
                conn.setDoOutput(true);
                conn.setUseCaches(false);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
                conn.setRequestProperty("uploaded_file", tempFileScanURI);
                conn.setConnectTimeout(30000);
                dos = new DataOutputStream(conn.getOutputStream());

                dos.writeBytes(twoHyphens + boundary + lineEnd);
                dos.writeBytes("Content-Disposition: form-data; name=uploaded_file;filename=face" + randomUploadFileName + ".jpg" + lineEnd);

                dos.writeBytes(lineEnd);

                bytesAvailable = fileInputStream.available();

                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                buffer = new byte[bufferSize];

                bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                while (bytesRead > 0) {

                    dos.write(buffer, 0, bufferSize);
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
                    json_result_acne = response.toString();

                    callStopDialog.run();
                    if (isJSONValid(json_result_acne)) {
                        callBackSuccess.run();
                    } else {
                        callBackError.run();
                    }

                } else {
                    callStopDialog.run();
                    callBackError.run();
                    Log.e("SERVER ERROR", "NOT RESPOND 200 - CODE RESOND: " + serverResponseCode);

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
                Log.e("UploadErr2021", "Exception : " +
                        e.getMessage(), e);
            }

        }
    }

    public void uploadPredictAnce(String tempFileScanURI, Runnable callBackError, Runnable callBackSuccess, Runnable callStopDialog) {
        File sourceFile = new File(tempFileScanURI);
        if (!sourceFile.isFile()) {
            callStopDialog.run();
            Log.e("uploadFile", "Source File not exist :" +
                    tempFileScanURI);

        } else {
            try {

                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                URL url = new URL(severMLUrl + uploadPredict);
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true);
                conn.setDoOutput(true);
                conn.setUseCaches(false);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
                conn.setRequestProperty("uploaded_file", tempFileScanURI);
                conn.setConnectTimeout(30000);
                dos = new DataOutputStream(conn.getOutputStream());

                dos.writeBytes(twoHyphens + boundary + lineEnd);
                dos.writeBytes("Content-Disposition: form-data; name=uploaded_file;filename=face" + randomUploadFileName + ".jpg" + lineEnd);

                dos.writeBytes(lineEnd);

                bytesAvailable = fileInputStream.available();

                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                buffer = new byte[bufferSize];

                bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                while (bytesRead > 0) {

                    dos.write(buffer, 0, bufferSize);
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
                    json_predict = response.toString();

                    callStopDialog.run();
                    if (isJSONValid(json_predict)) {
                        callBackSuccess.run();
                    } else {
                        callBackError.run();
                    }

                } else {
                    callStopDialog.run();
                    callBackError.run();
                    Log.e("SERVER ERROR", "NOT RESPOND 200 - CODE RESOND: " + serverResponseCode);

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
                Log.e("UploadErr2021", "Exception : " +
                        e.getMessage(), e);
            }

        }
    }

}
