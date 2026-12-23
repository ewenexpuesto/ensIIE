#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

int iterations;
unsigned int sleep_sec;

void *worker(void *args)
{
    for (int i = 0; i < iterations; i++)
    {
        printf("worker step %d\n", i);
        sleep(1);
    }
    return NULL;
}

void *blocker(void *args)
{
    printf("blocker start\n");
    sleep(sleep_sec);
    printf("blocker end\n");
    return NULL;
}

int main(int argc, char *argv[])
{
    int nthreads = atoi(argv[1]);
    sleep_sec = (unsigned int)atoi(argv[2]);
    iterations = (int)sleep_sec + 2; // Juste pour s'assurer que les workers font au moins 2 étapes de plus que le temps de sommeil du blocker

    pthread_t thread_id[nthreads];

    pthread_create(&thread_id[0], NULL, blocker, NULL);

    for (int i = 1; i < nthreads; i++)
    {
        pthread_create(&thread_id[i], NULL, worker, NULL);
    }

    for (int i = 0; i < nthreads; i++)
    {
        pthread_join(thread_id[i], NULL);
    }

    return 0;
}
