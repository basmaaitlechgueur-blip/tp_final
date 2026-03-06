package com.example.service;

import com.example.model.Equipement;
import com.example.model.Salle;
import com.example.repository.SalleRepository;
import com.example.util.PaginationResult;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleServiceImpl implements SalleService {

    private final EntityManager em;
    private final SalleRepository salleRepository;

    public SalleServiceImpl(EntityManager em, SalleRepository salleRepository) {
        this.em = em;
        this.salleRepository = salleRepository;
    }

    @Override
    public Salle findById(Long id) {
        Salle salle = salleRepository.findById(id);
        if (salle == null) {
            throw new EntityNotFoundException("Salle non trouvée avec l'id: " + id);
        }
        return salle;
    }

    @Override
    public List<Salle> findAll() {
        return salleRepository.findAll();
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }
        return salleRepository.findAvailableRooms(start, end);
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {
        return salleRepository.searchRooms(criteria);
    }

    @Override
    public PaginationResult<Salle> getPaginatedRooms(int page, int pageSize) {
        if (page < 1) {
            throw new IllegalArgumentException("Le numéro de page doit être >= 1");
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("La taille de page doit être >= 1");
        }

        List<Salle> items = salleRepository.findPaginated(page, pageSize);
        long totalItems = salleRepository.count();

        return new PaginationResult<>(items, page, pageSize, totalItems);
    }

    @Override
    public int getTotalPages(int pageSize) {
        long totalItems = salleRepository.count();
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    @Override
    public long countRooms() {
        return salleRepository.count();
    }

    @Override
    public Salle createSalle(Salle salle) {
        em.getTransaction().begin();
        try {
            Salle saved = salleRepository.save(salle);
            em.getTransaction().commit();
            return saved;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public Salle updateSalle(Salle salle) {
        em.getTransaction().begin();
        try {
            Salle existing = findById(salle.getId());
            existing.setNom(salle.getNom());
            existing.setCapacite(salle.getCapacite());
            existing.setDescription(salle.getDescription());
            existing.setBatiment(salle.getBatiment());
            existing.setEtage(salle.getEtage());
            existing.setNumero(salle.getNumero());

            Salle updated = salleRepository.save(existing);
            em.getTransaction().commit();
            return updated;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public void deleteSalle(Long id) {
        em.getTransaction().begin();
        try {
            Salle salle = findById(id);
            salleRepository.delete(salle);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public void addEquipementToSalle(Long salleId, Long equipementId) {
        em.getTransaction().begin();
        try {
            Salle salle = findById(salleId);
            Equipement equipement = em.find(Equipement.class, equipementId);

            if (equipement == null) {
                throw new EntityNotFoundException("Équipement non trouvé avec l'id: " + equipementId);
            }

            salle.addEquipement(equipement);
            salleRepository.save(salle);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public void removeEquipementFromSalle(Long salleId, Long equipementId) {
        em.getTransaction().begin();
        try {
            Salle salle = findById(salleId);
            Equipement equipement = em.find(Equipement.class, equipementId);

            if (equipement != null) {
                salle.removeEquipement(equipement);
                salleRepository.save(salle);
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }
}