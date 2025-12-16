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

import com.example.storedatarealtime.databinding.ActivityMainBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;

    String heartRate;
    FirebaseDatabase db;
    DatabaseReference reference;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    private static final String PREFS_NAME = "MyPrefsFile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Retrieve and set the data from SharedPreferences
        binding.heartRate.setText(sharedPreferences.getString("heartRate", ""));

        binding.saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                heartRate = binding.heartRate.getText().toString();

                if (!heartRate.isEmpty()) {
                    Patients patients = new Patients(heartRate);
                    db = FirebaseDatabase.getInstance();
                    reference = db.getReference("Patients");
                    reference.child(heartRate).setValue(patients).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                // Save data to SharedPreferences
                                editor.putString("heartRate", heartRate);
                                editor.apply();

                                // Check if patient's heart rate is normal
                                boolean heartRateNormal = isHeartRateNormal(Integer.parseInt(heartRate));

                                if (heartRateNormal) {
                                    sendNotification("The patient has normal vital signs", "Heart rate is within normal range.");
                                } else {
                                    sendNotification("The patient has abnormal vital signs", "Heart rate is outside normal range.");
                                }

                                Toast.makeText(MainActivity.this, "Successfully updated", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(MainActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } else {
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                heartRate = binding.heartRate.getText().toString();

                if (!heartRate.isEmpty()) {
                    try {
                        int heartRateValue = Integer.parseInt(heartRate);

                        if (isValidRange(heartRateValue)) {
                            boolean heartRateNormal = isHeartRateNormal(heartRateValue);

                            String result = "Results:\n";
                            result += "Heart Rate: " + (heartRateNormal ? "Normal" : (heartRateValue > 100 ? "High" : "Low")) + "\n";

                            binding.resultTextView.setText(result);
                        } else {
                            Toast.makeText(MainActivity.this, "Enter valid number", Toast.LENGTH_SHORT).show();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(MainActivity.this, "Enter valid number", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Clear button functionality
        binding.clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear EditText fields
                binding.heartRate.setText("");

                // Clear resultTextView
                binding.resultTextView.setText("");

                // Clear SharedPreferences
                editor.clear();
                editor.apply();

                // Inform the user that data has been cleared
                Toast.makeText(MainActivity.this, "Data cleared successfully", Toast.LENGTH_SHORT).show();
            }
        });

        // Go Doctor button functionality
        binding.button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to MainActivity1
                Intent intent = new Intent(MainActivity.this, MainActivity3.class);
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

    private boolean isValidRange(int heartRate) {
        return heartRate <= 200;
    }

    private boolean isHeartRateNormal(int heartRate) {
        return heartRate >= 60 && heartRate <= 100;
    }
}
