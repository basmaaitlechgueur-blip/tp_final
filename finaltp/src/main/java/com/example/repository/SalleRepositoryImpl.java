package com.example.repository;

import com.example.model.Salle;
import com.example.model.StatutReservation;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SalleRepositoryImpl implements SalleRepository {

    private final EntityManager em;

    public SalleRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Salle findById(Long id) {
        return em.find(Salle.class, id);
    }

    @Override
    public List<Salle> findAll() {
        return em.createQuery("SELECT s FROM Salle s", Salle.class).getResultList();
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime start, LocalDateTime end) {
        String jpql = "SELECT DISTINCT s FROM Salle s WHERE s.id NOT IN " +
                "(SELECT r.salle.id FROM Reservation r " +
                "WHERE (r.dateDebut < :end AND r.dateFin > :start) " +
                "AND r.statut != :statutAnnule)";

        return em.createQuery(jpql, Salle.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .setParameter("statutAnnule", StatutReservation.ANNULEE)
                .getResultList();
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Salle> cq = cb.createQuery(Salle.class);
        Root<Salle> salle = cq.from(Salle.class);

        List<Predicate> predicates = new ArrayList<>();

        if (criteria.containsKey("capaciteMin")) {
            predicates.add(cb.ge(salle.get("capacite"), (Integer) criteria.get("capaciteMin")));
        }

        if (criteria.containsKey("capaciteMax")) {
            predicates.add(cb.le(salle.get("capacite"), (Integer) criteria.get("capaciteMax")));
        }

        if (criteria.containsKey("batiment")) {
            predicates.add(cb.equal(salle.get("batiment"), criteria.get("batiment")));
        }

        if (criteria.containsKey("etage")) {
            predicates.add(cb.equal(salle.get("etage"), criteria.get("etage")));
        }

        if (criteria.containsKey("equipement")) {
            Long equipementId = (Long) criteria.get("equipement");
            Join<Object, Object> equipements = salle.join("equipements");
            predicates.add(cb.equal(equipements.get("id"), equipementId));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.distinct(true);

        return em.createQuery(cq).getResultList();
    }

    @Override
    public List<Salle> findPaginated(int page, int pageSize) {
        return em.createQuery("SELECT s FROM Salle s ORDER BY s.id", Salle.class)
                .setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    @Override
    public long count() {
        return em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class).getSingleResult();
    }

    @Override
    public Salle save(Salle salle) {
        if (salle.getId() == null) {
            em.persist(salle);
            return salle;
        } else {
            return em.merge(salle);
        }
    }

    @Override
    public void delete(Salle salle) {
        em.remove(em.contains(salle) ? salle : em.merge(salle));
    }

    @Override
    public List<Salle> findWithEquipements() {
        return em.createQuery("SELECT DISTINCT s FROM Salle s LEFT JOIN FETCH s.equipements", Salle.class)
                .getResultList();
    }
}