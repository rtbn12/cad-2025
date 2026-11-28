package org.example;

import java.time.LocalDate;
import java.util.List;


public record PatientProfile(
        String patientFirstName,
        String patientMiddleName,
        String patientLastName,
        String patientOms,
        String patientPhone,
        LocalDate patientBirthday,
        Long patientId,
        List<AppointmentDTO> patientMiniAppointmentsView
) {}
