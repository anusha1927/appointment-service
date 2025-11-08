package com._tm93243.hms.appointment_service.dto;

import com._tm93243.hms.appointment_service.model.Appointment;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentResponse {
    private Long appointmentId;
    private Long patientId;
    private Long doctorId;
    private String department;
    private LocalDateTime slotStart;
    private LocalDateTime slotEnd;
    private Appointment.AppointmentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}