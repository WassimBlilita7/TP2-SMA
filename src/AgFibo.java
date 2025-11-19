import java.io.*;
import java.net.*;

// Cette classe représente le client qui calcule les nombres de Fibonacci
// et les envoie au serveur
class FiboThread extends Thread {

    // Variables pour la connexion au serveur
    private String adresseServeur;    // Ex: "localhost" ou "192.168.1.100"
    private int portServeur;         // Ex: 8080
    private int nombreElements;      // Combien de nombres de Fibonacci calculer

    // Variables pour la connexion réseau
    private Socket connexion;                    // Connexion au serveur
    private DataOutputStream envoyeurDonnees;   // Pour envoyer les nombres

    public FiboThread(String serveur, int port, int n) {
        this.adresseServeur = serveur;
        this.portServeur = port;
        this.nombreElements = n;
    }

    public void run() {
        try {
            // Étape 1: Se connecter au serveur
            System.out.println("[FIBONACCI] Connexion au serveur " + adresseServeur + ":" + portServeur);
            connexion = new Socket(adresseServeur, portServeur);
            envoyeurDonnees = new DataOutputStream(connexion.getOutputStream());

            System.out.println("[FIBONACCI] Connecté! Début de l'envoi des nombres de Fibonacci...");

            // Étape 2: Calculer et envoyer les nombres de Fibonacci
            // Fibonacci: 0, 1, 1, 2, 3, 5, 8, 13, 21, ...
            int nombrePrecedent = 0;  // Premier nombre
            int nombreActuel = 1;     // Deuxième nombre

            for (int i = 0; i < nombreElements; i++) {
                // Envoyer le nombre actuel
                envoyeurDonnees.writeInt(nombrePrecedent);
                envoyeurDonnees.flush();  // S'assurer que les données partent immédiatement

                System.out.println("[FIBONACCI] Envoyé: " + nombrePrecedent);

                // Calculer le prochain nombre de Fibonacci
                int prochainNombre = nombrePrecedent + nombreActuel;
                nombrePrecedent = nombreActuel;
                nombreActuel = prochainNombre;

                // Petite pause entre chaque envoi
                Thread.sleep(700);
            }

            System.out.println("[FIBONACCI] Tous les nombres de Fibonacci ont été envoyés. Fermeture de la connexion.");

        } catch (Exception erreur) {
            System.err.println("[FIBONACCI] Erreur: " + erreur.getMessage());
        } finally {
            // Fermer proprement la connexion
            fermerConnexion();
        }
    }

    // Méthode pour fermer proprement la connexion
    private void fermerConnexion() {
        try {
            if (envoyeurDonnees != null) envoyeurDonnees.close();
            if (connexion != null) connexion.close();
        } catch (Exception e) {
            System.err.println("[FIBONACCI] Erreur lors de la fermeture: " + e.getMessage());
        }
    }
}
