package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editTextUnits;
    private SeekBar seekBarRebate;
    private TextView textRebateValue, textTotalCharges, textFinalCost;
    private Button buttonCalculate, buttonSave, buttonViewRecords, buttonAbout;
    private DatabaseHelper databaseHelper;

    private double currentTotalCharges = 0;
    private double currentFinalCost = 0;
    private int currentUnits = 0;
    private double currentRebate = 0;
    private String selectedMonth = "";

    //array for month
    private String[] months = {
            "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        //title bar
        setTitle("Electricity Bill Calculator");

        //database helper initialize
        databaseHelper = new DatabaseHelper(this);

        //views
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonViewRecords = findViewById(R.id.buttonViewRecords);
        buttonAbout = findViewById(R.id.buttonAbout);

        //month spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(monthAdapter);

        //setup rebate seekbar
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                textRebateValue.setText(progress + "%");
                currentRebate = progress;
                //auto recalculate if have units
                //if(currentUnits > 0) {
                 //   calculateBill();
                //}
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        //calculate button click
        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        //save button click
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveToDatabase();
            }
        });

        //view records button click
        buttonViewRecords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RecordsActivity.class);
                startActivity(intent);
            }
        });

        //about button click
        buttonAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void calculateBill() {
        //get month
        selectedMonth = months[spinnerMonth.getSelectedItemPosition()];

        //get units
        String unitsText = editTextUnits.getText().toString().trim();

        //validation
        if (unitsText.isEmpty()) {
            editTextUnits.setError("Please enter electricity units");
            Toast.makeText(this, "Please enter electricity units (1 - 1000 kWh)", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUnits = Integer.parseInt(unitsText);

        if (currentUnits < 1 || currentUnits > 1000) {
            editTextUnits.setError("Units must be between 1 and 1000");
            Toast.makeText(this, "Units must be between 1 and 1000 kWh", Toast.LENGTH_SHORT).show();
            return;
        }

        //calculate total charges
        currentTotalCharges = BillCalculator.calculateTotalCharges(currentUnits);

        //calculate final cost with rebate
        currentFinalCost = BillCalculator.calculateFinalCost(currentTotalCharges, currentRebate);

        //display results
        textTotalCharges.setText(String.format("RM %.2f", currentTotalCharges));
        textFinalCost.setText(String.format("RM %.2f", currentFinalCost));

        //show success message
        Toast.makeText(this, "Calculation completed", Toast.LENGTH_SHORT).show();
    }

    private void saveToDatabase() {
        //check calculation has been done or not
        if (currentUnits == 0) {
            Toast.makeText(this, "Please calculate first before saving", Toast.LENGTH_SHORT).show();
            return;
        }

        //save to database
        long result = databaseHelper.insertBill(selectedMonth, currentUnits, currentTotalCharges, currentRebate, currentFinalCost);

        if(result != -1) {
            Toast.makeText(this, "Bill Saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failes to save bill", Toast.LENGTH_SHORT).show();
        }
    }
}