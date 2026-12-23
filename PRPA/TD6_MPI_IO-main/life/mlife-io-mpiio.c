/* -*- Mode: C; c-basic-offset:4 ; -*- */
/*
 *
 *  (C) 2004 by University of Chicago.
 *      See COPYRIGHT in top-level directory.
 */

#include <stdio.h>
#include <stdlib.h>

#include <mpi.h>

#include "mlife-io.h"

/* MPI-IO implementation of checkpoint and restart for MPI Life
 *
 * Data stored in matrix order, with a header consisting of three
 * integers: matrix size in rows and columns, and iteration no.
 *
 * Each checkpoint is stored in its own file.
 */

static int MLIFEIO_Type_create_rowblk(int **matrix, int myrows,
                                      int cols,
                                      MPI_Datatype *newtype);
static int MLIFEIO_Type_create_hdr_rowblk(int **matrix,
                                          int myrows,
                                          int *rows_p,
                                          int *cols_p,
                                          int *iter_p,
                                          MPI_Datatype *newtype);

static MPI_Comm mlifeio_comm = MPI_COMM_NULL;

int MLIFEIO_Init(MPI_Comm comm)
{
    int err;
    
    /* Zone-1-A communicator duplication : comm into mlifeio_comm (MPI_Comm_dup)
     */ 

    MPI_Comm_dup(MPI_COMM_WORLD, &mlifeio_comm);

    return err;
}

int MLIFEIO_Finalize(void)
{
    int err;

    /* Zone-1-A-bis communicator duplication : free mlifeio_comm communicator (MPI_Comm_free)
     */ 
    MPI_Comm_free(& mlifeio_comm);

    return err;
}

int MLIFEIO_Can_restart(void)
{
    return 1;
}

// Building the protection (save neccessary data in parallel)

int MLIFEIO_Checkpoint(char *prefix, int **matrix, int rows,
                       int cols, int iter, MPI_Info info)
{
    int err;
    /* Zone-1-B define the correct opening mode for writing the protection file
     */ 
    int rank, nprocs;
    int myrows, myoffset;
    int amode = MPI_MODE_WRONLY | MPI_MODE_CREATE; // Après, amode pourra être défini comme MPI_MODE_RDWR | MPI_MODE_CREATE; ou MPI_MODE_WRONLY | MPI_MODE_CREATE | MPI_MODE_EXCL; etc.

    // MPI file object : in which protection will be written
    MPI_File fh;
    // MPI type object : defining the format of data to write into MPI_file
    MPI_Datatype type;
    // MPI offset object : defining the offset in file for each processe
    MPI_Offset myfileoffset;

    char filename[256];

    MPI_Comm_size(mlifeio_comm, &nprocs);
    MPI_Comm_rank(mlifeio_comm, &rank);

    myrows   = MLIFE_myrows(rows, rank, nprocs);
    myoffset = MLIFE_myrowoffset(rows, rank, nprocs);

    snprintf(filename, 255, "%s-%d.chkpt", prefix, iter);

    /* Zone 1-B-bis open a MPI_file fh named "filename", with amode (MPI_File_Open)
     */
    MPI_File_open(MPI_COMM_WORLD, filename, amode, info, &fh);
    if (err != MPI_SUCCESS) {
        fprintf(stderr, "Error opening %s.\n", filename);
        return err;
    }

    // The process of rank 0 creates its own MPI_Type because he
    // needs to write a header containing additionnal information

    if (rank == 0) {

        MLIFEIO_Type_create_hdr_rowblk(matrix, myrows, &rows, &cols, &iter, &type);
        /* Zone-1-E compute the file offset for process 0
         */
        myfileoffset = 0;
    }
    else {
        MLIFEIO_Type_create_rowblk(matrix, myrows, cols, &type);
        /* Zone-1-E-bis compute the file offset for non-0 processes
         */
        myfileoffset = (myoffset * cols + 3) * sizeof(int); // 3 pour les 3 entiers du header, voir zone 2-B plus bas
    }

    /* Zone-1-E-ter commit the new type so that it can be used (MPI_Type_commit)
     */
    MPI_Type_commit(&type);

    /* Zone-1-E-quater Explicitly write the data at the computed offset in file,
     * use MPI_File_write_at_all
     */
    MPI_File_write_at_all(fh, myfileoffset, MPI_BOTTOM, 1, type, MPI_STATUS_IGNORE); // matrix[0] est le MPI_BOTTOM donc c'est le disp

    /* Zone-1-E-quinquies free type (MPI_Type_free)
     */
    MPI_Type_free(&type);

    /* Zone 1-B-ter close a MPI_file fh (MPI_File_close)
     */
    MPI_File_close(&fh);
    return err;
}


int MLIFEIO_Restart(char *prefix, int **matrix, int rows,
                    int cols, int iter, MPI_Info info)
{
    int err, gErr;
    /* Zone-2-A define the correct opening mode for reading the protection file
     */
    int rank, nprocs;
    int myrows, myoffset;
    int buf[3]; /* rows, cols, iteration */
    int amode = MPI_MODE_RDONLY | MPI_MODE_UNIQUE_OPEN; // Ici on ouvre le fichier en lecture seule

    // MPI file object : in which protection will be written
    MPI_File fh;
    // MPI type object : defining the format of data to write into MPI_file
    MPI_Datatype type;
    // MPI offset object : defining the offset in file for each processe
    MPI_Offset myfileoffset;

    char filename[256];

    MPI_Comm_size(mlifeio_comm, &nprocs);
    MPI_Comm_rank(mlifeio_comm, &rank);

    myrows   = MLIFE_myrows(rows, rank, nprocs);
    myoffset = MLIFE_myrowoffset(rows, rank, nprocs);

    snprintf(filename, 255, "%s-%d.chkpt", prefix, iter);

    /* Zone 2-A-bis open a MPI_file fh named "filename", with amode (MPI_File_open)
     */
    err = MPI_File_open(mlifeio_comm, filename, amode, info, &fh);
    if (err != MPI_SUCCESS) 
    {
        fprintf(stdout, " File opening failure\n");
        return err;
    }

    /* check that rows and cols match */
    /* Zone 2-B make all processes read the header of the file : it contains
     * 3 integers (rows, columns, iterations), use MPI_File_read_at_all
     */
    gErr = MPI_File_read_at_all(fh, 0, buf, 3, MPI_INT, MPI_STATUS_IGNORE); // buf est de taille 3, donc on lit 3 entiers

    /* SLIDE: Life MPI-IO Checkpoint/Restart */
    /* Have all processes checking that nothing went wrong */
    /* Zone 2-B-bis use an allreduce max on err to check if there was an error
     * in the read.
     */
    MPI_Allreduce(&err, &gErr, 1, MPI_INT, MPI_MAX, mlifeio_comm);

    if (gErr || buf[0] != rows || buf[1] != cols) 
    {
        if (rank == 0) 
        {
            fprintf(stderr, "restart failed.\n");
        }
        return MPI_ERR_OTHER;
    }

    // Now we build a type in order to read the matrix block associated to 
    // the process
    MLIFEIO_Type_create_rowblk(matrix, myrows, cols, &type);
    /* Zone 2-C compute the offset in the file (myfileoffset) to access the 
     * desired data (use myoffset)
     */
    myfileoffset = (myoffset * cols + 3) * sizeof(int); // 3 pour les 3 entiers du header, voir zone 2-B plus haut

    /* Zone 2-C-bis commit the type and read the selected data (type and 
     * offset), use MPI_Type_commit and MPI_File_read_at_all
     */
    MPI_Type_commit(&type);
    MPI_File_read_at_all(fh, myfileoffset, MPI_BOTTOM, 1, type, MPI_STATUS_IGNORE);

    /* Zone 2-C-ter free type (MPI_Type_free)
     */
    MPI_Type_free(&type);

    /* Zone 2-A-ter close a MPI_file fh (MPI_File_close)
     */
    MPI_File_close(&fh);
    return err;
}

/* MLIFEIO_Type_create_hdr_rowblk
 *
 * Used by process zero to create a type that describes both
 * the header data for a checkpoint and its contribution to
 * the stored matrix.
 *
 * Parameters:
 * matrix  - pointer to the matrix, including boundaries
 * myrows  - number of rows held locally
 * rows_p  - pointer to # of rows in matrix (so we can get its
 *           address for use in the type description)
 * cols_p  - pointer to # of cols in matrix
 * iter_p  - pointer to iteration #
 * newtype - pointer to location to store new type ref.
 */
static int MLIFEIO_Type_create_hdr_rowblk(int **matrix,
                                          int myrows,
                                          int *rows_p,
                                          int *cols_p,
                                          int *iter_p,
                                          MPI_Datatype *newtype)
{
    int err;
    int lens[4] = { 1, 1, 1, 1 };
    MPI_Aint disps[4];
    MPI_Datatype types[4];
    MPI_Datatype rowblk;

    MLIFEIO_Type_create_rowblk(matrix, myrows, *cols_p, &rowblk);

    /* Zone-1-D Create in newtype a MPI structure (MPI_Type_create_struct) 
     * It should contain three integers and a rowblk (MPI_Get_address, MPI_BOTTOM).
     */
    MPI_Get_address(rows_p, &disps[0]);
    MPI_Get_address(cols_p, &disps[1]);
    MPI_Get_address(iter_p, &disps[2]);

    disps[3] = (MPI_Aint) MPI_BOTTOM; // = MPI_BOTTOM
    types[0] = MPI_INT;
    types[1] = MPI_INT;
    types[2] = MPI_INT;
    types[3] = rowblk;

    // myrows est le nombre de lignes (50), cols_p est le nombre de colonnes (50), et la troisième variable est le nombre d'écart entre le nombre de colonnes.
    MPI_Type_create_struct(4, lens, disps, types, newtype);

    /* Zone-1-D-bis free rowblk (MPI_Type_free)
     */
    MPI_Type_free(&rowblk);

    return err;
}

/* MLIFEIO_Type_create_rowblk
 *
 */
static int MLIFEIO_Type_create_rowblk(int **matrix, int myrows,
                                      int cols,
                                      MPI_Datatype *newtype)
{
    int err, len;

    MPI_Datatype vectype;
    MPI_Aint disp;

    /* Zone-1-C Create in vectype a MPI_Type_vector for the desired portion of the matrix
     */
    if (err != MPI_SUCCESS) return err;
    MPI_Type_vector(myrows, cols, cols+2, MPI_INT, &vectype);

    MPI_Get_address(&matrix[1][1], &disp); // Calcule automatiquement le déplacement par rapport aux données

    len = 1;
    /* Zone-1-C-bis Position vectype so that it covers the desired data in the matrix (MPI_Get_address, MPI_Type_create_hindexed)
     */
    MPI_Type_create_hindexed(1, &len, &disp, vectype, newtype); // Renvoie ligne, colonne, nums d'itérations, numtype

    /* Zone-1-C-ter Free vectype (MPI_Type_free)
     */
    MPI_Type_free(&vectype);
    return err;
}
