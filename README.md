# IFT2015 – Projet 2 : Nos ancêtres communs

Projet réalisé dans le cadre du cours **IFT2015 (Structures de données)** à l'Université de Montréal.  
Cette application implémente une plate-forme de **simulation d'événements discrets aléatoires** modélisant l'évolution démographique d'une population humaine virtuelle (*sims*), suivie d'une analyse rétrospective de la **coalescence des lignées ancestrales** (recherche d'« Adam » et d'« Ève »).

---

## Fonctionnalités

- **Simulation d'événements discrets & Démographie réaliste :**
  - Modélisation des durées de vie selon la loi de **Gompertz-Makeham** (combinant un taux d'accident constant et une mortalité croissant exponentiellement avec l'âge).
  - Processus de reproduction décrit par un **processus de Poisson** avec ajustement automatique du taux de natalité ($r = 2.0 / \text{espérance de vie reproductive}$) afin de stabiliser la taille de la population autour de $n$.
  - Gestion des relations de couple et d'un paramètre de fidélité ($f = 90\%$ par défaut).

- **Structures de données génériques :**
  - **Tas binaire générique (`MinHeap<T>`)** implémenté à partir de zéro, supportant à la fois l'ordre naturel (`Comparable`) et des comparateurs personnalisés (`Comparator`), ainsi que l'accès direct en $O(1)$ par indice pour le tirage uniforme de partenaires.
  - **File de priorité d'événements (`eventQ`)** ordonnée chronologiquement (`BIRTH`, `DEATH`, `MATING`).
  - **Suivi de la population vivante** via un tas trié par date de décès permettant une purge efficace des individus décédés.

- **Analyse de la coalescence des lignées :**
  - Remontée temporelle séparée des lignées paternelles (aïeux) et maternelles (aïeules) à partir de la population vivante finale à $t_{\max}$.
  - Combinaison d'un tas minimum (ordonné par date de naissance décroissante pour traiter les ancêtres les plus jeunes en premier) et d'une table de hachage (`java.util.HashSet`) pour détecter les fusions de lignées en $O(1)$ amorti.

- **Sortie empirique sur flux standard :**
  - Échantillonnage de la taille de la population tous les $100$ ans.
  - Émission des séries de points $(t, n_{\text{lignées}})$ pour les lignées paternelles et maternelles directement sur `System.out`.

---

## Structure du Répertoire

```text
.
├── pedigree/
│   ├── AgeModel.java         # Loi de Gompertz-Makeham, processus de Poisson et intégration numérique
│   ├── Coalescence.java      # Algorithme de remontée généalogique et détection des fusions de lignées
│   ├── Event.java            # Représentation des événements discrets (naissance, mort, accouplement)
│   ├── Main.java             # Point d'entrée de l'application en ligne de commande
│   ├── MinHeap.java          # Implémentation générique d'un tas binaire minimum
│   ├── Sim.java              # Modèle d'un individu (parents, dates de vie, sexe, partenaire)
│   └── Simulation.java       # Moteur principal de la simulation événementielle
├── Manifest.txt              # Configuration du point d'entrée pour le JAR exécutable
├── .gitignore                # Fichiers exclus du suivi de version
└── README.md
```

---

## Prérequis

- **Java Development Kit (JDK) :** Version 17 ou plus récente (`javac`, `jar`) — requis pour le support des `record` et des expressions `switch`.
- *(Optionnel)* Un outil de visualisation de données (Python/Matplotlib, R, Gnuplot ou Excel) pour tracer les courbes de coalescence à partir de la sortie standard.

---

## Compilation et Packaging

Compiler l'ensemble des fichiers sources Java :

```bash
javac pedigree/*.java
```

Créer l'archive exécutable `pedigree.jar` :

Conformément aux consignes de remise, l'archive exécutable inclut à la fois les fichiers compilés (`.class`) et les fichiers sources (`.java`).

```bash
jar cfm pedigree.jar Manifest.txt pedigree/*.class pedigree/*.java
```

*(Note : Le fichier `Manifest.txt` doit contenir la ligne `Main-Class: pedigree.Main` suivie d'un saut de ligne.)*

---

## Utilisation

L'application prend deux arguments obligatoires en ligne de commande :
1. **`n`** : la taille initiale de la population fondatrice à $t = 0$ (ex. `n >= 1000`).
2. **`tMax`** : l'horizon temporel maximal de la simulation en années (ex. `tMax >= 10 * n`).

```bash
java -jar pedigree.jar <n> <tMax> > <sortie.txt>
```

Exemple complet :

```bash
# Simulation d'une population de 5000 fondateurs sur 20 000 ans
java -jar pedigree.jar 5000 20000 > resultats_5000_20000.txt
```

---

## Format de la Sortie Standard

Le programme affiche trois séries de données tabulées sur `System.out` :
1. **Évolution de la population :** paires `(temps, taille_population)` échantillonnées tous les $100$ ans.
2. **Coalescence paternelle (aïeux) :** paires `(temps, nombre_lignées_paternelles)` depuis $t_{\max}$ jusqu'à la coalescence complète $(t_0, 1)$ ou aux fondateurs $(0, n_0)$.
3. **Coalescence maternelle (aïeules) :** paires `(temps, nombre_lignées_maternelles)` sur le même intervalle.

---

## Auteurs

- **Ali Radwan**
- **Gedeon Mubenga**

Université de Montréal – Trimestre d'Automne 2026
