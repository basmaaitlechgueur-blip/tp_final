package com.example.service;

import com.example.model.Reservation;
import com.example.model.StatutReservation;
import com.example.model.Utilisateur;
import com.example.model.Salle;
import com.example.repository.ReservationRepository;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationServiceImpl implements ReservationService {

    private final EntityManager em;
    private final ReservationRepository reservationRepository;

    public ReservationServiceImpl(EntityManager em, ReservationRepository reservationRepository) {
        this.em = em;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Reservation findById(Long id) {
        Reservation reservation = reservationRepository.findById(id);
        if (reservation == null) {
            throw new EntityNotFoundException("Réservation non trouvée avec l'id: " + id);
        }
        return reservation;
    }

    @Override
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    public List<Reservation> findByUtilisateur(Long utilisateurId) {
        Utilisateur utilisateur = em.find(Utilisateur.class, utilisateurId);
        if (utilisateur == null) {
            throw new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + utilisateurId);
        }
        return reservationRepository.findByUtilisateur(utilisateur);
    }

    @Override
    public List<Reservation> findBySalle(Long salleId) {
        Salle salle = em.find(Salle.class, salleId);
        if (salle == null) {
            throw new EntityNotFoundException("Salle non trouvée avec l'id: " + salleId);
        }
        return reservationRepository.findBySalle(salle);
    }

    @Override
    public List<Reservation> findByDateRange(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }
        return reservationRepository.findByDateRange(start, end);
    }

    @Override
    public Reservation createReservation(Long utilisateurId, Long salleId, LocalDateTime debut,
                                         LocalDateTime fin, String motif) {
        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }

        em.getTransaction().begin();
        try {
            Utilisateur utilisateur = em.find(Utilisateur.class, utilisateurId);
            Salle salle = em.find(Salle.class, salleId);

            if (utilisateur == null) {
                throw new EntityNotFoundException("Utilisateur non trouvé avec l'id: " + utilisateurId);
            }
            if (salle == null) {
                throw new EntityNotFoundException("Salle non trouvée avec l'id: " + salleId);
            }

            // Vérifier la disponibilité
            if (!reservationRepository.isSalleDisponible(salle, debut, fin)) {
                throw new IllegalStateException("La salle n'est pas disponible pour ce créneau");
            }

            Reservation reservation = new Reservation(debut, fin, motif);
            reservation.setUtilisateur(utilisateur);
            reservation.setSalle(salle);
            reservation.setStatut(StatutReservation.CONFIRMEE);

            Reservation saved = reservationRepository.save(reservation);
            em.getTransaction().commit();
            return saved;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    @Override
    public Reservation updateReservation(Reservation reservation) {
        em.getTransaction().begin();
        try {
            Reservation existing = findById(reservation.getId());

            // Vérifier la disponibilité si les dates changent
            if (!existing.getDateDebut().equals(reservation.getDateDebut()) ||
                    !existing.getDateFin().equals(reservation.getDateFin())) {

                if (!reservationRepository.isSalleDisponible(existing.getSalle(),
                        reservation.getDateDebut(), reservation.getDateFin())) {
                    throw new IllegalStateException("La salle n'est pas disponible pour ce nouveau créneau");
                }
            }

            existing.setDateDebut(reservation.getDateDebut());
            existing.setDateFin(reservation.getDateFin());
            existing.setMotif(reservation.getMotif());
            existing.setStatut(reservation.getStatut());

            Reservation updated = reservationRepository.save(existing);
            em.getTransaction().commit();
            return updated;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    @Override
    public void cancelReservation(Long id) {
        em.getTransaction().begin();
        try {
            Reservation reservation = findById(id);
            reservation.setStatut(StatutReservation.ANNULEE);
            reservationRepository.save(reservation);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    @Override
    public void deleteReservation(Long id) {
        em.getTransaction().begin();
        try {
            Reservation reservation = findById(id);
            reservationRepository.delete(reservation);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    @Override
    public boolean isSalleDisponible(Long salleId, LocalDateTime start, LocalDateTime end) {
        Salle salle = em.find(Salle.class, salleId);
        if (salle == null) {
            throw new EntityNotFoundException("Salle non trouvée avec l'id: " + salleId);
        }
        return reservationRepository.isSalleDisponible(salle, start, end);
    }

    @Override
    public List<Reservation> findConflictingReservations(Long salleId, LocalDateTime start, LocalDateTime end) {
        Salle salle = em.find(Salle.class, salleId);
        if (salle == null) {
            throw new EntityNotFoundException("Salle non trouvée avec l'id: " + salleId);
        }
        return reservationRepository.findConflictingReservations(salle, start, end);
    }

    @Override
    public long countReservations() {
        return reservationRepository.count();
    }
}