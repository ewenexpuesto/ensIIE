#include <stdio.h>
#include <stdlib.h>
#include <time.h>
#include <sys/time.h>


// Dimension par defaut de la taille des matrices
#ifndef VAL_M
#define VAL_M 701
#endif
#ifndef VAL_N
#define VAL_N 801
#endif

int main() {

  int m=VAL_M, n=VAL_N;
  double a[m][n], b[n][m], c[m][m];

  // Initialisation des matrices A, B et C.
  for(int i=0; i < m; i++) {
    for(int j=0; j < n; j++) {
      a[i][j] = (i+1)+(j+1);
    }
  }

  for(int i=0; i < n; i++) {
    for(int j=0; j < m; j++) {
      b[i][j] = (i+1)-(j+1);
    }
  }

  for(int i=0; i < m; i++) {
    for(int j=0; j < m; j++) {
      c[i][j] = 0;
    }
  }

  // Produit de matrices
  for(int i=0; i < m; i++) {
    for(int j=0; j < m; j++) {
      for(int k=0; k < n; k++) {
        c[i][j] = c[i][j] + a[i][k] * b[k][j];
      }
    }
  }

  return EXIT_SUCCESS;
}

