#include <stdio.h>
#include <stdlib.h>
#include <math.h>
#include <inttypes.h>
#include <omp.h>

int main(int argc, char** argv)
{

  int n_threads = atoi(argv[1]);

  omp_set_num_threads(n_threads);

  uint64_t n_test = 10E8;
  uint64_t count = 0;
  double pi = 0.;
  uint64_t N_TASKS_PER_THREAD = 1000;
  uint64_t N_TRIALS_PER_TASK = n_test / ((uint64_t)n_threads * N_TASKS_PER_THREAD); // Chaque thread crée N_TASKS_PER_THREAD tasks : on divise donc par n_threads pour garder environ n_test tirages au total (sinon le total est multiplié par n_threads).

  srand(2020);
  #pragma omp parallel
  {
    for (uint64_t i = 0; i < N_TASKS_PER_THREAD; ++i)
    {
        #pragma omp task shared(count, N_TRIALS_PER_TASK)
        {
        uint64_t local_count = 0;
        unsigned int seed = 2020;
        double x = 0., y = 0.; // Ici les variables sont locales contrairement au code séquentiel

        for (uint64_t j = 0; j < N_TRIALS_PER_TASK; ++j)
        {
          x = rand_r(&seed) / (double)RAND_MAX;
          y = rand_r(&seed) / (double)RAND_MAX;

            local_count += (((x * x) + (y * y)) <= 1);
        }

        #pragma omp atomic
        count += local_count;
        }
    }
  }

  fprintf(stdout, "%ld of %ld throws are in the circle !\n", count, n_test);
  pi = (count * 4) / (double)n_test;
  fprintf(stdout, "Pi ~= %lf\n", pi);

  return 0;
}