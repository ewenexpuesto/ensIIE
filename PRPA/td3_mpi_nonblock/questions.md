Question 2 : c, on attend le retour de toutes les requêtes écrites dans les arguments
Question 3 : oui car il faut terminer les requêtes (Wait, Test, WaitAll)
Question 4 : oui car émettre un ordre puis tout de suite le wait est équivalent à un send bloquant

Exercice 3 : la travail est ditribué comme aléatoirement à chaque tour de boucle. L'idée est d'optimiser pour que les gens travaillent en continu. On utiliser du MPI_Allreduce aevc un Test
Avec le premier programme non optimisé sans communication non bloquante, on obtient une vitesse d'exécution de :

```
P1, global_wl(=431)>=goal_wl(=400) (local_wl=66) in 12 iterations Telaps=99.0057 s
P2, global_wl(=431)>=goal_wl(=400) (local_wl=51) in 12 iterations Telaps=99.0057 s
P4, global_wl(=431)>=goal_wl(=400) (local_wl=49) in 12 iterations Telaps=99.0058 s
P7, global_wl(=431)>=goal_wl(=400) (local_wl=46) in 12 iterations Telaps=99.0057 s
P5, global_wl(=431)>=goal_wl(=400) (local_wl=53) in 12 iterations Telaps=99.0056 s
P0, global_wl(=431)>=goal_wl(=400) (local_wl=56) in 12 iterations Telaps=99.0058 s
P6, global_wl(=431)>=goal_wl(=400) (local_wl=57) in 12 iterations Telaps=99.0056 s
P3, global_wl(=431)>=goal_wl(=400) (local_wl=53) in 12 iterations Telaps=99.0057 s
```

Principe : chaque point d'interrogation est un Test de savoir si le travail local est terminé. Le global workload est atteint au dernier Iallreduce et chacun continue de travailler.
![Photo](20251007_171628.jpg)


Exercice 4 : just des Send crée très vite des deadlocks
