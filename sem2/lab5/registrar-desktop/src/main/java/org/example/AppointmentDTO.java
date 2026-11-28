package org.example;



import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentDTO (
        LocalDate date,
        LocalTime startAppointment,
        LocalTime endAppointment,
        String specialityName,
        String doctorFirstName,
        String doctorMiddleName,
        String doctorLastName,
        String patientFirstName,
        String patientMiddleName,
        String patientLastName,
        Long appointmentId,
        String status
) {}

