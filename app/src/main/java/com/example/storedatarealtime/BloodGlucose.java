package com.example.storedatarealtime;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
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

public class BloodGlucose extends AppCompatActivity {

    EditText bloodGlucoseLevelInput;
    TextView resultTextView;
    Button saveBtn, checkBtn, clearBtn, goDoctorBtn;

    String bloodGlucoseLevel;
    FirebaseDatabase db;
    DatabaseReference reference;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    private static final String PREFS_NAME = "MyPrefsFile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_glucose);

        // Initialize views
        bloodGlucoseLevelInput = findViewById(R.id.bloodGlucoseLevel);
        resultTextView = findViewById(R.id.resultTextView);
        saveBtn = findViewById(R.id.saveBtn);
        checkBtn = findViewById(R.id.checkBtn);
        clearBtn = findViewById(R.id.clearBtn);
        goDoctorBtn = findViewById(R.id.button);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Retrieve and set the data from SharedPreferences
        bloodGlucoseLevelInput.setText(sharedPreferences.getString("bloodGlucoseLevel", ""));

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bloodGlucoseLevel = bloodGlucoseLevelInput.getText().toString();

                if (!bloodGlucoseLevel.isEmpty()) {
                    Patients patients = new Patients(bloodGlucoseLevel);
                    db = FirebaseDatabase.getInstance();
                    reference = db.getReference("Patients");
                    reference.child(bloodGlucoseLevel).setValue(patients).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Save data to SharedPreferences
                                editor.putString("bloodGlucoseLevel", bloodGlucoseLevel);
                                editor.apply();

                                // Check if patient's blood glucose level is normal
                                boolean bloodGlucoseNormal = isBloodGlucoseNormal(Integer.parseInt(bloodGlucoseLevel));

                                if (bloodGlucoseNormal) {
                                    sendNotification("The patient has normal vital signs", "Blood glucose level is within normal range.");
                                } else {
                                    sendNotification("The patient has abnormal vital signs", "Blood glucose level is outside normal range.");
                                }

                                Toast.makeText(BloodGlucose.this, "Successfully updated", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(BloodGlucose.this, "Update failed", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } else {
                    Toast.makeText(BloodGlucose.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bloodGlucoseLevel = bloodGlucoseLevelInput.getText().toString();

                if (!bloodGlucoseLevel.isEmpty()) {
                    try {
                        int bloodGlucoseValue = Integer.parseInt(bloodGlucoseLevel);

                        if (isValidRange(bloodGlucoseValue)) {
                            boolean bloodGlucoseNormal = isBloodGlucoseNormal(bloodGlucoseValue);

                            String result = "Results:\n";
                            result += "Blood Glucose Level: " + (bloodGlucoseNormal ? "Normal" : (bloodGlucoseValue > 140 ? "High" : "Low")) + "\n";

                            resultTextView.setText(result);
                        } else {
                            Toast.makeText(BloodGlucose.this, "Enter valid number", Toast.LENGTH_SHORT).show();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(BloodGlucose.this, "Enter valid number", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BloodGlucose.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Clear button functionality
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear EditText fields
                bloodGlucoseLevelInput.setText("");

                // Clear resultTextView
                resultTextView.setText("");

                // Clear SharedPreferences
                editor.clear();
                editor.apply();

                // Inform the user that data has been cleared
                Toast.makeText(BloodGlucose.this, "Data cleared successfully", Toast.LENGTH_SHORT).show();
            }
        });

        // Go Doctor button functionality
        goDoctorBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to MainActivity1
                Intent intent = new Intent(BloodGlucose.this, MainActivity3.class);
                startActivity(intent);
            }
        });
    }

    private void sendNotification(String title, String message) {
        // Notification Channel ID and Name
        String channelId = "channel_id";
        String channelName = "Channel Name";

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Check if the Android version is greater or equal to Oreo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create a Notification Channel
            NotificationChannel channel = new NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        // Create a Notification Builder
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        // Show the notification
        notificationManager.notify(1, builder.build());
    }

    private boolean isValidRange(int bloodGlucose) {
        return bloodGlucose <= 200;
    }

    private boolean isBloodGlucoseNormal(int bloodGlucose) {
        return bloodGlucose >= 70 && bloodGlucose <= 140;
    }
}
