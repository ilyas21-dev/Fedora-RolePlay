package com.sampmobile.launcher.fedora.api;

import java.util.List;

public interface PlayerApi {
    void getServerStatus(ApiCallback<ServerStatus> callback);
    void getAccount(PlayerSession session, ApiCallback<PlayerAccount> callback);
    void getAnnouncements(ApiCallback<List<Announcement>> callback);
    void getResources(ApiCallback<ResourceManifest> callback);
}
