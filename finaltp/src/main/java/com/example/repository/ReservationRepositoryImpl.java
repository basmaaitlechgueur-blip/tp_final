package com.example.repository;

import com.example.model.Reservation;
import com.example.model.StatutReservation;
import com.example.model.Utilisateur;
import com.example.model.Salle;
import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationRepositoryImpl implements ReservationRepository {

    private final EntityManager em;

    public ReservationRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Reservation findById(Long id) {
        return em.find(Reservation.class, id);
    }

    @Override
    public List<Reservation> findAll() {
        return em.createQuery("SELECT r FROM Reservation r ORDER BY r.dateDebut", Reservation.class)
                .getResultList();
    }

    @Override
    public List<Reservation> findByUtilisateur(Utilisateur utilisateur) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.utilisateur = :utilisateur ORDER BY r.dateDebut",
                        Reservation.class)
                .setParameter("utilisateur", utilisateur)
                .getResultList();
    }

    @Override
    public List<Reservation> findBySalle(Salle salle) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.salle = :salle ORDER BY r.dateDebut",
                        Reservation.class)
                .setParameter("salle", salle)
                .getResultList();
    }

    @Override
    public List<Reservation> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.dateDebut >= :start AND r.dateFin <= :end ORDER BY r.dateDebut",
                        Reservation.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    @Override
    public List<Reservation> findByStatut(StatutReservation statut) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.statut = :statut ORDER BY r.dateDebut",
                        Reservation.class)
                .setParameter("statut", statut)
                .getResultList();
    }

    @Override
    public List<Reservation> findConflictingReservations(Salle salle, LocalDateTime start, LocalDateTime end) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.salle = :salle " +
                                "AND r.statut != :statutAnnule " +
                                "AND ((r.dateDebut < :end AND r.dateFin > :start))",
                        Reservation.class)
                .setParameter("salle", salle)
                .setParameter("start", start)
                .setParameter("end", end)
                .setParameter("statutAnnule", StatutReservation.ANNULEE)
                .getResultList();
    }

    @Override
    public Reservation save(Reservation reservation) {
        if (reservation.getId() == null) {
            em.persist(reservation);
            return reservation;
        } else {
            return em.merge(reservation);
        }
    }

    @Override
    public void delete(Reservation reservation) {
        em.remove(em.contains(reservation) ? reservation : em.merge(reservation));
    }

    @Override
    public long count() {
        return em.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class).getSingleResult();
    }

    @Override
    public boolean isSalleDisponible(Salle salle, LocalDateTime start, LocalDateTime end) {
        Long count = em.createQuery(
                        "SELECT COUNT(r) FROM Reservation r WHERE r.salle = :salle " +
                                "AND r.statut != :statutAnnule " +
                                "AND ((r.dateDebut < :end AND r.dateFin > :start))",
                        Long.class)
                .setParameter("salle", salle)
                .setParameter("start", start)
                .setParameter("end", end)
                .setParameter("statutAnnule", StatutReservation.ANNULEE)
                .getSingleResult();

        return count == 0;
    }
}
