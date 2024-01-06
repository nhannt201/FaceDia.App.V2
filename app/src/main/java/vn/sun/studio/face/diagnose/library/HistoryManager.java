package vn.sun.studio.face.diagnose.library;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class HistoryManager {

    public static void copyFile(String sourceFilePath, String destFilePath) throws IOException {
        File sourceFile = new File(sourceFilePath);
        File destFile = new File(destFilePath);

        if (!sourceFile.exists()) {
            throw new IllegalArgumentException("Source file does not exist");
        }

        if (sourceFile.isDirectory()) {
            throw new IllegalArgumentException("Source file is a directory");
        }

        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(destFile);
             FileChannel sourceChannel = fis.getChannel();
             FileChannel destChannel = fos.getChannel()) {

            destChannel.transferFrom(sourceChannel, 0, sourceChannel.size());
        }
    }

    public static void saveJsonToHistory(Context context, HistoryObject historyObject) {
        try {
            createTempDirectoryIfNotExists(context);

            long currentTimeMillis = System.currentTimeMillis();
            Gson gson = new Gson();

            String tempImagePath = historyFolderPath(context) + currentTimeMillis + ".jpg";
            copyFile(historyObject.getImagePath(), tempImagePath);
            historyObject.setImagePath(tempImagePath);

            String jsonString = gson.toJson(historyObject);

            // Lưu chuỗi JSON vào tệp
            File file = new File(historyFolderPath(context) + currentTimeMillis + ".json");
            FileWriter writer = new FileWriter(file);
            writer.write(jsonString);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<HistoryObject> readAllJsonFromHistory(Context context) {
        List<HistoryObject> jsonHistoryObjects = new ArrayList<>();

        try {
            File tempDirectory = new File(historyFolderPath(context));

            // Kiểm tra xem thư mục temp có tồn tại không
            if (tempDirectory.exists() && tempDirectory.isDirectory()) {
                File[] files = tempDirectory.listFiles();

                if (files != null) {
                    // Sắp xếp mảng các tệp giảm dần theo thời gian tạo
                    List<File> fileList = new ArrayList<>();
                    Collections.addAll(fileList, files);
                    Collections.sort(fileList, new Comparator<File>() {
                        @Override
                        public int compare(File file1, File file2) {
                            return Long.compare(file2.lastModified(), file1.lastModified());
                        }
                    });

                    for (File file : fileList) {
                        if (file.isFile() && file.getName().endsWith(".json")) {
                            // Đọc chuỗi JSON từ tệp
                            BufferedReader br = new BufferedReader(new FileReader(file));
                            StringBuilder stringBuilder = new StringBuilder();
                            String line;

                            while ((line = br.readLine()) != null) {
                                stringBuilder.append(line);
                            }

                            br.close();

                            // Sử dụng Gson để chuyển chuỗi JSON thành đối tượng
                            Gson gson = new Gson();
                            HistoryObject historyObject = gson.fromJson(stringBuilder.toString(), HistoryObject.class);

                            // Thêm đối tượng vào danh sách
                            jsonHistoryObjects.add(historyObject);
                        }
                    }
                }
            }
        } catch (IOException | JsonSyntaxException e) {
            e.printStackTrace();
        }

        return jsonHistoryObjects;
    }

    public static void cleanHistory(Context context) {
        File folder = new File(historyFolderPath(context));

        // Check if the folder exists
        if (folder.exists()) {
            // Get all files in the folder
            File[] files = folder.listFiles();

            // Delete each file
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        file.delete();
                    }
                }
            }
            Log.i("JsonFileManager", "Deleted all history!");
        } else {
            Log.i("JsonFileManager", "No history to empty");
        }
    }

    public static boolean hasHistoryFiles(Context context) {
        File directory = new File(historyFolderPath(context));

        if (directory.isDirectory()) {
            File[] files = directory.listFiles();

            return files != null && files.length > 0;
        } else {
            return false;
        }
    }

    private static String historyFolderPath(Context context) {
        return context.getExternalFilesDir(null).getAbsolutePath() + "/history/";
    }

    private static void createTempDirectoryIfNotExists(Context context) {
        File tempDirectory = new File(historyFolderPath(context));
        if (!tempDirectory.exists()) {
            if (tempDirectory.mkdir()) {
                Log.d("JsonFileManager", "Temp directory created");
            } else {
                Log.e("JsonFileManager", "Failed to create temp directory");
            }
        }


    }

}

