#include <stdio.h>
#include <stdlib.h>
#include <math.h>
#include <mpi.h>

int main(int argc, char **argv) 
{
    MPI_Init(&argc, &argv);

    int ndims = 2;
    int mesh_size[2] = {100,100};
    int nproc_per_dim[2] = {0, 0};
    int periods_per_dim[2] = {0, 0};
    int rang,nproc;

    MPI_Comm_rank(MPI_COMM_WORLD, &(rang));
    MPI_Comm_size(MPI_COMM_WORLD, &(nproc));

    int err = 0;



    // DEBUT Zone-4-1-A
    // Créer la topologie cartesienne adaptée au nombre de processus à l'aide de MPI_Dims_create et MPI_Cart_create
    // Utiliser man MPI_Dims_create.openmpi pour avoir le man

    MPI_Dims_create(nproc, ndims, nproc_per_dim);
    printf("dims_create\n");

    MPI_Comm Grid_comm;
    MPI_Cart_create(MPI_COMM_WORLD, ndims, nproc_per_dim, periods_per_dim, 0, &Grid_comm); // Attention au &

    if (rang == 0)
    {
        printf("\n dims : %d, nbproc X : %d, nbproc Y : %d, nb_procs_tot (objectif) : %d (%d) \n", \
                ndims,nproc_per_dim[0],nproc_per_dim[1],nproc_per_dim[0]*nproc_per_dim[1],nproc);
        fflush(stdout);
    }
    // FIN Zone-4-1-A



    // DEBUT Zone-4-1-B
    // Une barriere MPI ici permettrait de sérarer les affichages    

    int proc_coords[ndims];
    // Récupérer les coordonnées du rang dans la topologie

    MPI_Cart_coords(Grid_comm, rang, ndims, proc_coords);

    int Q[2], R[2], nloc[ndims], ideb[ndims], ifin[ndims];

    int idim = 0;

    // Calcule le nombre d'éléments associé à chaque processus
    for (idim = 0; idim < ndims; idim++)
    {
    
        Q[idim] = mesh_size[idim] / nproc_per_dim[idim];
        R[idim] = mesh_size[idim] % nproc_per_dim[idim];

        if (proc_coords[idim] < R[idim]) 
        {
            nloc[idim] = Q[idim]+1;
            ideb[idim] = proc_coords[idim] * (Q[idim]+1);
            ifin[idim] = ideb[idim] + nloc[idim];
        } 
        else 
        {
            nloc[idim] = Q[idim];
            ideb[idim] = R[idim] * (Q[idim]+1) + (proc_coords[idim] - R[idim]) * Q[idim];
            ifin[idim] = ideb[idim] + nloc[idim];
        }

    }

    int ntot_per_proc = nloc[0] * nloc[1];

    printf("%d %d %d %d\n", rang, proc_coords[0], proc_coords[1], ntot_per_proc);
    fflush(stdout);

    // Une barriere MPI ici permettrait de sérarer les affichages
    
    int nglob = 0;
    // Faire une réduction pour que le processus 0 récupère le nombre total de mailles
    MPI_Request * request;
    MPI_Reduce(&ntot_per_proc, &nglob, 1, MPI_INT, MPI_SUM, 0, MPI_COMM_WORLD);

    if (rang == 0)
    {
        printf("\n Nombre total de maille (objectif) : %d (%d) \n",nglob,mesh_size[0]*mesh_size[1]);
        fflush(stdout);
    }
    // FIN Zone-4-1-B



    // DEBUT Zone-4-2-A
    // Faire un allgather pour récupérer le nombre de mailles dans tous les autres les autres processus
    int nb_cells_by_proc[ntot_per_proc];
    MPI_Allgather(&ntot_per_proc, 1, MPI_INT, nb_cells_by_proc, 1, MPI_INT, MPI_COMM_WORLD);
    // Pour le non-bloquant (question 2.c), il faut changer juste au-dessus le Allgather en Iallgather, ajouter une request req à la fin et à la fin du calcul (à la fin du programme), ajouter un MPI_Wait(req)

    if (rang == 0)
    {
        int ir;
        for (ir = 0; ir < nproc; ir++)
        { 
            printf("( %d ; %d )\n", ir, nb_cells_by_proc[ir]);
        }
    }
    // FIN Zone-4-2-A



    // DEBUT Zone-4-2-B
    // Faire un allgather pour récupérer le nombre de mailles des processus voisins
    int nb_cells_in_neighbor[4];
    MPI_Neighbor_allgather(&ntot_per_proc, 1, MPI_INT, &nb_cells_in_neighbor, 1, MPI_INT, Grid_comm);

    printf("RANG %d : ( W %d ; E %d ; N %d ; S %d)\n", \
            rang, nb_cells_in_neighbor[0], nb_cells_in_neighbor[1], \
            nb_cells_in_neighbor[2], nb_cells_in_neighbor[3]);
    // FIN Zone-4-2-B

    

    MPI_Finalize();

    return 0;
}

