package model;

public class VitalSigns {
    private String recordID;
    private String consultationID;
    private double temperature;      // degrees Celsius
    private String bloodPressure;    // for example "120/80", so it is text not a number
    private int pulse;               // beats per minute
    private double weight;           // kilograms
    private double height;           // centimetres

    public VitalSigns(String recordID, String consultationID, double temperature,
                      String bloodPressure, int pulse, double weight, double height) {
        this.recordID = recordID;
        this.consultationID = consultationID;
        this.temperature = temperature;
        this.bloodPressure = bloodPressure;
        this.pulse = pulse;
        this.weight = weight;
        this.height = height;
    }

    public String getRecordID()       { return recordID; }
    public String getConsultationID() { return consultationID; }
    public double getTemperature()    { return temperature; }
    public String getBloodPressure()  { return bloodPressure; }
    public int getPulse()             { return pulse; }
    public double getWeight()         { return weight; }
    public double getHeight()         { return height; }

    // BMI uses height in metres and weight in kilograms.
    public double getBMI() {
        if (height <= 0) {
            return 0.0;
        }
        double metres = height / 100;
        return weight / (metres * metres);
    }
}
