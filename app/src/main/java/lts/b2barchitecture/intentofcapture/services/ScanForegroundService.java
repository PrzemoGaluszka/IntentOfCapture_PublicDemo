package lts.b2barchitecture.intentofcapture.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lts.b2barchitecture.intentofcapture.R;
import lts.b2barchitecture.intentofcapture.data.database.AppDatabase;
import lts.b2barchitecture.intentofcapture.data.models.ScanData;
import lts.b2barchitecture.intentofcapture.data.models.ScanEntity;
import lts.b2barchitecture.intentofcapture.utils.KnoxIntentParser;

/**
 * Foreground service for the Knox Capture path that uses {@code startForegroundService}.
 * Knox Capture must use the {@code Send via startForeground} delivery option. Scan intents are
 * persisted with {@code deliveryMethod = "Service"}. Logs use tag {@code KnoxCaptureApp}. A running
 * notification only keeps the process available; Knox must still emit a valid scan intent.
 */
public class ScanForegroundService extends Service {

    private static final String TAG = "KnoxCaptureApp";
    private static final String CHANNEL_ID = "scan_service_channel";
    private static final int NOTIFICATION_ID = 1001;

    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    @Override
    public void onCreate() {
        super.onCreate();
        database = AppDatabase.getInstance(this);
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification());
        Log.d(TAG, "ScanForegroundService started");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Knox must attach scanned_bundle_list; non-scan starts are treated as no-ops.
        if (intent != null && intent.hasExtra(KnoxIntentParser.INTENT_OUTPUT_SCANNED_BUNDLE_LIST)) {
            Log.d(TAG, "Intent received via Service");
            ScanData scanData = KnoxIntentParser.parseIntent(intent, "Service");
            if (scanData != null) {
                if (scanData.isTestMode()) {
                    Log.w(TAG, "Scan received in TEST MODE");
                }
                Log.d(TAG, "Intent received via Service, String Data: " + scanData.getStringData()
                        + ", Test Mode: " + scanData.isTestMode());
                saveScanToDatabase(scanData);
                sendBroadcastToUI(scanData);
            }
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopForeground(STOP_FOREGROUND_REMOVE);
        executor.shutdown();
        Log.d(TAG, "ScanForegroundService stopped");
    }

    private void saveScanToDatabase(ScanData scanData) {
        executor.execute(() -> {
            ScanEntity entity = convertToEntity(scanData);
            database.scanDao().insert(entity);
            Log.d(TAG, "Scan saved to DB via Service");
        });
    }

    private void sendBroadcastToUI(ScanData scanData) {
        Intent updateIntent = new Intent("lts.b2barchitecture.intentofcapture.SCAN_RECEIVED");
        updateIntent.putExtra("delivery_method", scanData.getDeliveryMethod());
        LocalBroadcastManager.getInstance(this).sendBroadcast(updateIntent);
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

    private Notification buildNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Knox Capture Ready")
                .setContentText("Listening for scan data...")
                .setSmallIcon(R.drawable.ic_barcode)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Knox Capture Service",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
