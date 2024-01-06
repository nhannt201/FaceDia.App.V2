package vn.sun.studio.face.diagnose.library;

public class HistoryObject {
    private String results;
    private String results_check;
    private String source_path;
    private int source;
    private int camera_now;
    private boolean hasAnce;

    public String getResults() {
        return results;
    }

    public void setResults(String results) {
        this.results = results;
    }

    public String getResultsCheck() {
        return results_check;
    }

    public void setResultsCheck(String results_check) {
        this.results_check = results_check;
    }

    public String getImagePath() {
        return source_path;
    }

    public void setImagePath(String source_path) {
        this.source_path = source_path;
    }

    public int getSource() {
        return source;
    }

    public void setSource(int source) {
        this.source = source;
    }

    public int getCameraRotated() {
        return camera_now;
    }

    public void setCameraRotated(int camera_now) {
        this.camera_now = camera_now;
    }

    public boolean getHasAnce() {
        return hasAnce;
    }

    public void setHasAnce(boolean hasAnce) {
        this.hasAnce = hasAnce;
    }
}
