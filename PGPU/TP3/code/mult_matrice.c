#define _POSIX_C_SOURCE 199309L

#include <stdio.h>
#include <stdlib.h>
#include <time.h>

void dgemm(int M, int N, int K, double alpha, double *A, double *B, double beta, double *C)
    {
        for (int i = 0; i < M; i++)
        {
            for (int j = 0; j < N; j++)
            {
                double tmp= 0.0;
                for (int k = 0; k < K; k++)
                {
                    tmp += A[i * K + k] * B[k * N + j];
                }
                C[i * N + j] = alpha * tmp + beta * C[i * N + j];
            }
        }
    }

int main(int argc, char *argv[])
{
    if (argc != 7)
    {
        printf("Usage: %s M K N alpha beta seed\n", argv[0]);
        return 1;
    }
    int M;
    int K;
    int N;
    M = atoi(argv[1]);
    K = atoi(argv[2]);
    N = atoi(argv[3]);

    double alpha, beta;
    alpha = atof(argv[4]);
    beta = atof(argv[5]);
    
    int seed;
    seed = atoi(argv[6]);

    double *A = malloc(M * K * sizeof(*A));
    double *B = malloc(K * N * sizeof(*B));
    double *C = malloc(M * N * sizeof(*C));

    srand(seed);
    for (int i = 0; i < M*K; i++)
    {
        A[i] = rand();
    }
    for (int i = 0; i < K*N; i++)
    {
        B[i] = rand();
    }
    for (int i = 0; i < M*N; i++)
    {
        C[i] = 0;
    }
    printf("M: %d, K: %d, N: %d\n", M, K, N);

    struct timespec start, end;
    clock_gettime(CLOCK_MONOTONIC, &start);
    dgemm(M, N, K, alpha, A, B, beta, C);
    clock_gettime(CLOCK_MONOTONIC, &end);
    double elapsed = end.tv_sec - start.tv_sec + (end.tv_nsec - start.tv_nsec) / 1e9;
    printf("dgemm time: %.3f ms\n", elapsed * 1000.0);

    // for (int i = 0; i < M; i++)
    // {
    //     for (int j = 0; j < K; j++)
    //     {
    //         printf("%f ", A[i * K + j]);
    //     }
    //     printf("\n");
    // }
    // printf("\n");
    // for (int i = 0; i < K; i++)
    // {
    //     for (int j = 0; j < N; j++)
    //     {
    //         printf("%f ", B[i * N + j]);
    //     }
    //     printf("\n");
    // }
    // printf("\n");
    // for (int i = 0; i < M; i++)
    // {
    //     for (int j = 0; j < N; j++)
    //     {
    //         printf("%f ", C[i * N + j]);
    //     }
    //     printf("\n");
    // }

    free(A);
    free(B);
    free(C);
}
