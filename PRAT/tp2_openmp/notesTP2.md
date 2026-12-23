pour question 3, la réponse est non
chaque thread va exécuter chaque opération
la directive for permet de répartir de le travail 
Pas de nouveau thread créé, le travail est réparti
Mais on peut cumuler les clauses avec # pragram omp parallel puis # pragma omp for


critical est pour un groupe, représenté par un mutex, avec lock et unlock

atomic est pour un subset particulier d'opérations

il vaut mieux utiliser un atomic quand c'est possible, et faire une réduction

Question 8
On n'est pas censé avoir le même temps d'exécution, c'est censé aller + vite, même si ce n'est pas memory bound
Si c'est le cas, ajouter schedule(static) sur les boucles for, qui remplace schedule(dynamic)
omg_get_num_threads
utiliser omg_wget_time() pour mesurer pourquoi si ce ne va pas plus vite