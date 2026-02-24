package com.example.sample_apps.domain;

public interface WeighingListener {
    void onWeight(String weight);
    void onStatus(String message);
    void onError(String message);
    void onConnectionChanged(boolean connected);
}
