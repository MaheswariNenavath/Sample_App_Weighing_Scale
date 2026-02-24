package com.example.sample_apps;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sample_apps.presentation.SecondViewModel;

public class SecondActivity extends AppCompatActivity {

    private TextView txtWeightSecond;
    private ImageButton btnRefreshSecond;
    private SecondViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_activity);

        txtWeightSecond = findViewById(R.id.txtWeightSecond);
        btnRefreshSecond = findViewById(R.id.btnRefreshSecond);

        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(SecondViewModel.class);

        viewModel.getWeight().observe(this, weight ->
                txtWeightSecond.setText("Live Weight: " + weight));

        btnRefreshSecond.setOnClickListener(v -> viewModel.refreshWeight());
    }
}
