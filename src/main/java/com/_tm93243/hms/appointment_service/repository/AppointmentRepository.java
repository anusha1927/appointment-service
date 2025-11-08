package com._tm93243.hms.appointment_service.repository;

import com._tm93243.hms.appointment_service.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId " +
           "AND ((a.slotStart BETWEEN :start AND :end) OR (a.slotEnd BETWEEN :start AND :end)) " +
           "AND a.status = 'SCHEDULED'")
    List<Appointment> findOverlappingAppointments(
            @Param("doctorId") Long doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctorId = :doctorId " +
           "AND DATE(a.slotStart) = DATE(:date) AND a.status = 'SCHEDULED'")
    long countDailyAppointments(@Param("doctorId") Long doctorId, @Param("date") LocalDateTime date);

    List<Appointment> findByDoctorIdAndSlotStartBetween(
            Long doctorId, LocalDateTime start, LocalDateTime end);
            
    List<Appointment> findByPatientIdAndStatus(Long patientId, Appointment.AppointmentStatus status);
}