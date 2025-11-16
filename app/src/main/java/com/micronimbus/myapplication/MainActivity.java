package com.micronimbus.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Spinner carSpinner;
    private EditText carNameInput, descriptionInput, moneyInput;
    private DatePicker datePicker;
    private TimePicker timePicker;
    private Button addCarButton, addMaintenanceButton, viewDetailsButton, deleteCarButton;
    private ArrayAdapter<String> carAdapter;
    private ArrayList<String> carList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        carSpinner = findViewById(R.id.carSpinner);
        carNameInput = findViewById(R.id.carNameInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        moneyInput = findViewById(R.id.moneyInput);
        datePicker = findViewById(R.id.datePicker);
        timePicker = findViewById(R.id.timePicker);
        addCarButton = findViewById(R.id.addCarButton);
        addMaintenanceButton = findViewById(R.id.addMaintenanceButton);
        viewDetailsButton = findViewById(R.id.viewDetailsButton);
        deleteCarButton = findViewById(R.id.deleteCarButton);

        dbHelper = new DatabaseHelper(this);


        carList = dbHelper.getAllCars();
        carAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, carList);
        carAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        carSpinner.setAdapter(carAdapter);


        addCarButton.setOnClickListener(v -> {
            String carName = carNameInput.getText().toString();
            if (!carName.isEmpty()) {
                dbHelper.insertCar(carName);
                carList.clear();
                carList.addAll(dbHelper.getAllCars());
                carAdapter.notifyDataSetChanged();
                carNameInput.setText("");
                Toast.makeText(MainActivity.this, "Car added!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Please enter car name", Toast.LENGTH_SHORT).show();
            }
        });


        addMaintenanceButton.setOnClickListener(v -> {
            String description = descriptionInput.getText().toString();
            String money = moneyInput.getText().toString();
            int carId = Integer.parseInt(carSpinner.getSelectedItem().toString().split(":")[0]);
            int day = datePicker.getDayOfMonth();
            int month = datePicker.getMonth();
            int year = datePicker.getYear();
            int hour = timePicker.getHour();
            int minute = timePicker.getMinute();

            String date = year + "-" + (month + 1) + "-" + day;
            String time = hour + ":" + minute;

            if (!description.isEmpty() && !money.isEmpty()) {
                dbHelper.insertMaintenance(carId, description, date, time, money);
                Toast.makeText(MainActivity.this, "Maintenance added!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });


        viewDetailsButton.setOnClickListener(v -> {
            int carId = Integer.parseInt(carSpinner.getSelectedItem().toString().split(":")[0]);
            ArrayList<String> records = dbHelper.getMaintenanceRecordsByCarId(carId);


            TextView recordsTextView = findViewById(R.id.recordsTextView);


            recordsTextView.setText("");

            if (records.isEmpty()) {
                recordsTextView.setText("No maintenance records found.");
            } else {

                StringBuilder details = new StringBuilder();
                for (String record : records) {
                    details.append(record).append("\n\n");
                }


                recordsTextView.setText(details.toString());
            }


            recordsTextView.setVisibility(View.VISIBLE);
        });



        deleteCarButton.setOnClickListener(v -> {
            int carId = Integer.parseInt(carSpinner.getSelectedItem().toString().split(":")[0]);
            dbHelper.deleteCar(carId);
            carList.clear();
            carList.addAll(dbHelper.getAllCars());
            carAdapter.notifyDataSetChanged();
            Toast.makeText(MainActivity.this, "Car deleted!", Toast.LENGTH_SHORT).show();
        });
    }
}
