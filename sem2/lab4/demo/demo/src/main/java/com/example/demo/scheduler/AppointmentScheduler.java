package com.example.demo.scheduler;

import com.example.demo.service.AppointmentService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AppointmentScheduler {

    private final AppointmentService appointmentService;

    public AppointmentScheduler(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 5_000)
    public void completeExpiredAppointments() {
        int count = appointmentService.completeExpiredAppointments();

        if (count > 0) {
            System.out.println("Автоматически завершено посещений: " + count);
        }
    }
}