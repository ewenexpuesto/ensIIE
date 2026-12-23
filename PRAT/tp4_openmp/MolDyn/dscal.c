
/*
 *  Scales an array
 */
  void
  dscal(int n,double sa,double sx[], int incx){
    int i,j;

    if (incx == 1) {
      #pragma omp parallel for default(none) shared(n, sa, sx) private(i)
      for (i=0; i<n; i++)
        #pragma omp atomic
        sx[i] *= sa;
    } else {
      j = 0;
      #pragma omp parallel for default(none) shared(n, sa, sx, incx) private(j)
      for (i=0; i<n; i++) {
        #pragma omp atomic
        sx[j] *= sa;
        j += incx;
      }
    }
  }
