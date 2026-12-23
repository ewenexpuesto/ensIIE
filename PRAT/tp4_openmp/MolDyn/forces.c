#include <stdio.h>
#include <stdlib.h>
#include <omp.h>

/*
 *  Compute forces and accumulate//  the virial and the potential
 */
  extern double epot, vir;

  void
  forces(int npart, double x[], double f[], double side, double rcoff){

    int   i, j;

    // n3 is the total number of coordinates (3 per particle)
    int   n3 = npart*3;
    int   nthreads = omp_get_max_threads();
    double *f_private = (double *)calloc((size_t)nthreads * (size_t)n3, sizeof(double));

    vir    = 0.0;
    epot   = 0.0;

    #pragma omp parallel for default(none) shared(npart, x, side, rcoff, f, f_private, n3) reduction(+:epot, vir) private(i,j) schedule(runtime)
    for (i=0; i<npart*3; i+=3) {

      int tid = omp_get_thread_num();
      // pointer arithmetic to get the private force array for this thread
      double *ft = f_private + (size_t)tid * (size_t)n3;


      // zero force components on particle i 

      double fxi = 0.0;
      double fyi = 0.0;
      double fzi = 0.0;

      // loop over all particles with index > i 
 
      for (j=i+3; j<npart*3; j+=3) {

	// compute distance between particles i and j allowing for wraparound 

        double xx = x[i]-x[j];
        double yy = x[i+1]-x[j+1];
        double zz = x[i+2]-x[j+2];

        if (xx< (-0.5*side) ) xx += side;
        if (xx> (0.5*side) )  xx -= side;
        if (yy< (-0.5*side) ) yy += side;
        if (yy> (0.5*side) )  yy -= side;
        if (zz< (-0.5*side) ) zz += side;
        if (zz> (0.5*side) )  zz -= side;

        double rd = xx*xx+yy*yy+zz*zz;

	// if distance is inside cutoff radius compute forces
	// and contributions to pot. energy and virial 
        if (rd<=rcoff*rcoff) {

          double rrd      = 1.0/rd;
          double rrd3     = rrd*rrd*rrd;
          double rrd4     = rrd3*rrd;
          double r148     = rrd4*(rrd3 - 0.5);


          epot += rrd3*(rrd3-1.0);
          vir  -= rd*r148;

          fxi     += xx*r148;
          fyi     += yy*r148;
          fzi     += zz*r148;

          ft[j]   -= xx*r148;
          ft[j+1] -= yy*r148;
          ft[j+2] -= zz*r148;

        }

      }

      // update forces on particle i 
      ft[i]     += fxi;
      ft[i+1]   += fyi;
      ft[i+2]   += fzi;
    }

    {
      int t;
      #pragma omp parallel for default(none) shared(f_private, n3, nthreads) reduction(+:f[:n3]) private(i,t) schedule(runtime)
      for (t=0; t<nthreads; t++) {
        for (i=0; i<n3; i++) {
          f[i] += f_private[(size_t)t * (size_t)n3 + (size_t)i];
        }
      }
    }

    free(f_private);
  }
