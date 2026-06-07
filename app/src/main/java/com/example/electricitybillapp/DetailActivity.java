package com.example.electricitybillapp;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private TextView textMonth, textUnits, textTotalCharges, textRebate, textFinalCost;
    private Button buttonEdit, buttonDelete, buttonBack;
    private DatabaseHelper databaseHelper;
    private long recordId;

    // Store current values
    private String currentMonth;
    private int currentUnits;
    private double currentTotalCharges;
    private double currentRebate;
    private double currentFinalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        setTitle("Bill Details");

        databaseHelper = new DatabaseHelper(this);

        recordId = getIntent().getLongExtra("record_id", -1);

        if (recordId == -1) {
            Toast.makeText(this, "Error loading record", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        textMonth = findViewById(R.id.textMonth);
        textUnits = findViewById(R.id.textUnits);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textRebate = findViewById(R.id.textRebate);
        textFinalCost = findViewById(R.id.textFinalCost);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonBack = findViewById(R.id.buttonBack);

        loadData();

        buttonEdit.setOnClickListener(v -> openEditDialog());
        buttonDelete.setOnClickListener(v -> confirmDelete());
        buttonBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        Cursor cursor = databaseHelper.getBillById(recordId);

        if (cursor != null && cursor.moveToFirst()) {
            currentMonth = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTH));
            currentUnits = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UNITS));
            currentTotalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TOTAL_CHARGES));
            currentRebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REBATE));
            currentFinalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FINAL_COST));

            textMonth.setText(currentMonth);
            textUnits.setText(currentUnits + " kWh");
            textTotalCharges.setText(String.format("RM %.2f", currentTotalCharges));
            textRebate.setText(String.format("%.0f%%", currentRebate));
            textFinalCost.setText(String.format("RM %.2f", currentFinalCost));

            cursor.close();
        }
    }

    private void openEditDialog() {
        // Inflate the dialog layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit, null);

        // Get all views from dialog
        Spinner spinnerMonth = dialogView.findViewById(R.id.dialogSpinnerMonth);
        EditText editUnits = dialogView.findViewById(R.id.dialogEditUnits);
        SeekBar seekBarRebate = dialogView.findViewById(R.id.dialogSeekBar);
        TextView textRebateValue = dialogView.findViewById(R.id.dialogRebateValue);

        // Setup month spinner
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(monthAdapter);

        // Set current month
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(currentMonth)) {
                spinnerMonth.setSelection(i);
                break;
            }
        }

        // Set current units
        editUnits.setText(String.valueOf(currentUnits));

        // Set current rebate
        seekBarRebate.setProgress((int) currentRebate);
        textRebateValue.setText((int) currentRebate + "%");

        // SeekBar listener to update the percentage text
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateValue.setText(progress + "%");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Create and show dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Bill");
        builder.setView(dialogView);

        builder.setPositiveButton("Update", (dialog, which) -> {
            // Get values from dialog
            String newMonth = months[spinnerMonth.getSelectedItemPosition()];

            String unitsText = editUnits.getText().toString().trim();
            if (unitsText.isEmpty()) {
                Toast.makeText(this, "Please enter units", Toast.LENGTH_SHORT).show();
                return;
            }
            int newUnits = Integer.parseInt(unitsText);
            if (newUnits < 1 || newUnits > 1000) {
                Toast.makeText(this, "Units must be between 1-1000", Toast.LENGTH_SHORT).show();
                return;
            }

            double newRebate = seekBarRebate.getProgress();

            // Calculate new charges
            double newTotalCharges = BillCalculator.calculateTotalCharges(newUnits);
            double newFinalCost = BillCalculator.calculateFinalCost(newTotalCharges, newRebate);

            // Update database
            int result = databaseHelper.updateBill(recordId, newMonth, newUnits,
                    newTotalCharges, newRebate, newFinalCost);

            if (result > 0) {
                Toast.makeText(this, "Updated successfully!", Toast.LENGTH_SHORT).show();
                // Refresh the displayed data
                currentMonth = newMonth;
                currentUnits = newUnits;
                currentTotalCharges = newTotalCharges;
                currentRebate = newRebate;
                currentFinalCost = newFinalCost;
                loadData();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    databaseHelper.deleteBill(recordId);
                    Toast.makeText(this, "Deleted successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}