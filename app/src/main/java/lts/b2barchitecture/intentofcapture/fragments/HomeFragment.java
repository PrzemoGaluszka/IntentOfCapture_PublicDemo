package lts.b2barchitecture.intentofcapture.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import lts.b2barchitecture.intentofcapture.R;
import lts.b2barchitecture.intentofcapture.adapters.ScanHistoryAdapter;
import lts.b2barchitecture.intentofcapture.data.database.AppDatabase;

public class HomeFragment extends Fragment {

    private AppDatabase database;
    private ScanHistoryAdapter adapter;
    private TextView testModeBanner;
    private TextView lastScanText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        database = AppDatabase.getInstance(requireContext());

        testModeBanner = view.findViewById(R.id.banner_test_mode);
        lastScanText = view.findViewById(R.id.text_last_scan);

        SharedPreferences preferences = requireContext().getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE);
        adapter = new ScanHistoryAdapter(requireContext(), database, preferences);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_scan_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        observeData();
    }

    private void observeData() {
        database.scanDao().getAllScans().observe(getViewLifecycleOwner(), scans -> {
            if (scans != null) {
                adapter.updateData(scans);

                // Update last scan display
                if (!scans.isEmpty()) {
                    lastScanText.setText(scans.get(0).getStringData());
                    // Show test mode banner if last scan was in test mode
                    if (scans.get(0).isTestMode()) {
                        testModeBanner.setVisibility(View.VISIBLE);
                    } else {
                        testModeBanner.setVisibility(View.GONE);
                    }
                } else {
                    lastScanText.setText(getString(R.string.no_scan_yet));
                    testModeBanner.setVisibility(View.GONE);
                }
            }
        });
    }

}
