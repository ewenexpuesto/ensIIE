
/*
 *  Move particles
 */
  void
  domove(int n3, double x[], double vh[], double f[], double side){
    int i;

    #pragma omp parallel for default(none) shared(n3, side, x, vh, f) private(i)
    for (i=0; i<n3; i++) {
      #pragma omp atomic
      x[i] += vh[i]+f[i];
  /*
   *  Periodic boundary conditions
   */
      if (x[i] < 0.0)  x[i] += side;
      if (x[i] > side) x[i] -= side;
  /*
   *  Partial velocity updates
   */
      #pragma omp atomic
      vh[i] += f[i];
  /*
   *  Initialise forces for the next iteration
   */
      f[i] = 0.0;
    }
  }
