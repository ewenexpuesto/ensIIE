#include <stdio.h>
#include <mpi.h>

int main(int argc, char **argv)
{
    int rank, vois, to_send, to_recv, flag;
    MPI_Request req1, req2; // ici on déclare deux requêtes

    MPI_Init(&argc, &argv);
    MPI_Comm_rank(MPI_COMM_WORLD, &rank);

    if (rank <=1 )
    {
        vois = (rank + 1) % 2;

        to_send = rank;

        // ceci ne fonctionne pas
        // MPI_Issend(&to_send, 1, MPI_INT, vois, 1000, MPI_COMM_WORLD, &req1);
        // MPI_Wait(&req1, MPI_STATUS_IGNORE);

        // MPI_Irecv(&to_recv, 1, MPI_INT, vois, 1000, MPI_COMM_WORLD, &req2);
        // MPI_Wait(&req2, MPI_STATUS_IGNORE);

        MPI_Issend(&to_send, 1, MPI_INT, vois, 1000, MPI_COMM_WORLD, &req1); // ici comme c'est non bloquant on peut faire le receive juste après
        MPI_Irecv(&to_recv, 1, MPI_INT, vois, 1000, MPI_COMM_WORLD, &req2);
        MPI_Wait(&req1, MPI_STATUS_IGNORE);
        MPI_Wait(&req2, MPI_STATUS_IGNORE);
        // On peut aussi inverser les Wait et remplacer le Irecv + Wait par un Recv bloquant

        // Le Test peut être utilisé pour mais dans une boucle

        // Une autre variante est d'utiliser MPI_Waitall : 
        MPI_Issend(&to_send, 1, MPI_INT, vois, 1000, MPI_COMM_WORLD, &req1);
        MPI_Irecv(&to_recv, 1, MPI_INT, vois, 1000, MPI_COMM_WORLD, &req2);
        MPI_Waitall(2, req, MPI_STATUSES_IGNORE); // Le tout est bloqué quand une reqête n'est pas terminée avec req qui est un MPI_Request req[2] et un pluriel sur MPI_STATUSES

        printf("P%d : received value from P%d = %d\n", rank, vois, to_recv);
    }

    MPI_Finalize();
    return 0;
}

