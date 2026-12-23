/* -*- Mode: C; c-basic-offset:4 ; -*- */
/*
 *
 *  (C) 2004 by University of Chicago.
 *      See COPYRIGHT in top-level directory.
 */

#include <mpi.h>

#include "mlife.h"

static int exch_prev, exch_next, nrows_prev;
static MPI_Win matrix_win;

typedef struct mem_win{
    void *mem;
    MPI_Win win;
} mem_win;

static mem_win mem_win_map;

int MLIFE_exchange_init(MPI_Comm comm, void *matrix, void *temp,
                        int myrows, int rows, int cols, int prev,
			int next)
{
    int err=MPI_SUCCESS, nprocs;

    exch_prev = prev;
    exch_next = next;

    // TODO 2 Create a window on the current matrix (MPI_INFO_NULL 
    // here)
    MPI_Win_create(matrix, (myrows+2)*(cols+2)*sizeof(int), MPI_INT, MPI_INFO_NULL, comm, &matrix_win); // au lieu de faire des send et des receive,, on donne plus de liberté au MPI pour faire les échanges
    /* store mapping from memory address to associated window */

    mem_win_map.mem = matrix;
    mem_win_map.win = matrix_win;

    /* calculate no. of local rows in prev */
    
    if (exch_prev == MPI_PROC_NULL)
        nrows_prev = 0;
    else {
        MPI_Comm_size(comm, &nprocs);
        nrows_prev = MLIFE_myrows(rows, exch_prev, nprocs); 
    }

    return err;
}

void MLIFE_exchange_finalize(void)
{
    // TODO 2 Free the two windows objects
    MPI_Win_free(&matrix_win);
}
int MLIFE_exchange(int **matrix, int myrows, int cols)
{
    int err=MPI_SUCCESS;
    MPI_Win win;

    /* Send and receive boundary information */
    // TODO 2 
    // 1 Open the access epoc to window win with MPI_Fence
    // Explain why assert can be set to MPI_NO_PRECEDE

    // Define MPI_NO_PRECEDE
    #ifndef MPI_NO_PRECEDE
    #define MPI_NO_PRECEDE 0x8
    #endif
    MPI_Win_fence(MPI_NO_PRECEDE, win);
    // Assert can be set to MPI_NO_PRECEDE because there is no prior RMA operations on this window before the fence.

    // 2 Write into next process (exch_next) window the 
    // data to copy
    MPI_Put(matrix[myrows][0], cols+2, MPI_INT, exch_next, 0, cols+2, MPI_INT, matrix_win);

    // 3 Write into previous process (exch_prev) window
    // the data to copy
    MPI_Put(matrix[1][0], cols+2, MPI_INT, exch_prev, (nrows_prev+1)*(cols+2), cols+2, MPI_INT, matrix_win);
    // 4 Close the acces epoc to win with MPI_Fence
    // Explain why assert can be set to MPI_MODE_NOSTORE | MPI_MODE_NOPUT | MPI_MODE_NOSUCCEED
    // Define MPI_MODE_NOSTORE, MPI_MODE_NOPUT, MPI_MODE_NOSUCCEED
    #ifndef MPI_MODE_NOSTORE
    #define MPI_MODE_NOSTORE 0x10
    #endif
    #ifndef MPI_MODE_NOPUT
    #define MPI_MODE_NOPUT 0x20
    #endif
    #ifndef MPI_MODE_NOSUCCEED
    #define MPI_MODE_NOSUCCEED 0x40
    #endif
    MPI_Win_fence(MPI_MODE_NOSTORE | MPI_MODE_NOPUT | MPI_MODE_NOSUCCEED, win);
    // Assert can be set to MPI_MODE_NOSTORE | MPI_MODE_NOPUT | MPI_MODE_NOSUCCEED because there are no subsequent RMA operations on this window after the fence.

    return err;
}
