import java.io.*;
import java.util.*;

public class MainApp {

    // Cette classe est le point d'entrée du programme
    // Elle guide l'utilisateur pour saisir tous les paramètres de manière interactive
    public static void main(String[] args) throws Exception {
        Scanner clavier = new Scanner(System.in);

        System.out.println("=== Programme Multi-Agents avec Sockets ===");
        System.out.println("Configuration interactive des paramètres");
        System.out.println();

        // Demander le mode
        System.out.println("Choisissez le type d'exécution :");
        System.out.println("1. Test local (tout sur cette machine)");
        System.out.println("2. Serveur (reçoit les données)");
        System.out.println("3. Client Carrés (envoie les carrés)");
        System.out.println("4. Client Fibonacci (envoie les nombres de Fibonacci)");
        System.out.print("Votre choix (1-4) : ");

        int choixMode = clavier.nextInt();
        clavier.nextLine(); // Consommer le retour à la ligne

        switch (choixMode) {
            case 1:
                // Mode local - tout automatique
                System.out.print("Nombre d'éléments par agent : ");
                int nombreElementsLocal = clavier.nextInt();
                lancerModeLocal(nombreElementsLocal);
                break;

            case 2:
                // Mode serveur
                System.out.print("Port d'écoute du serveur : ");
                int portServeur = clavier.nextInt();
                System.out.print("Nombre d'éléments attendus par client : ");
                int nombreServeur = clavier.nextInt();
                lancerServeur(portServeur, nombreServeur);
                break;

            case 3:
                // Mode client carrés
                clavier.nextLine(); // Consommer le retour à la ligne
                System.out.print("Adresse IP du serveur : ");
                String ipCarre = clavier.nextLine();
                System.out.print("Port du serveur : ");
                int portCarre = clavier.nextInt();
                System.out.print("Nombre d'éléments à calculer : ");
                int nombreCarre = clavier.nextInt();
                lancerClientCarre(ipCarre, portCarre, nombreCarre);
                break;

            case 4:
                // Mode client fibonacci
                clavier.nextLine(); // Consommer le retour à la ligne
                System.out.print("Adresse IP du serveur : ");
                String ipFibonacci = clavier.nextLine();
                System.out.print("Port du serveur : ");
                int portFibonacci = clavier.nextInt();
                System.out.print("Nombre d'éléments à calculer : ");
                int nombreFibonacci = clavier.nextInt();
                lancerClientFibonacci(ipFibonacci, portFibonacci, nombreFibonacci);
                break;

            default:
                System.out.println("Choix invalide ! Le programme va se terminer.");
                break;
        }

        clavier.close();
    }

    // Lance le mode local: tout sur une machine
    private static void lancerModeLocal(int nombreElements) throws Exception {
        final int PORT = 8080;
        final String ADRESSE = "localhost";

        System.out.println("=== Test distribué local avec " + nombreElements + " éléments ===");
        System.out.println("Tous les composants tourneront sur " + ADRESSE + ":" + PORT);
        System.out.println();

        // Étape 1: Démarrer le serveur dans un thread séparé
        Thread threadServeur = new Thread(() -> {
            try {
                System.out.println("[LOCAL] Démarrage du serveur...");
                AgClass serveur = new AgClass(PORT, nombreElements);
                serveur.start();
                serveur.join();
                System.out.println("[LOCAL] Serveur terminé");
            } catch (Exception erreur) {
                System.err.println("[LOCAL] Erreur serveur: " + erreur.getMessage());
            }
        });

        // Démarrer le serveur et attendre qu'il soit prêt
        threadServeur.start();
        Thread.sleep(1000);  // Attendre 1 seconde que le serveur démarre

        // Étape 2: Démarrer le client des carrés dans un thread séparé
        Thread threadCarre = new Thread(() -> {
            try {
                System.out.println("[LOCAL] Démarrage du client des carrés...");
                SquareThread clientCarre = new SquareThread(ADRESSE, PORT, nombreElements);
                clientCarre.start();
                clientCarre.join();
                System.out.println("[LOCAL] Client carrés terminé");
            } catch (Exception erreur) {
                System.err.println("[LOCAL] Erreur client carrés: " + erreur.getMessage());
            }
        });

        // Étape 3: Démarrer le client fibonacci dans un thread séparé
        Thread threadFibonacci = new Thread(() -> {
            try {
                System.out.println("[LOCAL] Démarrage du client fibonacci...");
                FiboThread clientFibonacci = new FiboThread(ADRESSE, PORT, nombreElements);
                clientFibonacci.start();
                clientFibonacci.join();
                System.out.println("[LOCAL] Client fibonacci terminé");
            } catch (Exception erreur) {
                System.err.println("[LOCAL] Erreur client fibonacci: " + erreur.getMessage());
            }
        });

        // Lancer les deux clients
        threadCarre.start();
        threadFibonacci.start();

        // Attendre que tout se termine
        threadServeur.join();
        threadCarre.join();
        threadFibonacci.join();

        System.out.println("\n=== Test distribué local terminé avec succès ===");
    }

    // Lance seulement le serveur
    private static void lancerServeur(int port, int nombreElements) throws Exception {
        System.out.println("Démarrage du serveur sur le port " + port + " avec " + nombreElements + " éléments");
        AgClass serveur = new AgClass(port, nombreElements);
        serveur.start();
        serveur.join();
        System.out.println("\n--- Serveur terminé avec succès ---");
    }

    // Lance seulement le client des carrés
    private static void lancerClientCarre(String adresseServeur, int port, int nombreElements) throws Exception {
        System.out.println("Démarrage du client carrés vers " + adresseServeur + ":" + port + " avec " + nombreElements + " éléments");
        SquareThread clientCarre = new SquareThread(adresseServeur, port, nombreElements);
        clientCarre.start();
        clientCarre.join();
        System.out.println("\n--- Client carrés terminé avec succès ---");
    }

    // Lance seulement le client fibonacci
    private static void lancerClientFibonacci(String adresseServeur, int port, int nombreElements) throws Exception {
        System.out.println("Démarrage du client fibonacci vers " + adresseServeur + ":" + port + " avec " + nombreElements + " éléments");
        FiboThread clientFibonacci = new FiboThread(adresseServeur, port, nombreElements);
        clientFibonacci.start();
        clientFibonacci.join();
        System.out.println("\n--- Client fibonacci terminé avec succès ---");
    }
}