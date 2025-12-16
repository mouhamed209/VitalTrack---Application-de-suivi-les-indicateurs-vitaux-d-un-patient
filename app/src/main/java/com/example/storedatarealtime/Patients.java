package com.example.storedatarealtime;

public class Patients {
    private String systolicBloodPressure;
    private String diastolicBloodPressure;
    private String heartRate;
    private String bloodGlucoseLevel;

    // Existing constructor

    public Patients(String heartRate) {
        this.heartRate = heartRate;
    }

    public Patients(String heartRate, String systolicBloodPressure, String diastolicBloodPressure, String bloodGlucoseLevel) {
        this.heartRate = heartRate;
        this.systolicBloodPressure = systolicBloodPressure;
        this.diastolicBloodPressure = diastolicBloodPressure;
        this.bloodGlucoseLevel = bloodGlucoseLevel;
    }

    // New constructor for only blood pressure values
    public Patients(String systolicBloodPressure, String diastolicBloodPressure) {
        this.systolicBloodPressure = systolicBloodPressure;
        this.diastolicBloodPressure = diastolicBloodPressure;
    }

    // Getters and Setters
    public String getSystolicBloodPressure() {
        return systolicBloodPressure;
    }

    public void setSystolicBloodPressure(String systolicBloodPressure) {
        this.systolicBloodPressure = systolicBloodPressure;
    }

    public String getDiastolicBloodPressure() {
        return diastolicBloodPressure;
    }

    public void setDiastolicBloodPressure(String diastolicBloodPressure) {
        this.diastolicBloodPressure = diastolicBloodPressure;
    }

    public String getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(String heartRate) {
        this.heartRate = heartRate;
    }

    public String getBloodGlucoseLevel() {
        return bloodGlucoseLevel;
    }

    public void setBloodGlucoseLevel(String bloodGlucoseLevel) {
        this.bloodGlucoseLevel = bloodGlucoseLevel;
    }


}