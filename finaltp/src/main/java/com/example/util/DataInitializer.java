package com.example.util;

import com.example.model.*;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.Random;

public class DataInitializer {

    private final EntityManagerFactory emf;
    private final Random random = new Random();

    public DataInitializer(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void initializeData() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Vérifier si des données existent déjà
            Long countUtilisateurs = em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class).getSingleResult();

            if (countUtilisateurs > 0) {
                System.out.println("Des données existent déjà. Nettoyage de la base...");
                em.createQuery("DELETE FROM Reservation").executeUpdate();
                em.createQuery("DELETE FROM Equipement").executeUpdate();
                em.createQuery("DELETE FROM Salle").executeUpdate();
                em.createQuery("DELETE FROM Utilisateur").executeUpdate();
            }

            // Création des équipements
            System.out.println("--Création des équipements...--");
            Equipement[] equipements = createEquipements(em);

            // Création des utilisateurs
            System.out.println("--Création des utilisateurs...--");
            Utilisateur[] utilisateurs = createUtilisateurs(em);

            // Création des salles
            System.out.println("--Création des salles...--");
            Salle[] salles = createSalles(em, equipements);

            // Création des réservations
            System.out.println("--Création des réservations...--");
            createReservations(em, utilisateurs, salles);

            em.getTransaction().commit();
            System.out.println("Jeu de données initialisé avec succès !");
            System.out.println("- " + utilisateurs.length + " utilisateurs créés");
            System.out.println("- " + salles.length + " salles créées");
            System.out.println("- " + equipements.length + " équipements créés");
            System.out.println("- 100 réservations créées");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Erreur lors de l'initialisation des données: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private Equipement[] createEquipements(EntityManager em) {
        Equipement[] equipements = new Equipement[10];

        equipements[0] = new Equipement("Projecteur HD", "Projecteur haute définition 4K");
        equipements[1] = new Equipement("Écran interactif", "Écran tactile 65 pouces");
        equipements[2] = new Equipement("Système de visioconférence", "Système complet avec caméra HD");
        equipements[3] = new Equipement("Tableau blanc", "Tableau blanc magnétique 2m x 1m");
        equipements[4] = new Equipement("Système audio", "Système audio avec 4 haut-parleurs");
        equipements[5] = new Equipement("Microphones sans fil", "Set de 4 microphones sans fil");
        equipements[6] = new Equipement("Ordinateur fixe", "PC avec Windows 11 et suite Office");
        equipements[7] = new Equipement("Connexion WiFi haut débit", "WiFi 6 avec débit jusqu'à 1 Gbps");
        equipements[8] = new Equipement("Système de climatisation", "Climatisation réglable");
        equipements[9] = new Equipement("Prises électriques multiples", "10 prises électriques réparties");

        for (Equipement equipement : equipements) {
            em.persist(equipement);
        }

        return equipements;
    }

    private Utilisateur[] createUtilisateurs(EntityManager em) {
        Utilisateur[] utilisateurs = new Utilisateur[20];

        String[] noms = {"Atouil", "Benaddi", "Dubois", "Thomas", "Robert", "Richard", "Petit", "Durand", "Leroy", "Moreau",
                "Simon", "Laurent", "Lefebvre", "Michel", "Garcia", "David", "Bertrand", "Roux", "Vincent", "Fournier"};

        String[] prenoms = {"Salma", "Fati", "Pierre", "Sophie", "Thomas", "Catherine", "Nicolas", "Isabelle", "Philippe", "Nathalie",
                "Michel", "Françoise", "Patrick", "Monique", "René", "Sylvie", "Louis", "Anne", "Daniel", "Christine"};

        String[] departements = {"Ressources Humaines", "Informatique", "Finance", "Marketing", "Commercial",
                "Production", "Recherche et Développement", "Juridique", "Communication", "Direction"};

        for (int i = 0; i < 20; i++) {
            utilisateurs[i] = new Utilisateur(noms[i], prenoms[i], prenoms[i].toLowerCase() + "." + noms[i].toLowerCase() + "@example.com");
            utilisateurs[i].setDepartement(departements[i % 10]);
            em.persist(utilisateurs[i]);
        }

        return utilisateurs;
    }

    private Salle[] createSalles(EntityManager em, Equipement[] equipements) {
        Salle[] salles = new Salle[15];

        // Bâtiment A - Salles de réunion standard
        for (int i = 0; i < 5; i++) {
            salles[i] = new Salle("Salle A" + (i+1), 10 + i*2);
            salles[i].setDescription("Salle de réunion standard");
            salles[i].setBatiment("Bâtiment A");
            salles[i].setEtage(i % 3 + 1);

            // Équipements de base
            salles[i].addEquipement(equipements[3]); // Tableau blanc
            salles[i].addEquipement(equipements[7]); // WiFi
            salles[i].addEquipement(equipements[9]); // Prises électriques

            em.persist(salles[i]);
        }

        // Bâtiment B - Salles de formation
        for (int i = 5; i < 10; i++) {
            salles[i] = new Salle("Salle B" + (i-4), 20 + (i-5)*5);
            salles[i].setDescription("Salle de formation équipée");
            salles[i].setBatiment("Bâtiment B");
            salles[i].setEtage(i % 4 + 1);

            // Équipements pour salles de formation
            salles[i].addEquipement(equipements[0]); // Projecteur
            salles[i].addEquipement(equipements[3]); // Tableau blanc
            salles[i].addEquipement(equipements[6]); // Ordinateur fixe
            salles[i].addEquipement(equipements[7]); // WiFi
            salles[i].addEquipement(equipements[9]); // Prises électriques

            em.persist(salles[i]);
        }

        // Bâtiment C - Salles de conférence
        for (int i = 10; i < 15; i++) {
            salles[i] = new Salle("Salle C" + (i-9), 50 + (i-10)*20);
            salles[i].setDescription("Salle de conférence haut de gamme");
            salles[i].setBatiment("Bâtiment C");
            salles[i].setEtage(i % 3 + 1);

            // Équipements pour salles de conférence
            salles[i].addEquipement(equipements[0]); // Projecteur
            salles[i].addEquipement(equipements[2]); // Visioconférence
            salles[i].addEquipement(equipements[4]); // Système audio
            salles[i].addEquipement(equipements[5]); // Microphones
            salles[i].addEquipement(equipements[7]); // WiFi
            salles[i].addEquipement(equipements[8]); // Climatisation
            salles[i].addEquipement(equipements[9]); // Prises électriques

            em.persist(salles[i]);
        }

        return salles;
    }

    private void createReservations(EntityManager em, Utilisateur[] utilisateurs, Salle[] salles) {
        LocalDateTime now = LocalDateTime.now();
        String[] motifs = {
                "Réunion d'équipe", "Entretien", "Formation", "Présentation client",
                "Brainstorming", "Réunion de projet", "Conférence", "Atelier",
                "Séminaire", "Réunion de direction", "Démonstration produit"
        };

        // Créer 100 réservations
        for (int i = 0; i < 100; i++) {
            int jourOffset = random.nextInt(90);
            int heureDebut = 8 + random.nextInt(9);
            int duree = 1 + random.nextInt(3);

            LocalDateTime dateDebut = now.plusDays(jourOffset).withHour(heureDebut).withMinute(0).withSecond(0);
            LocalDateTime dateFin = dateDebut.plusHours(duree);

            Utilisateur utilisateur = utilisateurs[random.nextInt(utilisateurs.length)];
            Salle salle = salles[random.nextInt(salles.length)];

            Reservation reservation = new Reservation(dateDebut, dateFin, motifs[random.nextInt(motifs.length)]);

            // Définir le statut
            int statutRandom = random.nextInt(10);
            if (statutRandom < 8) {
                reservation.setStatut(StatutReservation.CONFIRMEE);
            } else if (statutRandom < 9) {
                reservation.setStatut(StatutReservation.EN_ATTENTE);
            } else {
                reservation.setStatut(StatutReservation.ANNULEE);
            }

            // Établir les relations
            reservation.setUtilisateur(utilisateur);
            reservation.setSalle(salle);

            em.persist(reservation);
        }
    }
}