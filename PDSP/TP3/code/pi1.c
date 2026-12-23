#include <stdio.h>
#include <stdlib.h>
#include <math.h>
#include <time.h>
#include <sys/time.h>
#include <omp.h>


// Fonction a integrer
double f(double a) {
  return 4/(1 + a*a);
}

// Dimension par defaut de la taille des matrices
#ifndef VAL_N
#define VAL_N 300000
#endif

int main() {

  //                  __
  //  But : calculer pi par la methode des rectangles (point milieu).
  //
  //                   / 1
  //                  |       4            __
  //                  |   ----------  dx = ||
  //                  |    1 + x**2
  //                 / 0


  int n=VAL_N;
  double Pi_calcule;

  // Longueur de l'intervalle d'integration.
  double h = 1.0 / n;

  // Boucle artificielle a ne pas toucher
  #pragma omp parallel for reduction(+:Pi_calcule)
  for(int k=0; k<100; k++) {

    // Calcul de Pi
    Pi_calcule = 0; 
    // on peut aussi mettre le #pragma omp parallel for reduction(+:Pi_calcule) ici
    for(int i = 0; i<n; i++) {
      double x = h * (i + 0.5);
      Pi_calcule += f(x);
    }
    Pi_calcule = h * Pi_calcule;

  }
  printf("Pi calcule = %lf\n", Pi_calcule);
  return EXIT_SUCCESS;
}
