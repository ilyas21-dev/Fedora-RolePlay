package com.sampmobile.launcher.fedora;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public final class PlayerCenterFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        LinearLayout content = FedoraCenterUi.createContent(requireContext());
        FedoraCenterUi.addPageHeader(requireContext(), content, "FEDORA CITY ROLEPLAY",
                "Player Center", "Your community hub for Fedora City RP.");

        LinearLayout status = FedoraCenterUi.addCard(requireContext(), content,
                "Server connection", "NOT CONFIGURED", true);
        FedoraCenterUi.addBody(requireContext(), status,
                "The game server and backend have not been connected yet. No server address or status is available.");

        LinearLayout account = FedoraCenterUi.addCard(requireContext(), content,
                "Player account", null, false);
        FedoraCenterUi.addBody(requireContext(), account,
                "Account creation and sign-in will be enabled after a real backend is configured. No password is collected or stored by this screen.");
        FedoraCenterUi.addDisabledAction(requireContext(), account, "Account services unavailable");

        LinearLayout news = FedoraCenterUi.addCard(requireContext(), content,
                "News and announcements", null, false);
        FedoraCenterUi.addBody(requireContext(), news,
                "No announcements are published. News will appear here when the backend is connected.");

        LinearLayout resources = FedoraCenterUi.addCard(requireContext(), content,
                "Resources", null, false);
        FedoraCenterUi.addBody(requireContext(), resources,
                "Verified resource downloads require a published HTTPS manifest with file sizes and SHA-256 hashes.");
        FedoraCenterUi.addBody(requireContext(), resources, "No active downloads");
        FedoraCenterUi.addDownloadProgressPlaceholder(requireContext(), resources);
        FedoraCenterUi.addDisabledAction(requireContext(), resources, "Downloads unavailable");

        LinearLayout serverInfo = FedoraCenterUi.addCard(requireContext(), content,
                "Server information", null, false);
        FedoraCenterUi.addKeyValue(requireContext(), serverInfo, "Address", "Not configured");
        FedoraCenterUi.addKeyValue(requireContext(), serverInfo, "Players", "—");
        FedoraCenterUi.addKeyValue(requireContext(), serverInfo, "Mode", "—");

        LinearLayout community = FedoraCenterUi.addCard(requireContext(), content,
                "Support and community", null, false);
        FedoraCenterUi.addBody(requireContext(), community,
                "Support, website, and community links will be shown here once their official addresses are provided.");

        return FedoraCenterUi.page(requireContext(), content);
    }
}
