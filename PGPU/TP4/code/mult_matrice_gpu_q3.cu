#include <cuda_runtime.h>
#include <stdlib.h>
#include <stdio.h>
#include <math.h>
#include <curand_kernel.h>

__global__ void kernel(double *A, double *B, double *C, int M, int K, int N,double alpha, double beta)
{
    int x = blockIdx.x * blockDim.x + threadIdx.x;
    int y = blockIdx.y * blockDim.y + threadIdx.y;
    
    if (x < M && y < N) {
        double tmp = 0.0;
        for (int k = 0; k < K; k++)
        {
            tmp += A[x * K + k] * B[k * N + y];
        }
        C[x * N + y] = alpha * tmp + beta * C[x * N + y];
    }
}

int main(int argc, char **argv)
{
    if (argc != 8)
    {
        printf("Usage: %s M K N alpha beta seed print\n", argv[0]);
        return 1;
    }
    int M; // for the CPU and GPU
    int K;
    int N;
    M = atoi(argv[1]);
    K = atoi(argv[2]);
    N = atoi(argv[3]);

    double alpha;
    double beta;
    alpha = atof(argv[4]);
    beta = atof(argv[5]);

    
    int seed;
    seed = atoi(argv[6]);

    int printMatrices;
    if (argv[7][0] == '0' && argv[7][1] == '\0')
        printMatrices = 0;
    else if (argv[7][0] == '1' && argv[7][1] == '\0')
        printMatrices = 1;
    else
    {
        fprintf(stderr, "Invalid print parameter: use 0 or 1\n");
        return 1;
    }

    double *A = (double *) malloc(M * K * sizeof(double));
    double *B = (double *) malloc(K * N * sizeof(double));
    double *C = (double *) malloc(M * N * sizeof(double));
    double *d_A;
    double *d_B;
    double *d_C;

    srand(seed);
    for (int i = 0; i < M*K; i++)
    {
        A[i] = rand() / (double)RAND_MAX;
    }
    for (int i = 0; i < K*N; i++)
    {
        B[i] = rand() / (double)RAND_MAX;
    }
    for (int i = 0; i < M*N; i++)
    {
        C[i] = 0;
    }
    printf("M: %d, K: %d, N: %d\n", M, K, N);

    int blockSize = 16;
    int number_of_blocks_x = (M + blockSize - 1) / blockSize;
    int number_of_blocks_y = (N + blockSize - 1) / blockSize;
    dim3 dimGrid(number_of_blocks_x, number_of_blocks_y);
    dim3 dimBlock(blockSize, blockSize);
    

    cudaMalloc(&d_A, M * K * sizeof(double));
    cudaMalloc(&d_B, K * N * sizeof(double));
    cudaMalloc(&d_C, M * N * sizeof(double));

    cudaMemcpy(d_A, A, M * K * sizeof(double), cudaMemcpyHostToDevice);
    cudaMemcpy(d_B, B, K * N * sizeof(double), cudaMemcpyHostToDevice);
    cudaMemcpy(d_C, C, M * N * sizeof(double), cudaMemcpyHostToDevice);

    cudaEvent_t start, end;
    cudaEventCreate(&start);
    cudaEventCreate(&end);
    cudaEventRecord(start);

    kernel<<<dimGrid, dimBlock>>>(d_A, d_B, d_C, M, K, N, alpha, beta);
    cudaEventRecord(end);
    cudaEventSynchronize(end);

    float elapsed;
    cudaEventElapsedTime(&elapsed, start, end);
    printf("Temps kernel : %.3f ms\n", elapsed);
    cudaEventDestroy(start);
    cudaEventDestroy(end);

    cudaMemcpy(C, d_C, M * N * sizeof(double), cudaMemcpyDeviceToHost);

    if (printMatrices)
    {
        // Display A, B and C only when requested.
        printf("Matrix A:\n");
        for (int i = 0; i < M; i++)
        {
            for (int j = 0; j < K; j++)
            {
                printf("%f ", A[i * K + j]);
            }
            printf("\n");
        }
        printf("\n");
        printf("Matrix B:\n");
        for (int i = 0; i < K; i++)
        {
            for (int j = 0; j < N; j++)
            {
                printf("%f ", B[i * N + j]);
            }
            printf("\n");
        }
        printf("\n");
        printf("Matrix C:\n");
        for (int i = 0; i < M; i++)
        {
            for (int j = 0; j < N; j++)
            {
                printf("%f ", C[i * N + j]);
            }
            printf("\n");
        }
    }


    cudaFree(d_A);
    cudaFree(d_B);
    cudaFree(d_C);

    free(A);
    free(B);
    free(C);
}
