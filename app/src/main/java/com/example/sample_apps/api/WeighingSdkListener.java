package com.example.sample_apps.api;

public interface WeighingSdkListener {
    void onWeight(String weight);
    void onStatus(String message);
    void onError(String message);
    void onConnectionChanged(boolean connected);
}
