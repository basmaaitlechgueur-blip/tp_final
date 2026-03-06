package com.example.service;


import com.example.model.Reservation;
import com.example.model.StatutReservation;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    Reservation findById(Long id);
    List<Reservation> findAll();
    List<Reservation> findByUtilisateur(Long utilisateurId);
    List<Reservation> findBySalle(Long salleId);
    List<Reservation> findByDateRange(LocalDateTime start, LocalDateTime end);
    Reservation createReservation(Long utilisateurId, Long salleId, LocalDateTime debut, LocalDateTime fin, String motif);
    Reservation updateReservation(Reservation reservation);
    void cancelReservation(Long id);
    void deleteReservation(Long id);
    boolean isSalleDisponible(Long salleId, LocalDateTime start, LocalDateTime end);
    List<Reservation> findConflictingReservations(Long salleId, LocalDateTime start, LocalDateTime end);
    long countReservations();
}
