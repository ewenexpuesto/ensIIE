# Résumé des commandes

## Commandes d'Information et d'État

Ces commandes permettent de consulter l'état du système et des travaux en cours.

- **`sinfo`** : Fournit des informations sur l'état des partitions et des nœuds de calcul.
- **`squeue`** : Permet de consulter l'état des travaux (jobs) en attente ou en cours d'exécution.
- **`sacct`** : Affiche des informations sur l'exécution des jobs passés ou en cours à partir de la base de données de comptabilité.
- **`sstat`** : Donne des informations détaillées et en temps réel sur l'exécution des jobs en cours.

## Commandes de Lancement de Travaux

Il existe trois méthodes principales pour soumettre ou exécuter des tâches.

- **`sbatch`** : Soumet un script pour une exécution asynchrone. Le cycle de vie est géré par Slurm et les sorties sont redirigées vers un fichier.
- **`srun`** : Utilisé pour lancer des processus répartis, comme des programmes MPI. Il peut créer un job directement ou s'exécuter à l'intérieur d'une allocation existante.
- **`salloc`** : Permet de demander une allocation de ressources en temps réel. Elle peut ouvrir un shell interactif associé aux ressources ou exécuter localement un script.

## Commandes de Gestion et d'Interaction

Ces commandes servent à modifier des travaux existants ou à configurer le système.

- **`scancel`** : Transmet un signal à un job ou à une étape de job (job step) pour l'interrompre ou le terminer immédiatement.
- **`scontrol`** : Outil d'administration permettant d'obtenir ou de modifier la configuration de Slurm et l'état des entités (nœuds, jobs, etc.).
- **`sacctmgr`** : Permet de gérer la configuration de la base de données, comme les comptes, les utilisateurs et les Qualités de Service (QOS).
- **`sattach`** : Permet de se connecter et d'interagir avec un job batch en cours de manière interactive.
