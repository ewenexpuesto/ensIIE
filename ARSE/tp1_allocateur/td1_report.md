# Interaction de la pagination avec les caches

Remarque : pour trouver mes réponses dans les fichiers de code à compléter, il suffit de chercher TODO dans l'ensemble des fichiers.

## Analyse d'un benchmark

### Question 1

Cette fonction est codée dans la fichier `bench.c` dans la fonction `benchRead` (ligne 111 à ligne 142) en utilisant le `struct ThreadMainArgs`.

### Question 2 : fonctionnement et but du benchmark

But du benchmark :

- Mesurer le temps d’accès mémoire séquentiel en fonction:
  - de la taille du buffer parcouru
  - du mode d’accès multi‑thread (buffer partagé vs segments distincts)
  - du type d’allocation malloc/mmap classique vs hugetlbfs (huge pages)
- Mesurer aussi le coût de l’allocation pour différentes tailles.
- Le nombre total d'accès mémoire reste constant (via `max_loop`) pour comparer équitablement différentes tailles

Fonctionnement :

- Modes mémoire (variable globale `_benchMode`):
  - `MM_SAME_BUFFER` : tous les threads lisent le même buffer
  - `MM_SAME_BUFFER_WO` : même buffer avec décalage partiel
  - `MM_NOT_SAME_BUFFER` : chaque thread lit une zone distincte
  - `getMinBufferSize(nbThreads)` dimensionne le mapping selon le mode
- Noyau de mesure lecture (`benchRead`) :
  - Chauffe le cache/TLB (quelques passes)
  - Ajuste la boucle externe pour garder constant le nombre total d’accès (`LOOP\_NB0/size`)
  - Parcourt `buffer[j]` par pas `STEP_SIZE`, mesure avec `gettimeofday`
- Multi‑thread (`threadedBench`) :
  - Prépare un `ThreadMainArgs` par thread
  - Lance jusqu’à 32 threads exécutant `benchRead`, puis agrège/affiche
- Mesure d’allocation (`benchAllocator`) :
  - Chronomètre `benchAllocator_core(bufferSize)`
  - Dans `main_huge.c` : `benchAllocator_core` fait `LOOP_ALLOC_NB0` fois mmap d’une zone, écrit chaque élément, puis munmap
- Orchestration (runBench, appelé par main/main_huge) :
  - Parcourt une grille de tailles (à partir de `BUFFER_MIN_SIZE`), vérifie que le mapping est suffisant, lance bench mono ou multi‑thread

### Question 3 : pourquoi préchauffe-t-on le cache

Cela permet d'éviter que la mesure inclue les premiers défauts de cache/TLB. On veut le résultat une fois les données et les instructions déjà dans les caches et TLB sans le coût d’amorçage. Cela réduit le bruit lié aux premiers accès.

### Question 4 : courbe représentant le temps d’exécution en fonction de la taille du buffer dans le benchmark `malloc_bench`

```powershell
./svalat_bench/bench_malloc 1 SAME_BUFFER | tee bench_malloc.out
grep -v '^#' bench_malloc.out | awk '{print $1" "$3}' > data_malloc.dat
```

Cela crée le fichier `data_malloc.dat.`

Ensuite en python, on affiche le résultat (voir `question4.py`).

Cela donne une courbe linéaire.

![Question 4](question4.png)

### Question 5 : que remarque-t-on ? L’utilisation du cache est-elle optimale ? Explication de l’allure de la courbe obtenue

- Temps $\simeq$ taille / bande passante. Une droite indique que plus on lit d’octets, plus le temps augmente linéairement, avec une pente d'environ 128
- En accès séquentiel, la localité spatiale est excellente et les préfetchers font le travail de prélecture efficacement : le débit est stable, d’où la linéarité

### Question 6 : qu'est-ce qu'une huge page ?

Une huge page est une grande page mémoire (souvent 2 Mo ou 1 Go au lieu de 4 Ko) contiguë utilisée pour réduire le nombre de pages à gérer par le processeur et améliorer les performances de la mémoire en diminuant la fragmentation de celle-ci.

### Question 7 : après avoir activé les huge pages, on lance le benchmark correspondant à celles-ci

Réservons les huge pages :

```powershell
sudo sysctl -w vm.nr_hugepages=200
```

Ensuite exécutons le benchmark

```powershell
./svalat_bench/bench_huge 1 SAME_BUFFER | tee bench_huge.out
grep -v '^#' bench_huge.out | awk '{print $1" "$3}' > data_huge.dat
./svalat_bench/bench_huge 4 NOT_SAME_BUFFER | tee bench_huge_4.out
grep -v '^#' bench_huge_4.out | awk '{print $1" "$3}' > data_huge_4.dat
```

Dans les deux cas on obtient la même chose :

![Question7](question7.png)

### Question 8 : l’utilisation du cache est-elle optimale ? Explication de l’allure de la courbe obtenue

Constat : la courbe reste linéaire mais la pente est plus forte. Donc le temps augmente plus vite avec la taille. Donc la bande passante effective est plus faible qu’avec malloc. Cache : l’accès est séquentiel, la localité spatiale est bonne et les préfetchers travaillent.

### Question 9 : quels problèmes peut-on rencontrer avec l'utilisation des huge pages ?

- Échecs d’allocation: besoin de grandes zones physiques contiguës ; si la RAM est fragmentée ou le pool insuffisant, mmap/alloc échoue.
- Coût de démarrage : latence de démarrage plus élevée ; bénéfice nul ou négatif pour petits jeux de données comme ici.

## Création d’un allocateur en mode utilisateur

### Gestion du malloc

#### Question 10 : rôle de `hp_init`

- C’est une fonction d’initialisation marquée `__attribute__((constructor))`, donc appelée automatiquement avant `main()`
- Elle prépare un HugeTLB :

  - Ouvre un fichier dans le système de fichiers hugetlbfs (`FILE_NAME`) en lecture/écriture et enregistre le file descriptor dans `__hp_fd`
  - Effectue un `mmap` d’une région de taille `MEM_SIZE` à l’adresse `ADDR` si fournie
  - Stocke l’adresse de base mappée dans `reserve.mem`
- En cas d’erreur, elle affiche des indications pour configurer le système
- La fonction symétrique `hp_finalize` (marquée `__attribute__((destructor))`) démonte proprement : `munmap`, `close`, puis `unlink`.

#### Question 10 : rôle de `hp_finalize` dans `hp_allocator.c`

- C’est une fonction marquée `__attribute__((destructor))`, donc appelée automatiquement à la fin du programme
- Elle nettoie les ressources associées au pool de huge pages initialisé par `hp_init` :

  - `munmap(reserve.mem, MEM_SIZE)` : démonte la région mémoire mappée (le pool d’allocation)
  - `close(__hp_fd)` : ferme le file descriptor du fichier hugetlbfs
  - `unlink(FILE_NAME)` : supprime l’entrée du fichier dans le hugetlbfs évitant toute fuite de ressources

#### Question 11 : à quoi sert la variable `alloue` et pourquoi elle est déclarée en `static` ?

- La variable `alloue`:

  - C’est un compteur d’octets déjà "consommés” dans le réservoir `reserve.mem` : l’adresse du prochain bloc “neuf” est `reserve.mem + alloue` ("un allocateur n'est que de l'arithmétique de pointeurs")
  - Il sert aussi au contrôle de capacité : on vérifie `MEM_SIZE - alloue < TAILLE_EN_TETE + taille` pour refuser proprement quand il n’y a plus assez de place
- Pourquoi `static`:

  - Pour persister entre les appels de `__hp_malloc`. Sans `static`, la variable serait réinitialisée à 0 à chaque appel, ce qui réécraserait toujours au début.
  - Pour limiter la portée à la fonction : seul `__hp_malloc` y a accès, évitant toute modification externe

#### Question 12 : explication du fonctionnement de la fonction `__hp_malloc`

- Aligne la taille demandée avec `calcule_multiple_align` pour respecter l’alignement maximal
- Cherche d’abord un bloc suffisant dans la liste des blocs libres (libre). Si trouvé, le retire de la liste (éventuellement le découpe) et le retourne
- Sinon, alloue en fin de l’arène mémoire `reserve.mem` (mappée par `hp_init`) :
  - Vérifie la capacité restante (`MEM_SIZE`)
  - Place un en-tête de bloc (`struct bloc`) puis la zone utile
  - Met à jour alloue de `TAILLE_EN_TETE + taille` et initialise l’en-tête (`bloc_init`)
- Retourne le pointeur vers la zone utile (après l’en-tête). En cas d’insuffisance mémoire, retourne `NULL`

#### Questions 14 : limitation de l'allocation

On ne peut pas revenir en arrière si on ne désalloue pas (free).

### Gestion du free

#### Question 15 : explication du fonctionnement de la fonction `recherche_bloc_libre`

- Parcourt la liste chaînée des blocs libres pour trouver le premier bloc de taille $\geq$ taille demandée
- Garde un pointeur sur le bloc précédent pour pouvoir retirer ou mettre à jour les liens
- Si le bloc trouvé est plus grand que nécessaire:
  - S’il reste assez d’espace pour un en-tête + un bloc libre, il le scinde : une partie est rendue à l’utilisateur, le reste reste dans la liste libre
  - Sinon, il retire le bloc entier de la liste libre
- Renvoie le bloc (souvent un `struct bloc*` ou l’adresse utile = `(char*)bloc + TAILLE_EN_TETE`). Renvoie `NULL` si aucun bloc suffisant n’est trouvé.

#### Question 17 : explication du fonctionnement de la fonction `__hp_malloc`

- Aligne la taille demandée avec `calcule_multiple_align`
- Tente de réutiliser un bloc adéquat dans la liste libre via `recherche_bloc_libre` (éventuel découpage).
- Si aucun bloc libre ne convient, alloue en fin de l’arène `reserve.mem` avec un `alloue` : vérifie la place restante, initialise l’en‑tête (`bloc_init`).
- Retourne l’adresse utile, juste après l’en‑tête: `(char*)bloc + TAILLE_EN_TETE`

#### Question 19 : explication du fonctionnement de la fonction `__hp_free`

- Vérifie que `ptr` n’est pas `NULL`
- Retrouve l’en‑tête du bloc : `nouveau = (struct bloc*)((char*)ptr - TAILLE_EN_TETE)`
- Insère ce bloc dans la liste chaînée des blocs libres (`libre`), ici en parcourant jusqu’à la fin puis en l’y ajoutant : `nouveau->suivant = NULL`
- Ne modifie pas alloue ni ne rend la mémoire à l’OS ; le bloc redevient disponible pour de futures allocations

## Bibliothèque dynamique

Avec les binaires, c'est une bibliothèque statique. La libc est une bibliothèse dynamique en `.so`.

Réserver des huge pages :

```powershell
sudo sysctl -w vm.nr_hugepages=200
```

Exécuter le programme :

```powershell
# Aller dans le bon directory
export LD_LIBRARY_PATH=../hp_allocator/hp_allocator_lib/build:$LD_LIBRARY_PATH
./bench_hp_malloc 1 SAME_BUFFER | tee bench_hp_malloc.out
grep -v '^#' bench_hp_malloc.out | awk '{print $1" "$3}' > data_hp_malloc.dat
```

Code python utilisé pour tracer le graphique : `question22.py`

![Question22](question22.png)

Le graphe est le même parce que le temps mesuré est dominé par l’accès mémoire probablement, pas par l’allocateur. Donc c'est un bon allocateur.

## Wrapper la fonction malloc
