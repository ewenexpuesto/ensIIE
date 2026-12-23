#include <stdio.h>
#include <stdlib.h>
#include <math.h>
#include <inttypes.h>
#include <time.h>
#include <unistd.h>

#include "omp.h"

#define TRIALS_PER_THREAD 10E6

#define gettime(t) clock_gettime(CLOCK_MONOTONIC_RAW, t)
#define get_sub_seconde(t) (1e-9*(double)t.tv_nsec)
/** return time in second
*/
double get_elapsedtime(void)
{
  struct timespec st;
  int err = gettime(&st);
  if (err !=0) return 0;
  return (double)st.tv_sec + get_sub_seconde(st);
}

int main(int argc, char** argv)
{
  uint64_t const n_test = TRIALS_PER_THREAD;
  uint64_t i;
  double x = 0., y = 0.;
  double pi = 0.;
  double t0 = 0., t1 = 0., duration = 0.;

  int nb_threads = 4;
  #pragma omp parallel shared(nb_threads)
  #pragma omp master
    nb_threads = omp_get_num_threads();
  fprintf(stdout, "Nb threads: %d\n", nb_threads);

  uint64_t* result = (uint64_t*)malloc(sizeof(uint64_t) * nb_threads);
  for(i = 0; i < nb_threads; ++i)
  {
    result[i] = 0;
  }

  int nb_test_per_thread = 60;

  // srand(2020);
  t0 = get_elapsedtime();
  #pragma omp parallel\
  shared(result)\
  firstprivate(n_test,x,y,nb_test_per_thread) num_threads(nb_threads)
  {
    uint64_t local_res = 0;
    for(int k = 0; k < nb_test_per_thread; ++k)
    {
      #pragma omp task private(x, y) firstprivate(local_res) shared(result)
      {
    unsigned int seed = time(NULL) ^ omp_get_thread_num() ^ getpid();
    // unsigned int seed = time(NULL) ^ omp_get_thread_num();
    // unsigned int seed = time(NULL);
    struct drand48_data randBuffer;
    srand48_r(seed, &randBuffer);
        // fprintf(stdout, "%d> TASK !\n", omp_get_thread_num());
        for(i = 0; i < n_test; ++i)
        {
          drand48_r(&randBuffer, &x);// / (double)RAND_MAX;
          drand48_r(&randBuffer, &y);// / (double)RAND_MAX;
          // y = drand48_r(&seed) / (double)RAND_MAX;
//           if(i == 0)
//           {
//             fprintf(stdout, "x=%f\ty=%f\n", x, y);
//           }
          local_res += (((x * x) + (y * y)) <= 1);
        }
        int tid = omp_get_thread_num();
        result[tid] = local_res;
      }
    }
  }

  for(i = 0; i < nb_threads; ++i)
  {
    pi += result[i];
  }
  t1 = get_elapsedtime();
  duration = (t1 - t0);
  fprintf(stdout, "%ld of %ld throws are in the circle ! (Time: %lf s)\n", (uint64_t)pi, n_test*nb_test_per_thread, duration);
  pi *= 4;
  pi /= (double)(n_test*nb_test_per_thread);
  fprintf(stdout, "Pi ~= %f\n", pi);

  return 0;
}
