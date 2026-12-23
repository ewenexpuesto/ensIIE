#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>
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

    nthreads = atoi(argv[1]); /* Nombre de threads */
    nombre = atol(argv[2]); /* Nombre à compter */

    pthread_t thread_id; /* id du thread courant */
    for (int i = 0; i < nthreads; i++) 
    {
        long début = i * (nombre / nthreads);
        long fin = (i + 1) * (nombre / nthreads);
        long args[2] = {début, fin};
        pthread_create(&thread_id, NULL, count, (void*) &args);
    }

    for (int i = 0; i < nthreads; i++) 
    {
        pthread_join(thread_id, NULL);
    }

    clock_t end = clock();
    double time_spent = (double)(end - begin) / CLOCKS_PER_SEC;
    printf("Temps d'exécution : %f secondes\n", time_spent);

    return 0;
}

