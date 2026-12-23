---
date-created: 2025-09-01
tags:
  - courses/computerscience
description:
attachments:
teacher:
info:
---
# Introduction
Système d'exploitation : ensemble de logiciels qui tournent en permanence sur un ordinateur et le contrôlent à partir de son démarrage (boot) en tant que celui-ci est allumé. Le premier est UNIX en 1969 qui est écrit en language C.
Chronologie : 
- temps d'accès découpé à 30 minutes par utilisateur sur cartes perforées (fin des années 40)
- lecture des cartes automatique (début des années 50)
- enchaînement automatique des travaux à l'aide d'un OS primitif, en se souciant des problèmes de sécurité de la mémoire et de l'exécution (fin des années 50
- parallélisation du traitement par lot des tâches de lecture, calcul et impression grâce à des bandes magnétiques entre chaque opération (fin des années 50)
- problème de multiprogrammation pour pouvoir exécuter plusieurs programmes et donc découper la mémoire (début des années 60)
- augmentation du parallélisme en permettant aux programmeurs d'écrire pendant que le programme d'un autre programmeur d'exécute (années 60/70)
- systèmes réparties, entre machines qui sont connectées (années 80) puis apparition de clusters de calcul avec l'augmentation de la vitesse du réseau (massivement parallèle)

Le HPC permet de résoudre des problèmes scientifiques complexes nécessitant une très grande quantité de calculs informatiques (simulation). Les simulations durent autour de 6 mois aujourd'hui, pour une simulation de quelques nanosecondes.
Les numériciens transforment le problème physique.

Pour cela, on représente un objet sous forme de maille et on applique les lois physiques sur chaque maille donc la maille se déforme (résolution d'équation différentielles).
Chaque processeur calcule les forces sur chaque maille et un réseau rapide permet de résoudre l'intéraction des mailles en elles entre les différents tours.
Les supercalculateurs permettent de trouver les 175 milliards de poids de GPT5 par exemple en résolvant autant d'équations pour chaque couple d'entrée/sortie.
Remarques : 
- il peut y avoir des maillages dynamiques pour avoir plus de détails sur certaines parties.
- le maillage peut être long à réaliser
- tout est maillé

Ordre de grandeur de consommation d'un super-calculateur : 10-100 MW.
Un code pour simuler un phénomène physique peut contenir jusqu'à plusieurs millions de lignes de code.
Un centre de données stocke plusieurs centaines de Go par jour.
Sur 10000 nœuds, environ une dizaine tombent en panne par jour.

Un centre est composé de nœuds qui contiennent plusieurs CPU ou GPU.

Il faut aussi prévoir une infrastructure électrique (100 MW)
# Système d'exploitation
Types d'OS : 
- systèmes embarquées (capacités limitées)
- systèmes interactifs (pour les particuliers)
- systèmes temps réel : priorité, pour les robots par exemple

But de l'OS : 
- contrôle toute la sécurité, comme par exemple celle de la tête de lecture du disque dur
- simplifie pour l'utilisateur la gestion des ressources, par exemple "ouvrir un fichier" est connecté à une position d'octet ; c'est une couch d'abstraction

Un OS est compilé avec un compilateur interne.

Un OS gère les processus, mémoire, fichiers, entrées/sorties, ports. C'est le noyau qui effectue ces tâches. Un noyau compte environ 30 millions de lignes de code.

On implémente la protection à l'aide deux mode : mode privilégié/super-utilisateur/kernel vs mode utilisateur. L'OS commence en mode superviseur au moment de démarrer le matériel. Toutefois en mode sudo sur Linux, on n'a pas tous les droits car on ne peut pas déplacer la tête comme l'on veut par exemple. Pour accéder au système, on réalise des appels système, c'est-à-dire que l'on part de l'OS car l'OS a la maitrise de tout en mode kernel. Tous les appels système sont écrits en C (dans le glibc). Exemples d'appels systèmes : open, read, write, close... il y en a plus de 300. Ils permettent de contrôler les processus, manipuler les fichiers, gérer les périphériques, entretenir l'information, communiquer.
## Gestion de processus
Un processus est une tâche.
Il est défini par : 
- un code
- ses données
- sa pile
On aoute en plus de cela dans le registre un compteur ordinal qui contient l'adresse de la prochaine instruction à exécuter. En effet, une instruction est souvent codée sur plusieurs lignes et a pour objectif de modifier la valeur des registres.

Un processus peut prendre 3 états :
- élu (le programme utilise le processeur)
- prêt (exécutable, temporairement arrêté pour laisser un autre processus)
- bloqué (ne peut s'exécuter tant qu'un événement externe ne se produit pas
Le processeur bascule très vite d'un processus à l'autre (timesharig) fonction de comment arrivent les données. 
Le processeur choisit les processus à exécuter.
Un processus essaye de s'exécuter à tout moment sur le processeur, et il attend qu'un processeur pouvant l'exécuter se libère. Un processeur n'est jamais en attente.
C'est l'OS qui gère la procédure d'interruption, c'est-à-dire comment le processus d'interruption fonctionne. Par exemple, l'OS peut dire aux programmes dès qu'il y a des nouvelles données, en remettant en ordre la procédure ordinale. C'est plus efficace que d'avoir un interruption volontaire sur 
Remarque : un processeur peut se placer en IDLE. C'est cela qui apparait 
## Gestion de la mémoire
Objectifs similaire au processeur mais en plus il faut distinguer la mémoire vive/morte.

Mémoire virtuelle : on fait du surbooking car on n'a pas besoin d'avoir tout en mémoire en même temps car le processeur ne gère pas tous les processus en même temps. De plus, on peut décaler des données sur le disque dur si elles ne sont pas trop utilisées.

## Gestion des entrée/sortie
Périphériques par bloc : fixe
Périphériques par caractère : fluide
## Gestion des fichiers
De même, on abstrait les données, c'est-à-dire qu'on a une table de correspondance entre là où les données sont physiquement et là où on voit qu'elle sont à travers l'interface de l'OS.

Gestion de fichiers parallèle : permet d'écrire en parallèle dans le même fichier
## Le démarrage d'un système
Au départ, la mémoire est vide et il n'y a pas d'instruction dans les processeurs.

La première étape est un signal électrique. Le processeur 0 se démarre (bootstrap processor). Il est programmé pour exécuter une instruction spéciale (Basic Input Output System) qui est alimentée par une pile qui fait mourir le PC si elle est à plat ; c'est donc un programme physiquement dans la machine. Le BIOS peut lire tout ce qui peut contenir un OS (données) et connait leur ordre car il peut détecter certaines ressources. Il va chercher l'exécutable qui se situe sur le Master Boot Record pour pouvoir exécuter le Boot Loader qui permet de savoir quel kernel lancer. 

Le kernel a besoin d'une image des drivers, des pilotes pour qu'il commence à connaitre son environnement. Mais c'est une vieille image de l'OS potentiellement. Il change de disque pour regarder. Puis lance le premier processus "init RAM disk" qui charge des modules/drivers et initialise des périphériques.
## Evolution des systèmes d'exploitation
On spécialise les kernels dans certaines tâches pour les systèmes HPC car on n'a pas besoin de la partie graphique.
On essaye aussi de développer des super kernels qui dominent plusieurs kernels qui tournent dans une même machine (micro-kernel)

Virtualisation : permet de faire tourner un OS sur un autre OS.