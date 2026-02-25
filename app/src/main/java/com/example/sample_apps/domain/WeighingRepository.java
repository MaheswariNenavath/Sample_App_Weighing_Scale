package com.example.sample_apps.domain;

public interface WeighingRepository {
    void connectUsb(int baudRate);
    void connectRs232(String portPath, int baudRate);
    void disconnect();
    void startUsbMonitoring();
    void stopUsbMonitoring();
    boolean isConnected();
    String getLastWeight();
    void addListener(WeighingListener listener);
    void removeListener(WeighingListener listener);
}
