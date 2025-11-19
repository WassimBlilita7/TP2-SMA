# Système Multi-Agents Distribué avec Sockets

Ce projet implémente un système multi-agents distribué où les agents communiquent via des sockets TCP au lieu d'utiliser des pipes locaux.

## Architecture

Le système est composé de trois agents :

1. **AgClass** (Serveur) : Collecte et trie les données reçues des deux autres agents
2. **SquareThread** (Client) : Génère des carrés (1², 2², 3², ..., n²)
3. **FiboThread** (Client) : Génère des nombres de Fibonacci (0, 1, 1, 2, 3, 5, ...)

## Prérequis

- Java 8 ou supérieur installé sur toutes les machines
- Les machines doivent être sur le même réseau ou accessibles via Internet
- Les ports utilisés doivent être ouverts dans les firewalls

## Compilation

```bash
# Depuis le répertoire racine du projet
javac -d build/classes src/*.java
```

## Utilisation

Le programme supporte plusieurs modes d'exécution :

- **Mode local** : Test complet sur une seule machine
- **Mode serveur** : Lance uniquement le serveur AgClass
- **Mode client** : Lance uniquement un client (square ou fibo)

## Déploiement et Exécution

### Mode Local (Test sur une seule machine)

Pour tester le système sur une seule machine avant le déploiement distribué :

```bash
java -cp build/classes MainApp local <n>
```

**Exemple :**
```bash
java -cp build/classes MainApp local 5
```

Ce mode lance automatiquement :
- Le serveur AgClass sur localhost:8080
- Le client Square qui se connecte au serveur
- Le client Fibo qui se connecte au serveur

Tous les composants communiquent via sockets TCP même en local.

**Exemple de sortie pour `java -cp build/classes MainApp local 3` :**
```
=== Test distribué local avec 3 éléments ===
Tous les composants tourneront sur localhost:8080

[LOCAL] Démarrage du serveur...
[SERVEUR] Démarrage du serveur sur le port 8080
[SERVEUR] En attente de connexions...
[LOCAL] Démarrage du client des carrés...
[LOCAL] Démarrage du client fibonacci...
[CARRE] Connexion au serveur localhost:8080
[FIBONACCI] Connexion au serveur localhost:8080
[CARRE] Connecté! Début de l'envoi des carrés...
[SERVEUR] Client Carre connecté depuis: /127.0.0.1
[FIBONACCI] Connecté! Début de l'envoi des nombres de Fibonacci...
[SERVEUR] Client Fibonacci connecté depuis: /127.0.0.1
[CARRE] Envoyé: 1 (carré de 1)
[SERVEUR] Reçu de Carre: 1
[SERVEUR] Reçu de Fibonacci: 0
Liste actuelle: 0 1
[CARRE] Envoyé: 4 (carré de 2)
[SERVEUR] Reçu de Carre: 4
[SERVEUR] Reçu de Fibonacci: 1
Liste actuelle: 0 1 1 4
[CARRE] Envoyé: 9 (carré de 3)
[SERVEUR] Reçu de Carre: 9
Liste actuelle: 0 1 1 4 9
[SERVEUR] Reçu de Fibonacci: 1
Liste actuelle: 0 1 1 1 4 9
[SERVEUR] Toutes les données reçues. Fermeture des connexions.
=== Test distribué local terminé avec succès ===
```

### Déploiement distribué sur plusieurs machines

#### Étape 1 : Démarrer le serveur (AgClass)

Sur la machine qui fera office de serveur, exécutez :

```bash
java -cp build/classes MainApp server <port> <n>
```

**Paramètres :**
- `<port>` : Port d'écoute du serveur (ex: 8080)
- `<n>` : Nombre d'éléments à générer par agent (ex: 5)

**Exemple :**
```bash
java -cp build/classes MainApp server 8080 5
```

Le serveur attendra les connexions des deux clients avant de commencer le traitement.

### Étape 2 : Démarrer le client Square (sur une machine différente)

Sur une autre machine, exécutez :

```bash
java -cp build/classes MainApp square <server_host> <server_port> <n>
```

**Paramètres :**
- `<server_host>` : Adresse IP ou nom d'hôte du serveur
- `<server_port>` : Port du serveur
- `<n>` : Nombre d'éléments à générer (doit être le même que celui du serveur)

**Exemple :**
```bash
java -cp build/classes MainApp square 192.168.1.100 8080 5
```

### Étape 3 : Démarrer le client Fibo (sur une troisième machine)

Sur une troisième machine, exécutez :

```bash
java -cp build/classes MainApp fibo <server_host> <server_port> <n>
```

**Paramètres :**
- `<server_host>` : Adresse IP ou nom d'hôte du serveur
- `<server_port>` : Port du serveur
- `<n>` : Nombre d'éléments à générer (doit être le même que celui du serveur)

**Exemple :**
```bash
java -cp build/classes MainApp fibo 192.168.1.100 8080 5
```

## Ordre d'exécution

1. **Démarrez toujours le serveur en premier** - Il attend les connexions
2. Démarrez les clients (Carrés et Fibonacci) dans n'importe quel ordre
3. Le serveur commencera automatiquement le traitement une fois les deux clients connectés

## Exemples d'utilisation

### Test local sur une seule machine
```bash
java -cp build/classes MainApp local 5
```

### Déploiement distribué avec 3 machines

#### Machine 1 (Serveur - IP: 192.168.1.100)
```bash
java -cp build/classes MainApp server 8080 5
```

#### Machine 2 (Client Carrés)
```bash
java -cp build/classes MainApp square 192.168.1.100 8080 5
```

#### Machine 3 (Client Fibonacci)
```bash
java -cp build/classes MainApp fibo 192.168.1.100 8080 5
```

## Sortie attendue

Le serveur affichera :
- Les connexions des clients
- Les valeurs reçues de chaque agent
- La liste triée mise à jour à chaque réception

**Exemple de sortie pour n=3 :**
```
[Classeur] Starting server on port 8080
[Classeur] Waiting for connections...
[Classeur] Square agent connected from: /192.168.1.101
[Classeur] Fibo agent connected from: /192.168.1.102
[Classeur] Received from Square: 1
Liste actuelle 1
[Classeur] Received from Fibo: 0
Liste actuelle 0 1
[Classeur] Received from Square: 4
Liste actuelle 0 1 4
[Classeur] Received from Fibo: 1
Liste actuelle 0 1 1 4
[Classeur] Received from Square: 9
Liste actuelle 0 1 1 4 9
[Classeur] Received from Fibo: 1
Liste actuelle 0 1 1 1 4 9
[Classeur] All data received. Closing connections.
```

## Dépannage

### Problèmes de connexion
- Vérifiez que l'adresse IP du serveur est correcte
- Assurez-vous que le port n'est pas déjà utilisé
- Vérifiez que les firewalls autorisent les connexions sur le port choisi

### Erreurs de compilation
- Assurez-vous d'avoir Java installé : `java -version`
- Vérifiez que le classpath pointe vers le bon répertoire des classes compilées

### Ordre d'exécution incorrect
- Le serveur doit toujours être démarré en premier
- Les clients se connecteront automatiquement au serveur

## Fonctionnement technique

- Le serveur utilise `ServerSocket` pour écouter les connexions entrantes
- Les clients utilisent `Socket` pour se connecter au serveur
- La communication se fait via `DataInputStream`/`DataOutputStream` pour l'échange d'entiers
- Le serveur maintient une `PriorityBlockingQueue` pour stocker et trier les valeurs reçues
- Chaque agent s'exécute dans son propre thread pour permettre un traitement asynchrone
