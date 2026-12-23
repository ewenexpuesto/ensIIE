#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>

#define MAX_VAL 1000

typedef struct {
    int * tab;
    int start;
    int end;
    int * global_max;
} arg_struct;

pthread_mutex_t max_lock;

int max_seq(int *tab, int nelt)
{
    int i, maxv;

    maxv = 0;
    for( i = 0 ; i < nelt ; i++ )
    {
	if (tab[i] > maxv)
	{
	    maxv = tab[i];
	}
    }

    return maxv;
}

void * max_threaded(void * arg)
{
    arg_struct * args = (arg_struct *) arg;
    int * tab = args->tab;
    int start = args->start;
    int end = args->end;
    int * global_max = args->global_max;
    for (int i = start; i < end; i++) {
        pthread_mutex_lock(&max_lock);
        if (tab[i] > *global_max) {
            *global_max = tab[i];
        }
        pthread_mutex_unlock(&max_lock);
    }
    return NULL;
}

int main(int argc, char **argv)
{
    int nthreads, nelt, i, t, maxv_seq, maxv_mt;
    int *tab;

    nelt     = atoi(argv[1]); /* Taille du tableau */
    nthreads = atoi(argv[2]); /* Nombre de threads a creer */

    /* Creation du tableau et remplissage aleatoire */
    tab = (int*)malloc(nelt*sizeof(int));

    srand(nelt);
    for( i = 0 ; i < nelt ; i++)
    {
	tab[i] = 1 + (rand() % MAX_VAL);
    }

    /* Recherche du max de tab en contexte multithread => maxv_mt*/
    pthread_mutex_init(&max_lock, NULL);
    maxv_mt = 0;
    int size_part = nelt / nthreads;
    pthread_t threads[nthreads];
    arg_struct args_arr[nthreads];
    for (i = 0 ; i < nthreads; i++) {
        int start = i * size_part;
        int end;
        if (i == nthreads - 1) {
            end = nelt; // le dernier thread prend le reste même si pas divisible
        }
        else {
            end = start + size_part;
        }
        args_arr[i].tab = tab;
        args_arr[i].start = start;
        args_arr[i].end = end;
        args_arr[i].global_max = &maxv_mt;
        pthread_create(&threads[i], NULL, max_threaded, (void*) &args_arr[i]);
    }

    for (i = 0 ; i < nthreads ; i++) {
        pthread_join(threads[i], NULL);
    }

    pthread_mutex_destroy(&max_lock);

    /* Recherche du max en sequentiel pour verification => maxv_seq */
    maxv_seq = max_seq(tab, nelt);

    if (maxv_seq == maxv_mt)
    {
	printf("PASSED\n");
    }
    else
    {
	printf("FAILED\n");
	printf("Valeur correcte : %d\n", maxv_seq);
	printf("Votre valeur    : %d\n", maxv_mt);
    }

    free(tab);

    return 0;
}

