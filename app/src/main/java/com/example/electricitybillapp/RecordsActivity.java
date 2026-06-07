package com.example.electricitybillapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class RecordsActivity extends AppCompatActivity {

    private ListView listViewRecords;
    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        setTitle("Bill Records");

        databaseHelper = new DatabaseHelper(this);
        listViewRecords = findViewById(R.id.listViewRecords);

        //load data
        loadRecords();

        //set item click listener
        listViewRecords.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                //open details activity with the record ID
                Intent intent = new Intent(RecordsActivity.this, DetailActivity.class);
                intent.putExtra("record_id", id);
                startActivity(intent);
            }
        });
    }

    private void loadRecords() {
        Cursor cursor = databaseHelper.getAllBills();

        //define which columns to display
        String[] from = {DatabaseHelper.COLUMN_MONTH, DatabaseHelper.COLUMN_FINAL_COST};
        int[] to = {android.R.id.text1, android.R.id.text2};

        //create adapter
        adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                cursor,
                from,
                to,
                0
        );
        // Add ViewBinder to format the final cost with RM
        adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                if (columnIndex == cursor.getColumnIndex(DatabaseHelper.COLUMN_FINAL_COST)) {
                    TextView textView = (TextView) view;
                    double cost = cursor.getDouble(columnIndex);
                    textView.setText(String.format("RM %.2f", cost));
                    return true;
                }
                return false;
            }
        });

        listViewRecords.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        //refresh list when returning from detail
        Cursor newCursor = databaseHelper.getAllBills();
        adapter.changeCursor(newCursor);
    }

}
