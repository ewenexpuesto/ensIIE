# Infos

Pour exécuter, il suffit de compiler avec make et mpirun mlife.

## Questions préliminaires

Pour régler le problème sur les bords, on rajoute une condition aux bords. Donc on passe d'une matrice 50*50 à une matrice 52*52 par exemple.
L'objectif ici est de découper le travail entre les processus. Chaque processus doit avoir son bord.
![ ](20251202_164432.jpg)
