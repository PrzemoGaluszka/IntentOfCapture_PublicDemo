package lts.b2barchitecture.intentofcapture.data.models;

public class ScanData {

    private String stringData;
    private String symbologyType;
    private String scannerType;
    private String scanSource;
    private byte[] rawData;
    private String deliveryMethod;
    private long timestamp;
    private boolean isTestMode;

    public ScanData() {
    }

    // --- Getters ---

    public String getStringData() {
        return stringData;
    }

    public String getSymbologyType() {
        return symbologyType;
    }

    public String getScannerType() {
        return scannerType;
    }

    public String getScanSource() {
        return scanSource;
    }

    public byte[] getRawData() {
        return rawData;
    }

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isTestMode() {
        return isTestMode;
    }

    // --- Setters ---

    public void setStringData(String stringData) {
        this.stringData = stringData;
    }

    public void setSymbologyType(String symbologyType) {
        this.symbologyType = symbologyType;
    }

    public void setScannerType(String scannerType) {
        this.scannerType = scannerType;
    }

    public void setScanSource(String scanSource) {
        this.scanSource = scanSource;
    }

    public void setRawData(byte[] rawData) {
        this.rawData = rawData;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setTestMode(boolean testMode) {
        isTestMode = testMode;
    }

    @Override
    public String toString() {
        return "ScanData{" +
                "stringData='" + stringData + '\'' +
                ", symbologyType='" + symbologyType + '\'' +
                ", scannerType='" + scannerType + '\'' +
                ", scanSource='" + scanSource + '\'' +
                ", deliveryMethod='" + deliveryMethod + '\'' +
                ", timestamp=" + timestamp +
                ", isTestMode=" + isTestMode +
                '}';
    }
}
