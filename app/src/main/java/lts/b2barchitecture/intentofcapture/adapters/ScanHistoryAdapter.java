package lts.b2barchitecture.intentofcapture.adapters;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lts.b2barchitecture.intentofcapture.R;
import lts.b2barchitecture.intentofcapture.data.database.AppDatabase;
import lts.b2barchitecture.intentofcapture.data.models.ScanEntity;

public class ScanHistoryAdapter extends RecyclerView.Adapter<ScanHistoryAdapter.ViewHolder> {

    private List<ScanEntity> scanList = new ArrayList<>();
    private final Set<Long> expandedItems = new HashSet<>();
    private final AppDatabase database;
    private final Context context;
    private final SharedPreferences preferences;

    public interface OnItemDeletedListener {
        void onItemDeleted();
    }

    public ScanHistoryAdapter(Context context, AppDatabase database, SharedPreferences preferences) {
        this.context = context;
        this.database = database;
        this.preferences = preferences;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scan_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScanEntity scan = scanList.get(position);
        boolean isExpanded = expandedItems.contains(scan.getId());

        holder.timestampText.setText(formatTimestamp(scan.getTimestamp()));
        holder.stringDataText.setText(scan.getStringData());

        String summary = buildSummaryLine(scan);
        holder.summaryText.setText(summary);

        if (scan.isTestMode()) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FF9800"));
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE);
        }

        if (isExpanded) {
            holder.detailsLayout.setVisibility(View.VISIBLE);
            bindExpandedDetails(holder, scan);
        } else {
            holder.detailsLayout.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_ID) return;
            ScanEntity currentScan = scanList.get(currentPosition);
            if (expandedItems.contains(currentScan.getId())) {
                expandedItems.remove(currentScan.getId());
            } else {
                expandedItems.add(currentScan.getId());
            }
            notifyItemChanged(currentPosition);
        });

        holder.copyButton.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Scan Data", scan.getStringData());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show();
        });

        holder.deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete scan?")
                    .setMessage("Are you sure you want to delete this scan?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        ExecutorService executor = Executors.newSingleThreadExecutor();
                        executor.execute(() -> database.scanDao().delete(scan));
                        executor.shutdown();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void bindExpandedDetails(@NonNull ViewHolder holder, ScanEntity scan) {
        boolean showSymbology = preferences.getBoolean("show_symbology", false);
        boolean showScanner = preferences.getBoolean("show_scanner", false);
        boolean showSource = preferences.getBoolean("show_source", false);
        boolean showRaw = preferences.getBoolean("show_raw", false);

        holder.symbologyRow.setVisibility(showSymbology ? View.VISIBLE : View.GONE);
        holder.scannerRow.setVisibility(showScanner ? View.VISIBLE : View.GONE);
        holder.sourceRow.setVisibility(showSource ? View.VISIBLE : View.GONE);
        holder.rawDataRow.setVisibility(showRaw ? View.VISIBLE : View.GONE);

        holder.symbologyValue.setText(scan.getSymbologyType());
        holder.scannerValue.setText(scan.getScannerType());
        holder.sourceValue.setText(scan.getScanSource());
        holder.deliveryValue.setText(scan.getDeliveryMethod());

        String rawHex = scan.getRawDataHex();
        holder.rawDataValue.setText((rawHex != null && !rawHex.isEmpty()) ? rawHex : "N/A");
    }

    private String buildSummaryLine(ScanEntity scan) {
        return scan.getSymbologyType() + " | " + scan.getScannerType() + " | via " + scan.getDeliveryMethod();
    }

    @Override
    public int getItemCount() {
        return scanList.size();
    }

    public void updateData(List<ScanEntity> newList) {
        this.scanList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    private String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        return sdf.format(new Date(timestamp));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView timestampText;
        TextView stringDataText;
        TextView summaryText;
        LinearLayout detailsLayout;
        TextView symbologyRow;
        TextView symbologyValue;
        TextView scannerRow;
        TextView scannerValue;
        TextView sourceRow;
        TextView sourceValue;
        TextView deliveryValue;
        TextView rawDataRow;
        TextView rawDataValue;
        Button copyButton;
        Button deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            timestampText = itemView.findViewById(R.id.text_timestamp);
            stringDataText = itemView.findViewById(R.id.text_string_data);
            summaryText = itemView.findViewById(R.id.text_summary);
            detailsLayout = itemView.findViewById(R.id.layout_details);
            symbologyRow = itemView.findViewById(R.id.row_symbology);
            symbologyValue = itemView.findViewById(R.id.value_symbology);
            scannerRow = itemView.findViewById(R.id.row_scanner);
            scannerValue = itemView.findViewById(R.id.value_scanner);
            sourceRow = itemView.findViewById(R.id.row_source);
            sourceValue = itemView.findViewById(R.id.value_source);
            deliveryValue = itemView.findViewById(R.id.value_delivery);
            rawDataRow = itemView.findViewById(R.id.row_raw_data);
            rawDataValue = itemView.findViewById(R.id.value_raw_data);
            copyButton = itemView.findViewById(R.id.btn_copy);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
