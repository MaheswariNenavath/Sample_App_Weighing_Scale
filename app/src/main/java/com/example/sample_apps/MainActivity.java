package com.example.sample_apps;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sample_apps.presentation.MainViewModel;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerPort, spinnerRate;
    private Button btnConnect, btnSave;
    private ImageButton btnRefresh;
    private TextView txtWeight;
    private MainViewModel viewModel;

    private final String[] ports = {
            "/dev/ttyS0",
            "/dev/ttyS1",
            "/dev/ttyS3",
            "/dev/ttyS5",
            "/dev/ttyS6",
            "/dev/ttyHS1"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerPort = findViewById(R.id.spinnerPort);
        spinnerRate = findViewById(R.id.spinnerRate);
        btnConnect = findViewById(R.id.btnConnect);
        btnSave = findViewById(R.id.btnSave);
        btnRefresh = findViewById(R.id.txtRefresh);
        txtWeight = findViewById(R.id.txtWeight);

        spinnerPort.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, ports));
        spinnerRate.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList(9600, 19200, 4800)));

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(MainViewModel.class);

        viewModel.getWeight().observe(this, weight ->
                txtWeight.setText("Weight: " + weight));

        viewModel.getStatus().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                viewModel.clearStatus();
            }
        });

        viewModel.getError().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                viewModel.clearError();
            }
        });

        btnConnect.setOnClickListener(v -> connectDevice());
        btnSave.setOnClickListener(v -> saveWeight());
        btnRefresh.setOnClickListener(v -> viewModel.refreshWeight());
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.startUsbMonitoring();
    }

    @Override
    protected void onStop() {
        viewModel.stopUsbMonitoring();
        super.onStop();
    }

    private void connectDevice() {
        String selectedPort = spinnerPort.getSelectedItem().toString();
        int selectedBaud = Integer.parseInt(spinnerRate.getSelectedItem().toString());
        viewModel.connect(selectedPort, selectedBaud);
    }

    private void saveWeight() {
        String weight = viewModel.getWeight().getValue();
        if (weight == null || weight.equals("0.000")) {
            Toast.makeText(this, "No weight to save", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this,
                "Saved Weight: " + weight + " Kg",
                Toast.LENGTH_LONG).show();

        Intent intent = new Intent(MainActivity.this, SecondActivity.class);
        startActivity(intent);
    }
}
