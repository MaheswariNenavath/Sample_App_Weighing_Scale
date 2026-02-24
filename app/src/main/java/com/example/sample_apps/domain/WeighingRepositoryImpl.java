package com.example.sample_apps.domain;

import com.example.sample_apps.data.RawDataListener;
import com.example.sample_apps.data.Rs232SerialDataSource;
import com.example.sample_apps.data.UsbSerialDataSource;
import com.example.sample_apps.data.WeightStreamParser;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class WeighingRepositoryImpl implements WeighingRepository, RawDataListener {
    private final UsbSerialDataSource usbDataSource;
    private final Rs232SerialDataSource rs232DataSource;
    private final WeightStreamParser parser;
    private final List<WeighingListener> listeners = new CopyOnWriteArrayList<>();

    private String lastWeight = "0.000";
    private boolean connected = false;

    public WeighingRepositoryImpl(
            UsbSerialDataSource usbDataSource,
            Rs232SerialDataSource rs232DataSource,
            WeightStreamParser parser
    ) {
        this.usbDataSource = usbDataSource;
        this.rs232DataSource = rs232DataSource;
        this.parser = parser;

        this.usbDataSource.setListener(this);
        this.rs232DataSource.setListener(this);
    }

    @Override
    public void connectUsb(int baudRate) {
        rs232DataSource.disconnect();
        usbDataSource.connect(baudRate);
    }

    @Override
    public void connectRs232(String portPath, int baudRate) {
        usbDataSource.disconnect();
        try {
            rs232DataSource.connect(portPath, baudRate);
        } catch (Exception e) {
            notifyError("Connection Failed: " + e.getMessage());
        }
    }

    @Override
    public void disconnect() {
        usbDataSource.disconnect();
        rs232DataSource.disconnect();
    }

    @Override
    public void startUsbMonitoring() {
        usbDataSource.startMonitoring();
    }

    @Override
    public void stopUsbMonitoring() {
        usbDataSource.stopMonitoring();
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public String getLastWeight() {
        return lastWeight;
    }

    @Override
    public void addListener(WeighingListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    @Override
    public void removeListener(WeighingListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    @Override
    public void onRawData(String data) {
        String parsed = parser.onData(data);
        if (parsed != null) {
            lastWeight = parsed;
            notifyWeight(parsed);
        }
    }

    @Override
    public void onStatus(String message) {
        notifyStatus(message);
    }

    @Override
    public void onError(String message) {
        notifyError(message);
    }

    @Override
    public void onConnectionChanged(boolean isConnected) {
        connected = isConnected;
        notifyConnectionChanged(isConnected);
    }

    private void notifyWeight(String weight) {
        for (WeighingListener listener : listeners) {
            listener.onWeight(weight);
        }
    }

    private void notifyStatus(String message) {
        for (WeighingListener listener : listeners) {
            listener.onStatus(message);
        }
    }

    private void notifyError(String message) {
        for (WeighingListener listener : listeners) {
            listener.onError(message);
        }
    }

    private void notifyConnectionChanged(boolean isConnected) {
        for (WeighingListener listener : listeners) {
            listener.onConnectionChanged(isConnected);
        }
    }
}
