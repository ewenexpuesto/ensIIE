#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>

void * sum_local(void * N){
    long sum_loc = 0;

    int * n = (int *) N;

    for(int i = 0 ; i < *n ; i++)
	{
	    sum_loc += i;
	}

    printf("%d\n", sum_loc);

    return (void *) sum_loc;
}

int main(int argc, char **argv)
{
	int N = atoi(argv[1]);
    long total_sum = 0;

    pthread_t threads[N];

    for (int i = 0; i < N; i++)
    {
        pthread_create(&threads[i], NULL, sum_local, (void*) &N);
    }

    long sum;
    for (int i = 0; i < N; i++)
    {
        pthread_join(threads[i], (void**) &sum);
        total_sum += sum;
    }

    printf("%d", total_sum);

    return 0;
}

