package com.sampmobile.launcher.fedora.api;

public interface ApiCallback<T> {
    void onSuccess(T result);
    void onFailure(ApiFailure failure);
}
