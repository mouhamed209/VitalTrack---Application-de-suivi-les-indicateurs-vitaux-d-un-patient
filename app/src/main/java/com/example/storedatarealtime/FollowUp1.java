package com.example.storedatarealtime;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

public class FollowUp1 extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_follow_up);

        ImageButton image = findViewById(R.id.imageButton);
        image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

        ImageButton image2 = findViewById(R.id.imageButton2);
        image2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

        ImageButton image3 = findViewById(R.id.imageButton3);
        image3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

        ImageButton image4 = findViewById(R.id.imageButton4);
        image4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

        ImageButton image5 = findViewById(R.id.imageButton5);
        image5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

        ImageButton image6 = findViewById(R.id.imageButton6);
        image6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

        ImageButton image7 = findViewById(R.id.imageButton7);
        image7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FollowUp1.this, BloodPressure.class);
                startActivity(intent);
            }
        });

    }
}