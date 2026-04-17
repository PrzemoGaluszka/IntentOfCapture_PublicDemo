package lts.b2barchitecture.intentofcapture.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lts.b2barchitecture.intentofcapture.R;
import lts.b2barchitecture.intentofcapture.data.database.AppDatabase;
import lts.b2barchitecture.intentofcapture.services.ScanForegroundService;

public class SettingsFragment extends Fragment {

    private static final String TAG = "KnoxCaptureApp";
    private static final String PREF_FOREGROUND_SERVICE = "foreground_service_enabled";

    private SharedPreferences preferences;
    private AppDatabase database;
    private TextView serviceStatusText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        preferences = requireContext().getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE);
        database = AppDatabase.getInstance(requireContext());

        setupCheckboxes(view);
        setupServiceToggle(view);
        setupClearHistoryButton(view);
    }

    private void setupCheckboxes(View view) {
        CheckBox cbSymbology = view.findViewById(R.id.cb_symbology);
        CheckBox cbScanner = view.findViewById(R.id.cb_scanner);
        CheckBox cbSource = view.findViewById(R.id.cb_source);
        CheckBox cbRaw = view.findViewById(R.id.cb_raw);

        // Restore saved state
        cbSymbology.setChecked(preferences.getBoolean("show_symbology", false));
        cbScanner.setChecked(preferences.getBoolean("show_scanner", false));
        cbSource.setChecked(preferences.getBoolean("show_source", false));
        cbRaw.setChecked(preferences.getBoolean("show_raw", false));

        CompoundButton.OnCheckedChangeListener listener = (buttonView, isChecked) -> {
            SharedPreferences.Editor editor = preferences.edit();
            int id = buttonView.getId();
            if (id == R.id.cb_symbology) {
                editor.putBoolean("show_symbology", isChecked);
            } else if (id == R.id.cb_scanner) {
                editor.putBoolean("show_scanner", isChecked);
            } else if (id == R.id.cb_source) {
                editor.putBoolean("show_source", isChecked);
            } else if (id == R.id.cb_raw) {
                editor.putBoolean("show_raw", isChecked);
            }
            editor.apply();
        };

        cbSymbology.setOnCheckedChangeListener(listener);
        cbScanner.setOnCheckedChangeListener(listener);
        cbSource.setOnCheckedChangeListener(listener);
        cbRaw.setOnCheckedChangeListener(listener);
    }

    private void setupServiceToggle(View view) {
        SwitchCompat serviceSwitch = view.findViewById(R.id.switch_service);
        serviceStatusText = view.findViewById(R.id.text_service_status);

        boolean saved = preferences.getBoolean(PREF_FOREGROUND_SERVICE, false);
        serviceSwitch.setOnCheckedChangeListener(null);
        serviceSwitch.setChecked(saved);
        serviceSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Intent serviceIntent = new Intent(requireContext(), ScanForegroundService.class);
            if (isChecked) {
                requireContext().startForegroundService(serviceIntent);
                Log.d(TAG, "ScanForegroundService start requested");
            } else {
                requireContext().stopService(serviceIntent);
                Log.d(TAG, "ScanForegroundService stop requested");
            }
            preferences.edit().putBoolean(PREF_FOREGROUND_SERVICE, isChecked).apply();
            updateServiceStatus(isChecked);
        });
        updateServiceStatus(serviceSwitch.isChecked());
    }

    private void updateServiceStatus(boolean running) {
        if (serviceStatusText != null) {
            serviceStatusText.setText(running
                    ? getString(R.string.service_running)
                    : getString(R.string.service_not_running));
        }
    }

    private void setupClearHistoryButton(View view) {
        Button clearButton = view.findViewById(R.id.btn_clear_history);
        clearButton.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.clear_history_title))
                    .setMessage(getString(R.string.clear_history_message))
                    .setPositiveButton(getString(R.string.clear), (dialog, which) -> {
                        ExecutorService executor = Executors.newSingleThreadExecutor();
                        executor.execute(() -> {
                            database.scanDao().deleteAll();
                            Log.d(TAG, "Scan history cleared");
                        });
                        executor.shutdown();
                        Toast.makeText(requireContext(), getString(R.string.history_cleared), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .show();
        });
    }
}
