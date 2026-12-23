- WIP
    - Luc:
        - try fix 2dho
        - 3d visualisation of young
        - importer le polynome d'hermite
        - restructurer le projet (partie C++)
        - ajouter l'implémentation des autres solutions de hermite
        - diapo, encore à faire : les vidéos à la fin, le solver.py et les trucs de luc, et les use case #
    - Ewen:
        - Coder les 3 FTCS, BTCS, CTCS et se rendre compte que le BTCS ne sert pas à grand chose. tester la rapidité d'exécutions des 3 solvers et montrer que BCTS ne sert à rien, et étudier leur divergence en regardant les schémas de sortie
        - Les données paddées n'ont pas besoin d'être intermédiaire, les rajouter dans les solver
        - Monitoring -> ok, génère à partir de la database
        - pouvoir repartir d'un état intermédiaire
        - Ajoute la pipeline sh
        - diapo, encore à faire : les vidéos à la fin, le solver.py et les trucs de luc, et les use case #, et le mongo.py
        - CTCS, BTCS et FTCS ont des temps différents mais des steps différents aussi

- Passer en 3d, Visualisation : module ET argument
- documentation
- Meilleur découpage des données (vrai possibilités de run une config)
- calculer l'erreur sur un plot 1D
- ajouter des exception/except et swig
- 2D-HO solutions -> check the stationarity of some HO solutions, c'est-à-dire regarder la norme des solutions
- Output : montrer la partie réelle et imaginaire de la fonction d'onde avec paraview
- tester avec d'autres solutions que celle de plus basse énergie pour la gaussienne


Utiliser un format binaire pour je pas étre missleadint
Utiliser un chemin vers des matrices
Ranger le Json : des commentaires, des sections,
Json d'exemples

Argparse

Fichiers d'exemples qui correspondent à un cas physique

Un script Bash qui fait le cas physique
Readme qui explique le cas physique.

S

Type d'approximation

Utiliser des classes plutôt.

Façon de faire sans utiliser les bords

D'autres solutions d

On a un potentiel avec des fréquences différentes de la fonction psi

Ajouter argument, phase, 

ne pas avoir besoin de réécrire les 0s

ajouter les autres solutions

deepen young experiment
