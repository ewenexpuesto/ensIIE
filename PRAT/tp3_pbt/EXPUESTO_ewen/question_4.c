#include <pth.h>
#include <stdio.h>
#include <stdlib.h>
#include <time.h>

void *count(void *args)
{
    int cnt=0;
    long début = ((long*) args)[0];
    long fin = ((long*) args)[1];
    for (long i = début; i < fin; i++)
    {
        cnt++;
    }
    return NULL;
}

int main(int argc, char *argv[])
{
    clock_t begin = clock();
    int nthreads;
    long nombre;

    pth_init();

    nthreads = atoi(argv[1]); /* Nombre de threads */
    nombre = atol(argv[2]); /* Nombre a compter */

    pth_t *thread_id = (pth_t *)calloc((size_t)nthreads, sizeof(pth_t));
    long (*args)[2] = (long (*)[2])calloc((size_t)nthreads, sizeof(long[2]));

    for (int i = 0; i < nthreads; i++)
    {
        long début = i * (nombre / nthreads);
        long fin = (i + 1) * (nombre / nthreads);
        args[i][0] = début;
        args[i][1] = fin;
        thread_id[i] = pth_spawn(PTH_ATTR_DEFAULT, count, (void*) &args[i]);
    }

    for (int i = 0; i < nthreads; i++)
    {
        pth_join(thread_id[i], NULL);
    }

    free(thread_id);
    free(args);

    clock_t end = clock();
    double time_spent = (double)(end - begin) / CLOCKS_PER_SEC;
    printf("Temps d'execution : %f secondes\n", time_spent);

    return 0;
}
