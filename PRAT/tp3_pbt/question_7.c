#include <pth.h>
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
        pth_sleep(1);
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

    pth_init();

    pth_t thread_id[nthreads];

    thread_id[0] = pth_spawn(PTH_ATTR_DEFAULT, blocker, NULL);

    for (int i = 1; i < nthreads; i++)
    {
        thread_id[i] = pth_spawn(PTH_ATTR_DEFAULT, worker, NULL);
    }

    for (int i = 0; i < nthreads; i++)
    {
        pth_join(thread_id[i], NULL);
    }

    return 0;
}
