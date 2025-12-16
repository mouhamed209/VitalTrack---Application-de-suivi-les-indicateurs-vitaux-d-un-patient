package com.example.storedatarealtime;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class BloodPressure extends AppCompatActivity {

    EditText systolicBloodPressureInput, diastolicBloodPressureInput;
    TextView resultTextView;
    Button saveBtn, checkBtn, clearBtn, goDoctorBtn;
    String systolicBloodPressure, diastolicBloodPressure;
    FirebaseDatabase db;
    DatabaseReference reference;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    private static final String PREFS_NAME = "MyPrefsFile";
    private static final String TAG = "BloodPressureActivity";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_pressure);

        // Initialize views
        systolicBloodPressureInput = findViewById(R.id.systolicBloodPressure);
        diastolicBloodPressureInput = findViewById(R.id.diastolicBloodPressure);
        resultTextView = findViewById(R.id.resultTextView);
        saveBtn = findViewById(R.id.saveBtn);
        checkBtn = findViewById(R.id.checkBtn);
        clearBtn = findViewById(R.id.clearBtn);
        goDoctorBtn = findViewById(R.id.button);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Retrieve and set the data from SharedPreferences
        systolicBloodPressureInput.setText(sharedPreferences.getString("systolicBloodPressure", ""));
        diastolicBloodPressureInput.setText(sharedPreferences.getString("diastolicBloodPressure", ""));

        // Save button functionality
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                systolicBloodPressure = systolicBloodPressureInput.getText().toString();
                diastolicBloodPressure = diastolicBloodPressureInput.getText().toString();

                if (!systolicBloodPressure.isEmpty() && !diastolicBloodPressure.isEmpty()) {
                    try {
                        db = FirebaseDatabase.getInstance();
                        reference = db.getReference("Patients");
                        reference.child("SystolicBP").setValue(systolicBloodPressure);
                        reference.child("DiastolicBP").setValue(diastolicBloodPressure).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    editor.putString("systolicBloodPressure", systolicBloodPressure);
                                    editor.putString("diastolicBloodPressure", diastolicBloodPressure);
                                    editor.apply();

                                    boolean systolicBPNormal = isSystolicBPNormal(Integer.parseInt(systolicBloodPressure));
                                    boolean diastolicBPNormal = isDiastolicBPNormal(Integer.parseInt(diastolicBloodPressure));

                                    if (systolicBPNormal && diastolicBPNormal) {
                                        sendNotification("The patient has normal vital signs", "Both systolic and diastolic blood pressures are within normal range.");
                                    } else {
                                        sendNotification("The patient has abnormal vital signs", "At least one of systolic or diastolic blood pressures is outside normal range.");
                                    }

                                    Toast.makeText(BloodPressure.this, "Successfully updated", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(BloodPressure.this, "Update failed", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "Error saving data", e);
                        Toast.makeText(BloodPressure.this, "An error occurred: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BloodPressure.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Check button functionality
        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                systolicBloodPressure = systolicBloodPressureInput.getText().toString();
                diastolicBloodPressure = diastolicBloodPressureInput.getText().toString();

                if (!systolicBloodPressure.isEmpty() && !diastolicBloodPressure.isEmpty()) {
                    try {
                        int systolicBPValue = Integer.parseInt(systolicBloodPressure);
                        int diastolicBPValue = Integer.parseInt(diastolicBloodPressure);

                        if (isValidRange(systolicBPValue, diastolicBPValue)) {
                            boolean systolicBPNormal = isSystolicBPNormal(systolicBPValue);
                            boolean diastolicBPNormal = isDiastolicBPNormal(diastolicBPValue);

                            String result = "Results:\n";
                            result += "Systolic Blood Pressure: " + (systolicBPNormal ? "Normal" : (systolicBPValue > 120 ? "High" : "Low")) + "\n";
                            result += "Diastolic Blood Pressure: " + (diastolicBPNormal ? "Normal" : (diastolicBPValue > 80 ? "High" : "Low")) + "\n";

                            resultTextView.setText(result);
                        } else {
                            Toast.makeText(BloodPressure.this, "Enter valid number", Toast.LENGTH_SHORT).show();
                        }
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Invalid number format", e);
                        Toast.makeText(BloodPressure.this, "Enter valid number", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BloodPressure.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Clear button functionality
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                systolicBloodPressureInput.setText("");
                diastolicBloodPressureInput.setText("");
                resultTextView.setText("");
                editor.clear();
                editor.apply();
                Toast.makeText(BloodPressure.this, "Data cleared successfully", Toast.LENGTH_SHORT).show();
            }
        });

        // Go Doctor button functionality
        goDoctorBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BloodPressure.this, MainActivity3.class);
                startActivity(intent);
            }
        });
    }

    private void sendNotification(String title, String message) {
        String channelId = "channel_id";
        String channelName = "Channel Name";

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        notificationManager.notify(1, builder.build());
    }

    private boolean isValidRange(int systolicBP, int diastolicBP) {
        return systolicBP <= 200 && diastolicBP <= 150;
    }

    private boolean isSystolicBPNormal(int systolicBP) {
        return systolicBP >= 90 && systolicBP <= 120;
    }

    private boolean isDiastolicBPNormal(int diastolicBP) {
        return diastolicBP >= 60 && diastolicBP <= 80;
    }
}

