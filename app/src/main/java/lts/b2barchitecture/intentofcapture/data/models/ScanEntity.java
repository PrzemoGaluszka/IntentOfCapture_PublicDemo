package lts.b2barchitecture.intentofcapture.data.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scan_history")
public class ScanEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "string_data")
    private String stringData;

    @ColumnInfo(name = "symbology_type")
    private String symbologyType;

    @ColumnInfo(name = "scanner_type")
    private String scannerType;

    @ColumnInfo(name = "scan_source")
    private String scanSource;

    @ColumnInfo(name = "raw_data_hex")
    private String rawDataHex;

    @ColumnInfo(name = "delivery_method")
    private String deliveryMethod;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    @ColumnInfo(name = "is_test_mode")
    private boolean isTestMode;

    // --- Getters ---

    public long getId() {
        return id;
    }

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

    public String getRawDataHex() {
        return rawDataHex;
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

    public void setId(long id) {
        this.id = id;
    }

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

    public void setRawDataHex(String rawDataHex) {
        this.rawDataHex = rawDataHex;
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
}
