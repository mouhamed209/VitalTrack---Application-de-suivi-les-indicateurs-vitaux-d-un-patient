package com.example.storedatarealtime;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;

public class ConsultDoctor extends AppCompatActivity {

    Button reserveButton;
    TextView resultTextView;
    TextView dateSelectionTextView;
    TextView timeSelectionTextView;

    // Variables to store reserved date and time
    String reservedDate = "";
    String reservedTime = "";

    // Firebase database reference
    FirebaseDatabase db;
    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consult_doctor);

        reserveButton = findViewById(R.id.buttonReserve);
        resultTextView = findViewById(R.id.resultTextView);
        dateSelectionTextView = findViewById(R.id.dateSelectionTextView);
        timeSelectionTextView = findViewById(R.id.timeSelectionTextView);

        // Initialize Firebase database reference
        db = FirebaseDatabase.getInstance();
        reference = db.getReference("Appointments");

        dateSelectionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        timeSelectionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePickerDialog();
            }
        });

        reserveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show reserved date and time in resultTextView
                if (!reservedDate.isEmpty() && !reservedTime.isEmpty()) {
                    String appointmentMessage = "You have an appointment on: " + reservedDate + " at " + reservedTime;
                    resultTextView.setText(appointmentMessage);
                    // Save appointment to Firebase
                    saveAppointmentToFirebase(appointmentMessage);
                } else {
                    Toast.makeText(ConsultDoctor.this, "Please select a date and time first", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }


    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        // Update TextView with the selected date
                        reservedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
                        dateSelectionTextView.setText(" " + reservedDate);
                    }
                }, year, month, dayOfMonth);
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        // Update TextView with the selected time
                        reservedTime = hourOfDay + ":" + minute;
                        timeSelectionTextView.setText(" " + reservedTime);
                    }
                }, hour, minute, false);
        timePickerDialog.show();
    }

    private void saveAppointmentToFirebase(String appointmentMessage) {
        // Create an Appointment object
        Appointment appointment = new Appointment(reservedDate, reservedTime, appointmentMessage);

        // Save to Firebase database
        reference.push().setValue(appointment).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(ConsultDoctor.this, "Appointment saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ConsultDoctor.this, "Failed to save appointment", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Appointment class to hold the data
    public static class Appointment {
        public String date;
        public String time;
        public String message;

        public Appointment() {
            // Default constructor required for calls to DataSnapshot.getValue(Appointment.class)
        }

        public Appointment(String date, String time, String message) {
            this.date = date;
            this.time = time;
            this.message = message;
        }
    }
}
