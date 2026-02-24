package com.example.sample_apps.data;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.Build;

import com.hoho.android.usbserial.driver.Ch34xSerialDriver;
import com.hoho.android.usbserial.driver.FtdiSerialDriver;
import com.hoho.android.usbserial.driver.ProlificSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;
import com.hoho.android.usbserial.util.SerialInputOutputManager;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UsbSerialDataSource {
    private static final String ACTION_USB_PERMISSION =
            "com.example.sample_apps.USB_PERMISSION";

    private final Context appContext;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private RawDataListener listener;

    private UsbSerialPort usbSerialPort;
    private SerialInputOutputManager usbIoManager;
    private boolean connected = false;
    private boolean receiverRegistered = false;

    private int pendingBaudRate = 9600;

    public UsbSerialDataSource(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public void setListener(RawDataListener listener) {
        this.listener = listener;
    }

    public void startMonitoring() {
        if (receiverRegistered) {
            return;
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_USB_PERMISSION);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            appContext.registerReceiver(usbReceiver, filter);
        }
        receiverRegistered = true;
    }

    public void stopMonitoring() {
        if (!receiverRegistered) {
            return;
        }
        try {
            appContext.unregisterReceiver(usbReceiver);
        } catch (Exception ignored) {
        }
        receiverRegistered = false;
    }

    public void connect(int baudRate) {
        pendingBaudRate = baudRate;
        disconnect();

        UsbManager manager = (UsbManager) appContext.getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = manager.getDeviceList();

        if (deviceList.isEmpty()) {
            notifyError("No USB Device Found");
            return;
        }

        UsbDevice targetDevice = null;
        for (UsbDevice device : deviceList.values()) {
            UsbSerialDriver driver = UsbSerialProber.getDefaultProber().probeDevice(device);
            if (driver != null) {
                targetDevice = device;
                break;
            }
        }

        if (targetDevice == null) {
            notifyError("No Supported Serial Device Found");
            return;
        }

        if (!manager.hasPermission(targetDevice)) {
            PendingIntent permissionIntent =
                    PendingIntent.getBroadcast(
                            appContext,
                            0,
                            new Intent(ACTION_USB_PERMISSION),
                            PendingIntent.FLAG_IMMUTABLE
                    );
            manager.requestPermission(targetDevice, permissionIntent);
            return;
        }

        connectInternal(targetDevice, baudRate);
    }

    public void disconnect() {
        connected = false;
        notifyConnectionChanged(false);

        try {
            if (usbIoManager != null) {
                usbIoManager.stop();
                usbIoManager = null;
            }
        } catch (Exception ignored) {
        }

        try {
            if (usbSerialPort != null) {
                usbSerialPort.close();
                usbSerialPort = null;
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isConnected() {
        return connected;
    }

    private void connectInternal(UsbDevice device, int baudRate) {
        try {
            UsbManager manager = (UsbManager) appContext.getSystemService(Context.USB_SERVICE);
            UsbSerialDriver driver = UsbSerialProber.getDefaultProber().probeDevice(device);

            if (driver == null) {
                int vendorId = device.getVendorId();
                int productId = device.getProductId();

                if (vendorId == 0x1A86 && productId == 0x7523) {
                    driver = new Ch34xSerialDriver(device);
                } else if (vendorId == 0x0403 && productId == 0x6001) {
                    driver = new FtdiSerialDriver(device);
                } else if (vendorId == 0x067B && productId == 0x2303) {
                    driver = new ProlificSerialDriver(device);
                } else {
                    notifyError("Unsupported USB Device VID:" + vendorId + " PID:" + productId);
                    return;
                }
            }

            UsbDeviceConnection connection = manager.openDevice(device);
            if (connection == null) {
                notifyError("Cannot open USB connection");
                return;
            }

            usbSerialPort = driver.getPorts().get(0);
            usbSerialPort.open(connection);
            usbSerialPort.setParameters(
                    baudRate,
                    8,
                    UsbSerialPort.STOPBITS_1,
                    UsbSerialPort.PARITY_NONE
            );

            startUsbReading();
            connected = true;
            notifyConnectionChanged(true);
            notifyStatus("USB Connected");
        } catch (Exception e) {
            notifyError("USB Error: " + e.getMessage());
        }
    }

    private void startUsbReading() {
        if (usbSerialPort == null) {
            return;
        }

        usbIoManager = new SerialInputOutputManager(
                usbSerialPort,
                new SerialInputOutputManager.Listener() {
                    @Override
                    public void onNewData(byte[] data) {
                        String incoming = new String(data);
                        notifyRawData(incoming);
                    }

                    @Override
                    public void onRunError(Exception e) {
                        notifyError("USB Disconnected");
                        disconnect();
                    }
                });

        executor.submit(usbIoManager);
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

    private final BroadcastReceiver usbReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    String action = intent.getAction();

                    if (ACTION_USB_PERMISSION.equals(action)) {
                        UsbDevice device =
                                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                        if (intent.getBooleanExtra(
                                UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            if (device != null) {
                                connectInternal(device, pendingBaudRate);
                            }
                        } else {
                            notifyError("USB Permission Denied");
                        }
                    } else if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                        notifyStatus("USB Disconnected");
                        disconnect();
                    } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                        notifyStatus("USB Connected");
                        connect(pendingBaudRate);
                    }
                }
            };
}
