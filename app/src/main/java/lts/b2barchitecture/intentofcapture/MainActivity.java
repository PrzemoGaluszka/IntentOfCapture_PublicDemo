package lts.b2barchitecture.intentofcapture;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lts.b2barchitecture.intentofcapture.data.database.AppDatabase;
import lts.b2barchitecture.intentofcapture.data.models.ScanData;
import lts.b2barchitecture.intentofcapture.data.models.ScanEntity;
import lts.b2barchitecture.intentofcapture.services.ScanForegroundService;
import lts.b2barchitecture.intentofcapture.utils.KnoxIntentParser;

/**
 * Host activity for the drawer UI and the Knox Capture delivery path that uses
 * {@code startActivity}. Knox Capture must use the {@code Send via startActivity} delivery option
 * for intents to reach this component. Parsed scans are persisted with {@code deliveryMethod = "Activity"}
 * for diagnostics (logcat tag {@code KnoxCaptureApp}, Home history). This class does not substitute for Knox
 * profile or scan pipeline issues upstream.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "KnoxCaptureApp";
    private static final int REQUEST_NOTIFICATION_PERMISSION = 100;
    private static final String PREF_FOREGROUND_SERVICE = "foreground_service_enabled";

    private DrawerLayout drawerLayout;
    private AppBarConfiguration appBarConfiguration;
    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = AppDatabase.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);

        NavController navController = getNavController();

        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,
                R.id.nav_settings,
                R.id.nav_instructions
        ).setOpenableLayout(drawerLayout).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        requestNotificationPermission();

        restoreForegroundServiceIfEnabled();

        // Handle intent if app was launched directly by Knox Capture
        handleIntent(getIntent());
    }

    private void restoreForegroundServiceIfEnabled() {
        SharedPreferences preferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        boolean enabled = preferences.getBoolean(PREF_FOREGROUND_SERVICE, false);
        if (enabled) {
            startForegroundService(new Intent(this, ScanForegroundService.class));
            Log.d(TAG, "ScanForegroundService restarted from saved preference");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        // Knox must attach scanned_bundle_list; intents without it are ignored silently.
        if (intent != null && intent.hasExtra(KnoxIntentParser.INTENT_OUTPUT_SCANNED_BUNDLE_LIST)) {
            Log.d(TAG, "Intent received via Activity");
            ScanData scanData = KnoxIntentParser.parseIntent(intent, "Activity");
            if (scanData != null) {
                if (scanData.isTestMode()) {
                    Log.w(TAG, "Scan received in TEST MODE");
                }
                Log.d(TAG, "Intent received via Activity, String Data: " + scanData.getStringData()
                        + ", Test Mode: " + scanData.isTestMode());
                saveScanToDatabase(scanData);
            }
        }
    }

    public void saveScanToDatabase(ScanData scanData) {
        executor.execute(() -> {
            ScanEntity entity = convertToEntity(scanData);
            database.scanDao().insert(entity);
            Log.d(TAG, "Scan saved to DB via " + scanData.getDeliveryMethod());
        });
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

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(getNavController(), appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    /**
     * FragmentContainerView does not expose a NavController to
     * {@code Navigation.findNavController(Activity, int)} in {@code onCreate} before the host
     * fragment is ready. Resolve the controller from {@link NavHostFragment} instead.
     */
    private NavController getNavController() {
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHost == null) {
            throw new IllegalStateException("NavHostFragment not found for R.id.nav_host_fragment");
        }
        return navHost.getNavController();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION
                );
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
