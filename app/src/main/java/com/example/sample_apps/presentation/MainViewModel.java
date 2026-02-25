package com.example.sample_apps.presentation;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sample_apps.di.WeighingServiceLocator;
import com.example.sample_apps.domain.WeighingListener;
import com.example.sample_apps.domain.WeighingRepository;

public class MainViewModel extends AndroidViewModel {
    private final WeighingRepository repository;

    private final MutableLiveData<String> weight = new MutableLiveData<>("0.000");
    private final MutableLiveData<String> status = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> connected = new MutableLiveData<>(false);

    private final WeighingListener listener = new WeighingListener() {
        @Override
        public void onWeight(String newWeight) {
            weight.postValue(newWeight);
        }

        @Override
        public void onStatus(String message) {
            status.postValue(message);
        }

        @Override
        public void onError(String message) {
            error.postValue(message);
        }

        @Override
        public void onConnectionChanged(boolean isConnected) {
            connected.postValue(isConnected);
        }
    };

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = WeighingServiceLocator.provideRepository(application);
        repository.addListener(listener);
    }

    public LiveData<String> getWeight() {
        return weight;
    }

    public LiveData<String> getStatus() {
        return status;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> isConnected() {
        return connected;
    }

    public void connect(String portPath, int baudRate) {
        if ("/dev/ttyS0".equals(portPath)) {
            repository.connectUsb(baudRate);
        } else {
            repository.connectRs232(portPath, baudRate);
        }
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

    public void refreshWeight() {
        weight.postValue(repository.getLastWeight());
    }

    public void clearError() {
        error.postValue(null);
    }

    public void clearStatus() {
        status.postValue(null);
    }

    @Override
    protected void onCleared() {
        repository.removeListener(listener);
        super.onCleared();
    }
}
