package com.example.sample_apps.data;

public interface RawDataListener {
    void onRawData(String data);
    void onStatus(String message);
    void onError(String message);
    void onConnectionChanged(boolean connected);
}
