package lts.b2barchitecture.intentofcapture.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import lts.b2barchitecture.intentofcapture.R;

/**
 * In-app Knox Capture setup steps, copy-to-clipboard helpers for configuration constants, and a
 * deep-link to the official Samsung Knox Capture documentation.
 */
public class InstructionsFragment extends Fragment {

    private static final String KNOX_DOCS_URL =
            "https://docs.samsungknox.com/admin/knox-capture/how-to-guides/use-intent-output/";

    private static final String INTENT_ACTION = "lts.b2barchitecture.intentofcapture.SCAN_ACTION";
    private static final String INTENT_CATEGORY = "android.intent.category.DEFAULT";
    private static final String PACKAGE_NAME = "lts.b2barchitecture.intentofcapture";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_instructions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button copyActionButton = view.findViewById(R.id.btn_copy_action);
        Button copyCategoryButton = view.findViewById(R.id.btn_copy_category);
        Button copyPackageButton = view.findViewById(R.id.btn_copy_package);
        Button openDocsButton = view.findViewById(R.id.btn_open_docs);

        copyActionButton.setOnClickListener(v -> copyToClipboard(INTENT_ACTION));
        copyCategoryButton.setOnClickListener(v -> copyToClipboard(INTENT_CATEGORY));
        copyPackageButton.setOnClickListener(v -> copyToClipboard(PACKAGE_NAME));

        openDocsButton.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(KNOX_DOCS_URL));
            startActivity(browserIntent);
        });
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager)
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Knox Config", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(requireContext(), getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show();
    }
}
