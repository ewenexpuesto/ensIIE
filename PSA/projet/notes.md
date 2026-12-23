## Done

- importation de la base utilisée dans les projets précédents
- préparation des supports de présentation
- formalisation de la structure du projet
- normaliser la fonction psi_0 au début en calculant sa norme et divisant par la racine, en intégrant non pas grâce à Gauss-Hermite car le step est constant donc il faut utiliser Riemann (rectangle/trapèze)
- ajouter une bordure en mettant un 0
- on a réalisé un script qui permet d'afficher le vtk mais on va plutôt utiliser paraview pour faire cela
- on a choisi d'utiliser un grid
- le fichier generate_example.json.py permet de générer un champ d'exemple en suivant le psi_0 du cours (3e exemple le + simple de gaussian wave packet with initial speed)
- dans le .json, on a décidé de ne pas mettre les x et y car on peut les retrouver avec un linspace et les données qui sont déjà dans le json
- ajout d'un potentiel infini -> non
- On a une seule database, avec chaque collection qui est un phi_i, ou V. J'ai réalisé une fichier mongo avec des fonctions de base pour mongo db qui vont revenir. Je l'ai fait sous forme d'objet car il y a des fonctions qui prennent des arguments différents et qui font le même travail



Monitoring en temps réel pendant le calcul matriciel
Déployer en Docker
Il faut que le code est interrompu (kill), il puisse être relancé. Il faut avoir la possibilité de lancer le post processor avec des résultats intermédiaires

Ici on cherche les solutions temporelles
Le \hat{V} est choisi par l'utilisateur, par exemple reprendre l'oscillateur harmonique
L'utilisateur rentre aussi la fonction d'onde choisie
Et le début et la fin du maillage, la valeur est nulle en dehors du domaine

Pour cela, il est conseillé de d'abord remplir la database .json avec les paramètres, pusi d'avoir un premier code python qui génère le field, un solver python/cpp qui read/write dans la database puis un post processor (reprendre le post-processor dans un autre mode) qui lit la database résultat et écrit dans un ficher vtk

Physical applications : 
2D-HO solutions -> check the stationarity of some HO solutions, c'est-à-dire regarder la norme des solutions

Output : montrer la partie réelle et imaginaire de la fonction d'onde avec paraview

save à chaque instant ? une fois par heure ?

Coder les 3 FTCS, BTCS, CTCS et se rendre compte que le BTCS ne sert pas à grand chose.

# Convertir python en C/C++
Pointeur * self vide si notre fonction n'est pas une méthode mais juste une fonction
Après il faut covertir les données
Python fait des arguments nommés qu'il n'y a pas en c++
Voir dans l'exemple du cours le arman pi, il faut installer setup tools - vm pour utiliser le armadillo

Mettre les bindings ailleurs que dans le principal

Pour visualiser, utiliser polydata, ou structural grid 
PyEVTK pour cela sans dépendance à VTK



Done 

https://www.shellcheck.net/
https://sourceforge.net/projects/armanpy/files/armanpy-0.1.4.zip/download


# Notes de la présentation intermédiaire : 
normalisation pas obligatoire
.sh
utiliser autre que json, comme du csv, ne pas utiliser à l'intermédiare
Les données paddées n'ont pas besoin d'être intermédiaire, les rajouter dans les solver
l'utilisateur génère les matrices
S'il doit rentrer une matrice il rentre un png, arma, vtr
Mieux organiser le json, des commentaires
Mettre dans le readme les dépendances externes
Mieux ranger le diapo 13 pour un script bash pour chaque cas physique
Mettre dans le readme comment utiliser
it ftcs à faire en c++ avec des objets -> on peut faire sans remettre à 0 sur les bords, sans read write, juste en read les bords
slide 24 -> le schéma fonctionne
d'autres solutions que la plus basse énergie pas que la gaussienne
changer le potentiel pour la 25 il y a un souci ce n'est pas censé bougé
26 : N devrait être un psi0
L'utilisateur choisit si on montre le module, l'argument


# Done since the présentation intermédiaire :
Mongodb
Now ctcs and btcs work
Sh instead of makefile

use case #0