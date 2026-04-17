package lts.b2barchitecture.intentofcapture.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lts.b2barchitecture.intentofcapture.data.database.AppDatabase;
import lts.b2barchitecture.intentofcapture.data.models.ScanData;
import lts.b2barchitecture.intentofcapture.data.models.ScanEntity;
import lts.b2barchitecture.intentofcapture.utils.KnoxIntentParser;

/**
 * Handles implicit broadcasts for {@link KnoxIntentParser#INTENT_OUTPUT_SCANNED_BUNDLE_LIST}
 * when Knox Capture uses the {@code Broadcast Intent} delivery option. Persisted rows use
 * {@code deliveryMethod = "Broadcast"}. Delivery via broadcast is deployment-dependent on some
 * Android builds; logs use tag {@code KnoxCaptureApp}.
 */
public class ScanBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "KnoxCaptureApp";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Knox must attach scanned_bundle_list; otherwise ignore silently.
        if (intent != null && intent.hasExtra(KnoxIntentParser.INTENT_OUTPUT_SCANNED_BUNDLE_LIST)) {
            Log.d(TAG, "Intent received via Broadcast");
            ScanData scanData = KnoxIntentParser.parseIntent(intent, "Broadcast");
            if (scanData != null) {
                if (scanData.isTestMode()) {
                    Log.w(TAG, "Scan received in TEST MODE");
                }
                Log.d(TAG, "Intent received via Broadcast, String Data: " + scanData.getStringData()
                        + ", Test Mode: " + scanData.isTestMode());

                AppDatabase database = AppDatabase.getInstance(context);
                ExecutorService executor = Executors.newSingleThreadExecutor();
                executor.execute(() -> {
                    ScanEntity entity = convertToEntity(scanData);
                    database.scanDao().insert(entity);
                    Log.d(TAG, "Scan saved to DB via Broadcast");
                });
                executor.shutdown();

                // Notify UI
                Intent updateIntent = new Intent("lts.b2barchitecture.intentofcapture.SCAN_RECEIVED");
                updateIntent.putExtra("delivery_method", scanData.getDeliveryMethod());
                LocalBroadcastManager.getInstance(context).sendBroadcast(updateIntent);
            }
        }
    }

    private ScanEntity convertToEntity(ScanData scanData) {
        ScanEntity entity = new ScanEntity();
        entity.setStringData(scanData.getStringData());
        entity.setSymbologyType(scanData.getSymbologyType());
        entity.setScannerType(scanData.getScannerType());
        entity.setScanSource(scanData.getScanSource());
        entity.setRawDataHex(KnoxIntentParser.bytesToHex(scanData.getRawData()));
        entity.setDeliveryMethod(scanData.getDeliveryMethod());
        entity.setTimestamp(scanData.getTimestamp());
        entity.setTestMode(scanData.isTestMode());
        return entity;
    }
}
