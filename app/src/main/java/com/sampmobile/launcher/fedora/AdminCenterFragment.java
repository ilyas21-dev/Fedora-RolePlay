package com.sampmobile.launcher.fedora;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public final class AdminCenterFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        LinearLayout content = FedoraCenterUi.createContent(requireContext());
        FedoraCenterUi.addPageHeader(requireContext(), content, "FEDORA CITY ROLEPLAY",
                "Administrator Center", "Operational tools are unavailable until a backend is configured.");

        LinearLayout access = FedoraCenterUi.addCard(requireContext(), content,
                "Administrator access", "LOCKED", true);
        FedoraCenterUi.addBody(requireContext(), access,
                "This client has no administrator session. The backend must authenticate the user and authorize every admin request; a local screen or role flag never grants access.");

        LinearLayout status = FedoraCenterUi.addCard(requireContext(), content,
                "Server status", "UNAVAILABLE", true);
        FedoraCenterUi.addBody(requireContext(), status,
                "Status and monitoring will load from the authenticated backend.");

        LinearLayout metrics = FedoraCenterUi.addCard(requireContext(), content,
                "System monitoring", null, false);
        FedoraCenterUi.addKeyValue(requireContext(), metrics, "CPU", "—");
        FedoraCenterUi.addKeyValue(requireContext(), metrics, "Memory", "—");
        FedoraCenterUi.addKeyValue(requireContext(), metrics, "Storage", "—");

        LinearLayout players = FedoraCenterUi.addCard(requireContext(), content,
                "Player management", null, false);
        FedoraCenterUi.addBody(requireContext(), players,
                "Player lookup and moderation actions require server-side authorization and an audit trail.");

        LinearLayout resources = FedoraCenterUi.addCard(requireContext(), content,
                "Resource management", null, false);
        FedoraCenterUi.addBody(requireContext(), resources,
                "Resource publishing will use HTTPS metadata and verified file hashes.");

        LinearLayout console = FedoraCenterUi.addCard(requireContext(), content,
                "Console and logs", null, false);
        FedoraCenterUi.addBody(requireContext(), console,
                "Future console access is read-only output from a documented backend API. This APK will not execute arbitrary Termux shell commands.");

        LinearLayout backups = FedoraCenterUi.addCard(requireContext(), content,
                "Backups", null, false);
        FedoraCenterUi.addBody(requireContext(), backups,
                "Backup status and restore workflows are unavailable until a secure backend API is designed.");

        return FedoraCenterUi.page(requireContext(), content);
    }
}
