package com.example.sample_apps.presentation;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sample_apps.di.WeighingServiceLocator;
import com.example.sample_apps.domain.WeighingListener;
import com.example.sample_apps.domain.WeighingRepository;

public class SecondViewModel extends AndroidViewModel {
    private final WeighingRepository repository;
    private final MutableLiveData<String> weight = new MutableLiveData<>("0.000");

    private final WeighingListener listener = new WeighingListener() {
        @Override
        public void onWeight(String newWeight) {
            weight.postValue(newWeight);
        }

        @Override
        public void onStatus(String message) {
            // No-op for second screen.
        }

        @Override
        public void onError(String message) {
            // No-op for second screen.
        }

        @Override
        public void onConnectionChanged(boolean connected) {
            // No-op for second screen.
        }
    };

    public SecondViewModel(@NonNull Application application) {
        super(application);
        repository = WeighingServiceLocator.provideRepository(application);
        repository.addListener(listener);
        weight.setValue(repository.getLastWeight());
    }

    public LiveData<String> getWeight() {
        return weight;
    }

    public void refreshWeight() {
        weight.postValue(repository.getLastWeight());
    }

    @Override
    protected void onCleared() {
        repository.removeListener(listener);
        super.onCleared();
    }
}
