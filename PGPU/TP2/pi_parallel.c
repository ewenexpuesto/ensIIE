#include <stdlib.h>
#include <stdio.h>
#include <math.h>
#include <omp.h>
#include <unistd.h>

int main(int argc, char **argv) 
{
    int n = 1000000;

    int nthreads;
    nthreads = atoi(argv[1]);
    int TRIALS_PER_THREAD = n / nthreads;
    int * tab_count_inside = malloc(nthreads * sizeof(int));
    int * tab_count_outside = malloc(nthreads * sizeof(int));

    #pragma omp parallel 
    {
        int thread_id = omp_get_thread_num();
        #pragma omg for shared(tab_count_inside, tab_count_outside, n, TRIALS_PER_THREAD)
        {
            for (int i = 0; i < TRIALS_PER_THREAD; i++) 
            {
                double x = (double) rand() / RAND_MAX;
                double y = (double) rand() / RAND_MAX;
                double distance = sqrt(x * x + y * y);
                if (distance <= 1.0) {
                    tab_count_inside[thread_id]++;
                } else {
                    tab_count_outside[thread_id]++;
                }
            }
            double pi_estimate = 4.0 * tab_count_inside[thread_id] / n;
        }
    }

    #pragma omp master
    {
        int total_inside = 0;
        int total_outside = 0;
        for (int i = 0; i < nthreads; i++) {
            total_inside += tab_count_inside[i];
            total_outside += tab_count_outside[i];
        }
        double pi_estimate = 4.0 * total_inside / n;
        printf("Estimated value of pi: %f\n", pi_estimate);
    }
}
