package com.example.service;

import com.example.model.Salle;
import com.example.util.PaginationResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleService {
    Salle findById(Long id);
    List<Salle> findAll();
    List<Salle> findAvailableRooms(LocalDateTime start, LocalDateTime end);
    List<Salle> searchRooms(Map<String, Object> criteria);
    PaginationResult<Salle> getPaginatedRooms(int page, int pageSize);
    int getTotalPages(int pageSize);
    long countRooms();
    Salle createSalle(Salle salle);
    Salle updateSalle(Salle salle);
    void deleteSalle(Long id);
    void addEquipementToSalle(Long salleId, Long equipementId);
    void removeEquipementFromSalle(Long salleId, Long equipementId);
}
