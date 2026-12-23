---
date-created: 
tags: 
description: 
attachments: 
teacher: 
info:
---
[[PRPA 23 1.pdf]]
# Introduction
Principe : diviser pour mieux régner
Exemple : résoudre un puzzle en groupe plutôt qu'à une personne, avec des données différentes
Le parallélisme est partout avec le multicœur
Le problème est de savoir bien découper le problème spécialisé pour chaque ressource mais aussi pour que chacune soit occupée

Au départ, un ordinateur était un Arithmetic and Logical Unit qui fait des opérations arithmétiques et logiques, et une mémoire.
Pour augmenter la vitesse de calcul, la diminution de la distance entre les composants (taille des bus puis des gravures) permet d'accélèrer l'horloge.

Mais au fil du temps le CPU est devenu beaucoup plus performant que la RAM. Ainsi on construit plusieurs niveaux de cache qui sont plus chers d'autant ils sont proches. 
Remarque : accéder à la case 0 d'un tableau permet d'accéder à toute une ligne du tableau

Autre problème : la petitesse des composants et la fréquence rend difficile la dissipation de la chaleur. Donc on divise le CPU en cœurs pour que la chaleur soit non plus quadratique mais proportionnelle à la taille des transistors.

On a ajouté une dernier niveau de cache qui est partagé, et aussi un High Bandwidth Memory qui permet d'accéder à la mémoire sans limite de canal. Elle coûte plus cher que la RAM donc il faut bien choisir les données qui y vont.

On a ensuite ajouté des accélérateurs pour faire des calculs spécialisés contrairement au CPU. Donc on peut optimiser son architecture matérielle. Donc les composants peuvent être plus petits et consommer moins.
Le calcul scientifique sur GPU est né afin d'optimiser l'utilisation des GPU, c'est-à-dire essayer de les utiliser pour autre chose que du graphique.

Ensuite, on superpose les nœuds entre eux.

Applications : 
- sécurité des véhicules
- chimie
- bio-informatique
- météo
- IA

Indice de confiance en météo : on a exécuté la simulation plusieurs fois et on est tombé un certain nombre de fois sur la prédiction que l'on publie

Thread : implémentation d'une action sous forme de séquence logiques
Processus : instance d'un programme

Il y a des questions d'ordonnancement. Par exemple, pour calculer une somme il faut être sûr de lire la valeur des deux variables sommées avant. Ce sont des dépendances de producteur/consommateur. Pur cela, on construit un graphe de dépendances.

Extensibilité/scalabilité : quand on divise une tache par x, on cherche à atteindre une performance fois x par rapport à un cœur simple.

En réalité, un PC réalise du parallélisme simulé, c'est-à-dire que chaque tâche est découpé en parallèle en toutes petites tâches et les autres sont interrompues sans que l'humain ne s'en rende compte.
# Parallélismes
Il existe différents types de parallélismes : 
- parallélisme de contrôle : se base sur le graphe de dépendance, c'est compliqué car il faut réfléchir à organiser les tâches ensemble
- parallélisme de flux, comme les chaînes de montage, où les capacités de calcul sont spécialisées et le travail s'effectue à la chaîne une après l'autre en continue
- parallélisme de données, où les capacités de calcul sont plus générales et elles commencent en même temps, c'est le plus facile à implémenter

Parallélisme de la mémoire : 
- mémoire partagée : comme si toutes les pièces d'un puzzle étaient au milieu de la table ; le problème est de ne pas écrire au même endroit qu'un autre lit en communicant (message passing) ; exemple : avec un seul GPU
- mémoire distribuée
Il y a aussi la programmation hybride car la mémoire partagée est efficace en intra-noeuds mais distribuée est efficace quand on communique.
La programmation peut aussi être hétérogène en combinant GPU et CPU.

Différence entre MPI et NCCL : c'est la même que la différence entre CPU et GPU.

Vectorization allows to use all computational ressources in one instruction. L'efficacité de cette opération dépend de la taille du vecteur.
Le plus important est la partie mémoire distribuée et pas partagée.

# Message passing
Message passing : besoin d'un adresse de receveur/envoyeur en mémoire et de la taille du message.

Exemple : pour calculer une grande somme avec deux unités de calcul, on peut diviser la somme en deux et calculer deux sommes partielles avec deux variables. A la fin, une des deux unités envoie son résultat à l'autre `send(ID_receiver, buffer, ID_sender)` et similairement l'autre a une fonction `receive(ID_sender, buffer, ID_receiver)`. Il ne faut pas créer de deadlock, c'est-à-dire que chaque envoie doit être associé à une réception.

Les vendeurs de machines proposent plusieurs implémentations MPI basées sur deux standard open source :
- OpenMPI
- MPICH2

```C
#include <stdio.h>
/* MPI function signatures */
#include <mpi.h>

int main(int argc, char **argv)
{
    /* Initialization of MPI */
    MPI_Init(&argc, &argv);

    printf("Hello World!\n");

    /* Finalization of MPI */
    MPI_Finalize();
    return 0;
}
```

Compilation : 
```bash
gcc -I/dir/mpi/include -o filename filename.c -L/dir/mpi/lib -lmpi
```

Exécution : 
Un job manager récupère les demandes de tous les utilisateurs pour répartir les tâches. Par exemple, `srun -n 4./hello` exécute 4 fois le programme `hello` écrit en C ou Fortran.
Il découpe l'instance MPI en petites tranches sur lesquelles sont exécutés d'autres programmes par l'OS.

# Communicateur : MPI send, MPI receive
Communicateur : ensemble de processus + contexte de communication. C'est l'équivalent de la langue parlée.

Pour récupérer le nombre de processus
```C
#include <stdio.h>
#include <mpi.h>

int main(int argc, char **argv) {
    int N;
    MPI_Init(&argc, &argv);
    MPI_Comm_size(MPI_COMM_WORLD, &N);
    printf("Number of processes = %d\n", N);
    MPI_Finalize();
    return 0;
}
```

Cela affiche que chaque processus est conscient qu'il y a 4 processus.
```bash
% srun -n 4 ./a.out
Number of processes : 4
Number of processes : 4
Number of processes : 4
Number of processes : 4
%
```

Pour identifier l'identifiant d'un processus MPI dans un communicateur : 
```C
int MPI_Comm_rank(MPI_Comm comm, int *rank);
```

Ainsi ce code
```C
#include <stdio.h>
#include <mpi.h>

int main(int argc, char **argv) {
    int N, me;
    MPI_Init(&argc, &argv);
    MPI_Comm_size(MPI_COMM_WORLD, &N);
    MPI_Comm_rank(MPI_COMM_WORLD, &me);
    printf("My rank is %d out of %d\n", me, N);
    MPI_Finalize();
    return 0;
}
```

Renvoie 
```bash
% srun -n 4 ./a.out
My rank is 1 out of 4
My rank is 0 out of 4
My rank is 3 out of 4
My rank is 2 out of 4
%
```

Pour écrire une fonction send, il faut : 
- la taille du message en bits
- le nombre d'éléments
- le type de données, qui fait partie de données définies par MPI
- destinataire
- ID

Une fonction `receive` contient les mêmes informations avec en plus `MPI_Status *status` 
```C
struct MPI_Status{
    int MPI_SOURCE; /* message sender (useful w/ MPI_ANY_SOURCE argument) */
    int MPI_TAG; /* message tag (useful w/ MPI_ANY_TAG argument) */
    int MPI_ERROR; /* error code */
};
```

Pour optimiser le calcul, chaque cœur doit recevoir de chaque source.

En réalité, il y a différents de message. "Eager" envoie tout rapidement et "Rendez-vous" envoie plus lentement des messages destinés. Pour un rendez-vous, avant d'envoyer le message, on envoie et reçoit d'abord un message pour connaître la taille maximale des messages. Le protocole "Short" envoie juste les métadonnées.
Un protocole de message contient des métadonnées comme une enveloppe qui dit le chemin à suivre électroniquement.

Pour réaliser une opération, il y a 3 étapes : 
- start
- completion
- free

Mode buffered : pouvoir regarder les pièces de puzzle dans le tas quand on a complété les tâches, le message est copié de façon temporaire par MPI avant de rendre la main au programme
Mode synchronisé : comme le protocole rendez-vous mais ce n'est pas avec la carte réseau, mais attend que le receive soit posté. C'est le mode bloqué : la donnée est placée dans le buffer passé en argument das le sens où il y a une copie
Mode standard : en fonction de la taille par rapport à un seuil, applique le mode bufferisé ou synchronisé. Il faut qu'il y en ai une qui fasse un receive par exemple pendant que tous les autres font un send pour éviter les deadlocks.
[[PRPA 23 2.pdf]]
# Communication collective
Types de communications : 
- one-to-one
- one-to-all
- all-to-one
- all-to-all

Pour synchroniser les activités, une méthode naïve est d'utiliser une barrière où tout le monde attend. Il n'y a pas d'échange de données avec une barrière, uste tout le monde attend. Une barrière n'est pas une communication car il n'y a pas d'échange de données.
## Broadcast
Broadcast : tout le monde diffuse sa donnée dans le buffer eds autres. La signature d'un broadcast est donc :
```C
int MPI_Bcast (
    void *buf,           /* (inout) */
    int count,           /* (in) */
    MPI_Datatype datatype, /* (in) */
    int root,            /* (in) */
    MPI_Comm comm        /* (in) */
);
```
Le root est soit là où on doit envoyer le message pour ceux qui envoient où soit où on doit le recevoir.
## Scatter
One-to-all. Permet d'envoyer soit un élément à tout le monde, soit deux etc. mais dans l'ordre des données.
Signature :
```C
int MPI_Scatter (
    void *sendbuf,           /* (in) */
    int sendcount,           /* (in) */
    MPI_Datatype sndtatyp,   /* (in) */
    void *recvbuf,           /* (out) */
    int recvcount,           /* (in) */
    MPI_Datatype rcvtatyp,   /* (in) */
    int root,                /* (in) */
    MPI_Comm comm            /* (in) */
);
```
## Gather
All-to-one, chacun envoie sa contribution dans un fichier. Même signature.
## Allgather
Conceptuellement c'est un gather + broadcast
## Alltoall
C'est la transposée d'un allgather, comme si on faisait tous les scatter d'affilée.
## Reduction
Scatter + opération sur des éléments
## Variable size
Et on peut faire la même chose mais avec une variation de la taille. La taille du buffer n'est pas un multiple du nombre de processus.

Donc la signature contient des tableaux désormais, notamment pour `sendcounts` pour dire combien on envoie de données pour chaque case du tableau

Remarque : reduce-scatter est un reduce suivi d'un scatterv.

Alltoallw est un all-to-all v et v, donc la taille des buffers n'est plus régulière donc on a en plus un tableau de `sendtype`.

Reduce-scatter block : reduce suivi d'un scatter
Reduce-scatter : reduce scatter v

Partial reduction
# Collectives
