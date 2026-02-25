package com.example.sample_apps.data;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import android_serialport_api.SampleSerialPort;

public class Rs232SerialDataSource {
    private RawDataListener listener;
    private SampleSerialPort rs232Port;
    private boolean connected = false;
    private Thread readThread;

    public void setListener(RawDataListener listener) {
        this.listener = listener;
    }

    public void connect(String portPath, int baudRate) throws Exception {
        disconnect();

        File device = new File(portPath);
        rs232Port = new SampleSerialPort(device, baudRate, 0);
        connected = true;
        notifyConnectionChanged(true);
        startReading();
        notifyStatus("RS232 Connected");
    }

    public void disconnect() {
        connected = false;
        notifyConnectionChanged(false);

        if (readThread != null) {
            readThread.interrupt();
            readThread = null;
        }

        try {
            if (rs232Port != null) {
                rs232Port.close();
                rs232Port = null;
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isConnected() {
        return connected;
    }

    private void startReading() {
        readThread = new Thread(() -> {
            try {
                InputStream in = rs232Port.getInputStream();
                byte[] bufferData = new byte[64];

                while (connected) {
                    int len = in.read(bufferData);
                    if (len == -1) {
                        throw new IOException("Stream closed");
                    }
                    if (len > 0) {
                        String incoming = new String(bufferData, 0, len);
                        notifyRawData(incoming);
                    }
                }
            } catch (Exception e) {
                notifyError("RS232 Disconnected");
                disconnect();
            }
        });
        readThread.start();
    }

    private void notifyRawData(String data) {
        if (listener != null) {
            listener.onRawData(data);
        }
    }

    private void notifyStatus(String message) {
        if (listener != null) {
            listener.onStatus(message);
        }
    }

    private void notifyError(String message) {
        if (listener != null) {
            listener.onError(message);
        }
    }

    private void notifyConnectionChanged(boolean isConnected) {
        if (listener != null) {
            listener.onConnectionChanged(isConnected);
        }
    }
}
