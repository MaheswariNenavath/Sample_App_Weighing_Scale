package com.example.sample_apps.api;

import android.content.Context;

import com.example.sample_apps.di.WeighingServiceLocator;
import com.example.sample_apps.domain.WeighingListener;
import com.example.sample_apps.domain.WeighingRepository;

public final class WeighingSdk {
    private static volatile WeighingSdk instance;

    private final WeighingRepository repository;
    private WeighingSdkListener sdkListener;

    private final WeighingListener internalListener = new WeighingListener() {
        @Override
        public void onWeight(String weight) {
            if (sdkListener != null) {
                sdkListener.onWeight(weight);
            }
        }

        @Override
        public void onStatus(String message) {
            if (sdkListener != null) {
                sdkListener.onStatus(message);
            }
        }

        @Override
        public void onError(String message) {
            if (sdkListener != null) {
                sdkListener.onError(message);
            }
        }

        @Override
        public void onConnectionChanged(boolean connected) {
            if (sdkListener != null) {
                sdkListener.onConnectionChanged(connected);
            }
        }
    };

    private WeighingSdk(Context context) {
        repository = WeighingServiceLocator.provideRepository(context);
        repository.addListener(internalListener);
    }

    public static WeighingSdk getInstance(Context context) {
        if (instance == null) {
            synchronized (WeighingSdk.class) {
                if (instance == null) {
                    instance = new WeighingSdk(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public void setListener(WeighingSdkListener listener) {
        this.sdkListener = listener;
    }

    public void connectUsb(int baudRate) {
        repository.connectUsb(baudRate);
    }

    public void connectRs232(String portPath, int baudRate) {
        repository.connectRs232(portPath, baudRate);
    }

    public void disconnect() {
        repository.disconnect();
    }

    public void startUsbMonitoring() {
        repository.startUsbMonitoring();
    }

    public void stopUsbMonitoring() {
        repository.stopUsbMonitoring();
    }

    public boolean isConnected() {
        return repository.isConnected();
    }

    public String getLastWeight() {
        return repository.getLastWeight();
    }

    public void release() {
        repository.removeListener(internalListener);
        sdkListener = null;
    }
}
