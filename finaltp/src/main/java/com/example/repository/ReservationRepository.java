








package com.example.repository;

import com.example.model.Reservation;
import com.example.model.StatutReservation;
import com.example.model.Utilisateur;
import com.example.model.Salle;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository {
    Reservation findById(Long id);
    List<Reservation> findAll();
    List<Reservation> findByUtilisateur(Utilisateur utilisateur);
    List<Reservation> findBySalle(Salle salle);
    List<Reservation> findByDateRange(LocalDateTime start, LocalDateTime end);
    List<Reservation> findByStatut(StatutReservation statut);
    List<Reservation> findConflictingReservations(Salle salle, LocalDateTime start, LocalDateTime end);
    Reservation save(Reservation reservation);
    void delete(Reservation reservation);
    long count();
    boolean isSalleDisponible(Salle salle, LocalDateTime start, LocalDateTime end);
}