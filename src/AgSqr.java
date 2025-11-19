import java.io.*;
import java.net.*;

// Cette classe représente le client qui calcule les carrés (1², 2², 3², etc.)
// et les envoie au serveur
class SquareThread extends Thread {

    // Variables pour la connexion au serveur
    private String adresseServeur;    // Ex: "localhost" ou "192.168.1.100"
    private int portServeur;         // Ex: 8080
    private int nombreElements;      // Combien de carrés calculer

    // Variables pour la connexion réseau
    private Socket connexion;                    // Connexion au serveur
    private DataOutputStream envoyeurDonnees;   // Pour envoyer les nombres

    public SquareThread(String serveur, int port, int n) {
        this.adresseServeur = serveur;
        this.portServeur = port;
        this.nombreElements = n;
    }

    public void run() {
        try {
            // Étape 1: Se connecter au serveur
            System.out.println("[CARRE] Connexion au serveur " + adresseServeur + ":" + portServeur);
            connexion = new Socket(adresseServeur, portServeur);
            envoyeurDonnees = new DataOutputStream(connexion.getOutputStream());

            System.out.println("[CARRE] Connecté! Début de l'envoi des carrés...");

            // Étape 2: Calculer et envoyer les carrés
            for (int i = 1; i <= nombreElements; i++) {
                // Calculer le carré (i * i)
                int carre = i * i;

                // Envoyer le nombre au serveur
                envoyeurDonnees.writeInt(carre);
                envoyeurDonnees.flush();  // S'assurer que les données partent immédiatement

                System.out.println("[CARRE] Envoyé: " + carre + " (carré de " + i + ")");

                // Petite pause entre chaque envoi
                Thread.sleep(500);
            }

            System.out.println("[CARRE] Tous les carrés ont été envoyés. Fermeture de la connexion.");

        } catch (Exception erreur) {
            System.err.println("[CARRE] Erreur: " + erreur.getMessage());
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
            System.err.println("[CARRE] Erreur lors de la fermeture: " + e.getMessage());
        }
    }
}