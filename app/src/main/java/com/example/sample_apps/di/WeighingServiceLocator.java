package com.example.sample_apps.di;

import android.content.Context;

import com.example.sample_apps.data.Rs232SerialDataSource;
import com.example.sample_apps.data.UsbSerialDataSource;
import com.example.sample_apps.data.WeightStreamParser;
import com.example.sample_apps.domain.WeighingRepository;
import com.example.sample_apps.domain.WeighingRepositoryImpl;

public class WeighingServiceLocator {
    private static WeighingRepository repository;

    public static synchronized WeighingRepository provideRepository(Context context) {
        if (repository == null) {
            UsbSerialDataSource usbDataSource = new UsbSerialDataSource(context);
            Rs232SerialDataSource rs232DataSource = new Rs232SerialDataSource();
            WeightStreamParser parser = new WeightStreamParser();
            repository = new WeighingRepositoryImpl(usbDataSource, rs232DataSource, parser);
        }
        return repository;
    }
}
