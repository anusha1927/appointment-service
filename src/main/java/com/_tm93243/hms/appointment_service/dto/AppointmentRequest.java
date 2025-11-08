package com._tm93243.hms.appointment_service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    private Long patientId;
    private Long doctorId;
    private String department;
    private LocalDateTime slotStart;
    private LocalDateTime slotEnd;
}