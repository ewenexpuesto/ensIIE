#include <cuda_runtime.h>
#include <stdlib.h>
#include <stdio.h>
#include <math.h>
#include <curand_kernel.h>

__global__ void pi_kernel(int * tab_count_inside, int * tab_count_outside, int size)
{
    // Pour l'aléatoire
    int seed = 1234;
    curandState_t state;

    int thread_id = blockIdx.x * blockDim.x + threadIdx.x;

    if (thread_id < size) {
        curand_init(seed, thread_id, 0, &state); // Pour aléatoire
        float x = curand_uniform(&state);
        float y = curand_uniform(&state);
        double distance = sqrt(x * x + y * y);
        if (distance <= 1.0) {
            tab_count_inside[thread_id]++;
        } else {
            tab_count_outside[thread_id]++;
        }
    }
}

int main()
{
    int n_blocs = 512;
    int n_threads_per_bloc = 256;
    int size = n_blocs * n_threads_per_bloc;

    int * tab_count_inside, * tab_count_outside; // CPU
    tab_count_inside = (int *)malloc(size * sizeof(int));
    tab_count_outside = (int *)malloc(size * sizeof(int));
    int * d_tab_count_inside, * d_tab_count_outside; // GPU

    int i;
    for (i = 0; i < size; i++) {
        tab_count_inside[i] = 0;
        tab_count_outside[i] = 0;
    }

    cudaMalloc(&d_tab_count_inside, size * sizeof(int));
    cudaMalloc(&d_tab_count_outside, size * sizeof(int));

    cudaMemcpy(d_tab_count_inside, tab_count_inside, size * sizeof(int), cudaMemcpyHostToDevice);
    cudaMemcpy(d_tab_count_outside, tab_count_outside, size * sizeof(int), cudaMemcpyHostToDevice);

    pi_kernel<<<n_blocs, n_threads_per_bloc>>>(d_tab_count_inside, d_tab_count_outside, size);

    cudaMemcpy(tab_count_inside, d_tab_count_inside, size * sizeof(int), cudaMemcpyDeviceToHost);
    cudaMemcpy(tab_count_outside, d_tab_count_outside, size * sizeof(int), cudaMemcpyDeviceToHost);

    int sum_inside = 0;
    int sum_outside = 0;
    for (i = 0; i < size; i++) {
        sum_inside += tab_count_inside[i];
        sum_outside += tab_count_outside[i];
    }
    printf("Estimated value of pi: %f\n", 4.0 * (double) sum_inside / ((double) sum_inside + (double) sum_outside));

    cudaFree(d_tab_count_inside);
    cudaFree(d_tab_count_outside);
    free(tab_count_inside);
    free(tab_count_outside);
}
