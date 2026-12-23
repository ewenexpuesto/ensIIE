CC=gcc
CUDA_CC=nvcc
CFLAGS_OMP=-O3 -Wall -fopenmp -DUSE_OMP
CFLAGS=-O3 -Wall
CURAND_INCLUDE= .#./utils/
EXE1=pi.exe
EXE2=pi_omp.exe
# EXE3=pi_task.exe
EXE3=pi_cuda.exe

all : $(EXE1) $(EXE2) $(EXE3)

$(EXE1) : pi_sequentiel.o
	$(CC) $(CFLAGS) -o $@ $<

$(EXE2) : pi_omp.o
	$(CC) $(CFLAGS_OMP) -o $@ $<

# $(EXE3) : pi_task.o
#   $(CC) $(CFLAGS_OMP) -o $@ $<

$(EXE3) : pi_cuda.cu
	$(CUDA_CC) -O3 -o $@ $< -I$(CURAND_INCLUDE)

%_omp.o : %_omp.c
	$(CC) $(CFLAGS_OMP) -c -o $@ $<

%_task.o : %_task.c
	$(CC) $(CFLAGS_OMP) -c -o $@ $<

%.o : %.c
	$(CC) $(CFLAGS) -c -o $@ $<

clean :
	rm -f *.o $(EXE1) $(EXE2) $(EXE3)

proper :
	rm -f *.o
