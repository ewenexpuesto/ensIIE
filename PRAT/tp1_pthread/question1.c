#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>

void * say_something(){
    printf("Hello world\n");

    return 0;
}

int main(int argc, char **argv)
{
	int t = atoi(argv[1]);

    pthread_t threads[t];

    for (int i = 0; i < t; i++)
    {
        pthread_create(&threads[i], NULL, say_something, NULL);
    }

    void * ret;
    for (int i = 0; i < t; i++)
    {
        pthread_join(threads[i], (void**) &ret);
    }

    return 0;
}