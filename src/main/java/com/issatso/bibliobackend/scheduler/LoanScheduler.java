package com.issatso.bibliobackend.scheduler;

import com.issatso.bibliobackend.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class LoanScheduler {

    @Autowired
    private LoanService loanService;

    /**
     * GESTION DES AUTOMATES : Tâche exécutée chaque nuit à 2h du matin
     * pour détecter les retards et suspendre les membres
     *
     * Cron expression : "seconde minute heure jour mois jour-de-la-semaine"
     * 0 0 2 * * * = À 2h00 tous les jours
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void detectOverdueLoans() {
        System.out.println("========================================");
        System.out.println("SCHEDULER - Détection des retards");
        System.out.println("Exécution à : " + LocalDateTime.now());
        System.out.println("========================================");

        try {
            loanService.markOverdueLoans();
            System.out.println("✅ Détection des retards terminée avec succès");
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la détection des retards : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * VERSION TEST : Toutes les 30 secondes (pour le développement)
     * ⚠️ À DÉCOMMENTER uniquement pour tester
     * ⚠️ NE PAS UTILISER EN PRODUCTION
     */
    /*
    @Scheduled(fixedRate = 30000)
    public void detectOverdueLoansTest() {
        System.out.println("[TEST] Détection des retards à " + LocalDateTime.now());
        loanService.markOverdueLoans();
    }
    */

    /**
     * Tâche pour nettoyer les anciennes données (optionnel)
     * S'exécute tous les dimanches à minuit
     */
    @Scheduled(cron = "0 0 0 * * SUN")
    public void weeklyMaintenance() {
        System.out.println("========================================");
        System.out.println("SCHEDULER - Maintenance hebdomadaire");
        System.out.println("Exécution à : " + LocalDateTime.now());
        System.out.println("========================================");

        // Ici tu peux ajouter du code pour nettoyer les vieilles données
        // Par exemple : supprimer les prêts retournés depuis plus de 2 ans

        System.out.println("✅ Maintenance terminée");
    }
}