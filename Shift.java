package model;

import java.util.ArrayList;
import service.Validator;

public class Shift {
    public static final int SLOT_MINUTES = 30;

    private String shiftID;
    private String doctorID;
    private String shiftDate;    // yyyy-MM-dd
    private String startTime;    // HH:mm
    private String endTime;      // HH:mm
    private String roomID;       // may be empty if no room is assigned yet

    public Shift(String shiftID, String doctorID, String shiftDate,
                 String startTime, String endTime, String roomID) {
        this.shiftID = shiftID;
        this.doctorID = doctorID;
        this.shiftDate = shiftDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomID = roomID;
    }

    public String getShiftID()   { return shiftID; }
    public String getDoctorID()  { return doctorID; }
    public String getShiftDate() { return shiftDate; }
    public String getStartTime() { return startTime; }
    public String getEndTime()   { return endTime; }
    public String getRoomID()    { return roomID; }

    public ArrayList<String> generateSlots(int minutes) {
        ArrayList<String> slots = new ArrayList<>();

        if (minutes <= 0) {
            return slots;
        }
        if (!Validator.isValidTime(startTime) || !Validator.isValidTime(endTime)) {
            return slots;
        }

        int start = toMinutes(startTime);
        int end = toMinutes(endTime);

        if (end <= start) {
            return slots;
        }

        int current = start;
        while (current + minutes <= end) {
            slots.add(toTimeText(current));
            current = current + minutes;
        }

        return slots;
    }

    public boolean coversTime(String time) {
        if (!Validator.isValidTime(time)) {
            return false;
        }
        if (!Validator.isValidTime(startTime) || !Validator.isValidTime(endTime)) {
            return false;
        }

        // HH:mm values can be compared as text.
        return time.compareTo(startTime) >= 0 && time.compareTo(endTime) < 0;
    }

    // Convert the time to minutes, for example 09:30 becomes 570.
    private int toMinutes(String time) {
        int hours = Integer.parseInt(time.substring(0, 2));
        int mins = Integer.parseInt(time.substring(3, 5));
        return hours * 60 + mins;
    }

    // Convert minutes back to HH:mm.
    private String toTimeText(int totalMinutes) {
        int hours = totalMinutes / 60;
        int mins = totalMinutes % 60;

        String hourText = "" + hours;
        if (hours < 10) {
            hourText = "0" + hours;
        }

        String minText = "" + mins;
        if (mins < 10) {
            minText = "0" + mins;
        }

        return hourText + ":" + minText;
    }
}
