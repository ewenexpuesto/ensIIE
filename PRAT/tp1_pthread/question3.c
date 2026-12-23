#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>

void * say_something(void * t){
    int * n = (int *) t;
    printf("Je suis le thread n°%d\n", * n);

    return (void *) 0;
}

int main(int argc, char **argv)
{
	int t = atoi(argv[1]);

    pthread_t threads[t];
    int thread_ids[t];

    for (int i = 0; i < t; i++)
    {
        thread_ids[i] = i;
        pthread_create(&threads[i], NULL, say_something, (void*) &thread_ids[i]);
    }

    void * ret;
    for (int i = 0; i < t; i++)
    {
        pthread_join(threads[i], &ret);
    }

    return 0;
}