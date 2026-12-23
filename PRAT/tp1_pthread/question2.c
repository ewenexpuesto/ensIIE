#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>

typedef struct { 
    char s[5]; int idx; 
} arg_struct;

void * say_something(void * t){
    arg_struct * arg = (arg_struct *) t;
    printf("%c%c%c%c%c : %d\n", arg->s[0], arg->s[1], arg->s[2], arg->s[3], arg->s[4], arg->idx);

    return (void *) 0;
}

int main(int argc, char **argv)
{
	int t = atoi(argv[1]);

    pthread_t threads[t];

    for (int i = 0; i < t; i++)
    {
        arg_struct *arg = malloc(sizeof(arg_struct));
        arg->s[0] = 'H';
        arg->s[1] = 'e';
        arg->s[2] = 'l';
        arg->s[3] = 'l';
        arg->s[4] = 'o';
        arg->idx = i;
        pthread_create(&threads[i], NULL, say_something, (void*) arg);
    }

    void * ret;
    for (int i = 0; i < t; i++)
    {
        pthread_join(threads[i], (void**) &ret);
    }

    return 0;
}