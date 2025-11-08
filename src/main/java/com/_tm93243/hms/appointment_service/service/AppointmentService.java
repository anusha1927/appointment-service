package com._tm93243.hms.appointment_service.service;

import com._tm93243.hms.appointment_service.dto.AppointmentRequest;
import com._tm93243.hms.appointment_service.dto.AppointmentResponse;
import com._tm93243.hms.appointment_service.model.Appointment;
import com._tm93243.hms.appointment_service.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    
    @Value("${appointment.max.daily:8}")
    private int maxDailyAppointments;
    
    @Value("${appointment.slot.duration:30}")
    private int slotDurationMinutes;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        validateAppointmentRequest(request);
        validateNoOverlap(request);
        validateDailyLimit(request);

        Appointment appointment = new Appointment();
        appointment.setPatientId(request.getPatientId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setDepartment(request.getDepartment());
        appointment.setSlotStart(request.getSlotStart());
        appointment.setSlotEnd(request.getSlotEnd());
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);

        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse rescheduleAppointment(Long id, AppointmentRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != Appointment.AppointmentStatus.SCHEDULED) {
            throw new RuntimeException("Can only reschedule SCHEDULED appointments");
        }

        validateAppointmentRequest(request);
        validateNoOverlap(request);
        validateDailyLimit(request);

        appointment.setSlotStart(request.getSlotStart());
        appointment.setSlotEnd(request.getSlotEnd());

        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != Appointment.AppointmentStatus.SCHEDULED) {
            throw new RuntimeException("Can only cancel SCHEDULED appointments");
        }

        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse completeAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != Appointment.AppointmentStatus.SCHEDULED) {
            throw new RuntimeException("Can only complete SCHEDULED appointments");
        }

        appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(Long id) {
        return appointmentRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
    }

    private void validateAppointmentRequest(AppointmentRequest request) {
        if (request.getSlotStart() == null || request.getSlotEnd() == null) {
            throw new RuntimeException("Slot start and end times are required");
        }

        if (request.getSlotStart().isAfter(request.getSlotEnd())) {
            throw new RuntimeException("Slot start time must be before end time");
        }

        if (request.getSlotStart().isBefore(LocalDateTime.now().plusHours(2))) {
            throw new RuntimeException("Appointments must be scheduled at least 2 hours in advance");
        }

        long durationMinutes = ChronoUnit.MINUTES.between(request.getSlotStart(), request.getSlotEnd());
        if (durationMinutes != slotDurationMinutes) {
            throw new RuntimeException("Invalid slot duration. Must be exactly " + slotDurationMinutes + " minutes");
        }
    }

    private void validateNoOverlap(AppointmentRequest request) {
        List<Appointment> overlapping = appointmentRepository.findOverlappingAppointments(
                request.getDoctorId(),
                request.getSlotStart(),
                request.getSlotEnd()
        );

        if (!overlapping.isEmpty()) {
            throw new RuntimeException("Selected slot overlaps with existing appointments");
        }
    }

    private void validateDailyLimit(AppointmentRequest request) {
        long dailyCount = appointmentRepository.countDailyAppointments(
                request.getDoctorId(),
                request.getSlotStart()
        );

        if (dailyCount >= maxDailyAppointments) {
            throw new RuntimeException("Doctor has reached maximum daily appointments");
        }
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        AppointmentResponse response = new AppointmentResponse();
        response.setAppointmentId(appointment.getAppointmentId());
        response.setPatientId(appointment.getPatientId());
        response.setDoctorId(appointment.getDoctorId());
        response.setDepartment(appointment.getDepartment());
        response.setSlotStart(appointment.getSlotStart());
        response.setSlotEnd(appointment.getSlotEnd());
        response.setStatus(appointment.getStatus());
        response.setCreatedAt(appointment.getCreatedAt());
        response.setUpdatedAt(appointment.getUpdatedAt());
        return response;
    }
}