import java.io.*;
import java.net.*;
import java.util.*;

// Cette classe représente le serveur qui reçoit les nombres des deux clients
// et les affiche triés
class AgClass extends Thread {

    // Variables pour la configuration
    private int portEcoute;        // Port où le serveur écoute
    private int nombreElements;    // Nombre d'éléments attendus de chaque client
    private int totalElements;     // Total = nombreElements * 2 (pour les 2 clients)

    // Variables pour les connexions réseau
    private ServerSocket serveur;           // Le serveur qui accepte les connexions
    private Socket connexionCarre;         // Connexion avec le client Carre
    private Socket connexionFibonacci;     // Connexion avec le client Fibonacci

    // Variables pour lire les données
    private DataInputStream lecteurCarre;      // Pour lire les données du client Carre
    private DataInputStream lecteurFibonacci;  // Pour lire les données du client Fibonacci

    // Liste pour stocker et trier les nombres
    private List<Integer> listeNombres;

    public AgClass(int port, int n) {
        this.portEcoute = port;
        this.nombreElements = n;
        this.totalElements = n * 2;  // 2 clients * n éléments chacun
        this.listeNombres = new ArrayList<>();
    }

    public void run() {
        try {
            // Étape 1: Créer le serveur
            System.out.println("[SERVEUR] Démarrage du serveur sur le port " + portEcoute);
            serveur = new ServerSocket(portEcoute);
            System.out.println("[SERVEUR] En attente de connexions...");

            // Étape 2: Accepter les connexions des deux clients
            connexionCarre = serveur.accept();
            System.out.println("[SERVEUR] Client Carre connecté depuis: " + connexionCarre.getInetAddress());

            connexionFibonacci = serveur.accept();
            System.out.println("[SERVEUR] Client Fibonacci connecté depuis: " + connexionFibonacci.getInetAddress());

            // Étape 3: Préparer les lecteurs pour recevoir les données
            lecteurCarre = new DataInputStream(connexionCarre.getInputStream());
            lecteurFibonacci = new DataInputStream(connexionFibonacci.getInputStream());

            // Étape 4: Recevoir et traiter les données
            int elementsRecus = 0;

            while (elementsRecus < totalElements) {
                // Essayer de lire depuis le client Carre
                if (lecteurCarre.available() > 0) {
                    int nombre = lecteurCarre.readInt();
                    listeNombres.add(nombre);
                    elementsRecus++;
                    System.out.println("[SERVEUR] Reçu de Carre: " + nombre);
                }

                // Essayer de lire depuis le client Fibonacci
                if (lecteurFibonacci.available() > 0) {
                    int nombre = lecteurFibonacci.readInt();
                    listeNombres.add(nombre);
                    elementsRecus++;
                    System.out.println("[SERVEUR] Reçu de Fibonacci: " + nombre);
                }

                // Si on a des nombres, les afficher triés
                if (!listeNombres.isEmpty()) {
                    // Créer une copie pour le tri (sans modifier l'original)
                    List<Integer> listeTriee = new ArrayList<>(listeNombres);
                    Collections.sort(listeTriee);

                    System.out.print("Liste actuelle: ");
                    for (int nombre : listeTriee) {
                        System.out.print(nombre + " ");
                    }
                    System.out.println();
                }

                // Petite pause pour ne pas surcharger le CPU
                Thread.sleep(400);
            }

            System.out.println("[SERVEUR] Toutes les données reçues. Fermeture des connexions.");

        } catch (Exception erreur) {
            System.err.println("[SERVEUR] Erreur: " + erreur.getMessage());
        } finally {
            // Fermer proprement toutes les connexions
            fermerConnexions();
        }
    }

    // Méthode pour fermer proprement toutes les connexions
    private void fermerConnexions() {
        try {
            if (lecteurCarre != null) lecteurCarre.close();
            if (lecteurFibonacci != null) lecteurFibonacci.close();
            if (connexionCarre != null) connexionCarre.close();
            if (connexionFibonacci != null) connexionFibonacci.close();
            if (serveur != null) serveur.close();
        } catch (Exception e) {
            System.err.println("[SERVEUR] Erreur lors de la fermeture: " + e.getMessage());
        }
    }
}