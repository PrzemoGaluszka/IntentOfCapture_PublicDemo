package lts.b2barchitecture.intentofcapture.utils;

import android.content.Intent;
import android.os.Bundle;

import java.util.ArrayList;

import lts.b2barchitecture.intentofcapture.data.models.ScanData;

public class KnoxIntentParser {

    public static final String SCAN_ACTION = "lts.b2barchitecture.intentofcapture.SCAN_ACTION";
    public static final String KEY_INTENT_TEST_MODE = "intent_in_testmode";
    public static final String INTENT_OUTPUT_SCANNED_BUNDLE_LIST = "com.samsung.smartscan.scanned_bundle_list";
    public static final String INTENT_OUTPUT_UNPROCESSED_RAW_DATA = "com.samsung.smartscan.unprocessed_raw_data";
    public static final String INTENT_OUTPUT_UNPROCESSED_STRING_DATA = "com.samsung.smartscan.unprocessed_string_data";
    public static final String INTENT_OUTPUT_SYMBOLOGY_TYPE = "com.samsung.smartscan.symblogy_type";
    public static final String INTENT_OUTPUT_SCAN_SOURCE = "com.samsung.smartscan.scan_source";
    public static final String INTENT_OUTPUT_SCANNER_TYPE = "com.samsung.smartscan.scanner_type";

    /**
     * Parses an Intent from Knox Capture into a {@link ScanData} object.
     *
     * @param intent the intent from Knox Capture (must include scan extras for meaningful fields)
     * @param deliveryMethod which app entry point handled the intent: {@code "Activity"},
     *                        {@code "Service"}, or {@code "Broadcast"} - set by the receiving
     *                        component, not read from Knox metadata; stored for verification in DB/UI
     * @return populated {@link ScanData}, or {@code null} if {@code intent} is {@code null}
     */
    public static ScanData parseIntent(Intent intent, String deliveryMethod) {
        if (intent == null) {
            return null;
        }

        ScanData scanData = new ScanData();
        scanData.setDeliveryMethod(deliveryMethod);
        scanData.setTimestamp(System.currentTimeMillis());

        boolean testMode = intent.getBooleanExtra(KEY_INTENT_TEST_MODE, false);
        scanData.setTestMode(testMode);

        ArrayList<Bundle> bundleList = intent.getParcelableArrayListExtra(INTENT_OUTPUT_SCANNED_BUNDLE_LIST);

        if (bundleList != null && !bundleList.isEmpty()) {
            Bundle firstBundle = bundleList.get(0);

            // Decoded string data — the primary barcode/QR content
            ArrayList<String> stringDataList = firstBundle.getStringArrayList(INTENT_OUTPUT_UNPROCESSED_STRING_DATA);
            if (stringDataList != null && !stringDataList.isEmpty()) {
                scanData.setStringData(stringDataList.get(0));
            } else {
                scanData.setStringData("Unknown");
            }

            scanData.setSymbologyType(firstBundle.getString(INTENT_OUTPUT_SYMBOLOGY_TYPE, "Unknown"));
            scanData.setScannerType(firstBundle.getString(INTENT_OUTPUT_SCANNER_TYPE, "Unknown"));
            scanData.setScanSource(firstBundle.getString(INTENT_OUTPUT_SCAN_SOURCE, "Unknown"));

            byte[] rawData = firstBundle.getByteArray(INTENT_OUTPUT_UNPROCESSED_RAW_DATA);
            if (rawData != null) {
                scanData.setRawData(rawData);
            }
        } else {
            scanData.setStringData("Unknown");
            scanData.setSymbologyType("Unknown");
            scanData.setScannerType("Unknown");
            scanData.setScanSource("Unknown");
        }

        return scanData;
    }

    /**
     * Converts a byte array to a readable hex string (e.g., "0x31 0x32 0x33").
     */
    public static String bytesToHex(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("0x%02X ", b));
        }
        return sb.toString().trim();
    }
}
