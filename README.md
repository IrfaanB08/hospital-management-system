# 🏥 Hospital Management System

A Java desktop app for running a small hospital: users, shifts, appointments, clinical records and billing. Each role logs in to its own dashboard.

Team project for the Object Oriented Development with Java module at Asia Pacific University (APU).

![Shift roster](screenshots/shift-roster.png)

## What each role can do

| Role | Features |
|---|---|
| Admin Staff | Manage users and doctor assignments, hospital assets, rates, insurance, service requests and billing |
| Medical Manager | Manage departments, specialties and assessment types, plan doctor shifts, generate hospital and revenue reports |
| Doctor | View appointments, record consultations and clinical records |
| Patient | Register, book and manage appointments, view records and leave feedback |

![Medical Manager dashboard](screenshots/manager-dashboard.png)

## My part

This was a group assignment. I worked on:

- **Departments, specialties and assessment types**
- **Doctor shift roster**, including checks that stop overlapping shifts and double-booked rooms
- **Hospital metrics and revenue reports**

The other modules were built by my teammates.

## How it's organised

```
src/model     the objects (User, Doctor, Shift, Bill...)
src/service   the rules, validation and file handling
src/gui       the Swing windows
data          sample data in text files
```

`AdminStaff`, `MedicalManager`, `Doctor` and `Patient` all extend `User`, so shared details live in one place.

## How to run

You need a Java JDK installed. On Windows, double-click `run.bat`. On Mac or Linux:

```bash
sh run.command
```

Sample logins (made-up accounts):

| Role | Username | Password |
|---|---|---|
| Admin Staff | admin | admin123 |
| Medical Manager | sarah | manager123 |
| Doctor | ahmad | doctor123 |
| Patient | sara | sara123 |

## Limitations

- Data is stored in text files, not a database
- Passwords are stored as plain text, so this is for learning only

## Tech

Java, Swing, file-based storage
