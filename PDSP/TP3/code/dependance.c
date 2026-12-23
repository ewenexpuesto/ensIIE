#include <stdio.h>
#include <stdlib.h>
#include <time.h>
#include <sys/time.h>


#define VAL_NX 500
#define VAL_NY 500


int main() {

  const int nx=VAL_NX, ny=VAL_NY;
  double V[ny][nx], W[ny][nx];

  // Intialisation des matrices V et W
  for(int j=0; j<ny; j++) {
    for(int i=0; i<nx; i++) {
      V[j][i] = (i+j)/(double)(nx+ny);
      W[j][i] = (i+j)/(double)(nx+ny);
    }
  }

  // Boucles avec dependance
  for(int j=1; j<ny; j++) {
    for(int i=1; i<nx; i++) {
      V[j][i] = (V[j][i] + V[j][i-1] + V[j-1][i])/3;
    }
  }


  // Verification de la justesse de la parallelisation
  // ATTENTION : Ne pas modifier cette partie SVP
  for(int j=1; j<ny; j++) {
    for(int i=1; i<nx; i++) {
      W[j][i] = (W[j][i] + W[j][i-1] + W[j-1][i]) / 3;
    }
  }
  double norme = 0.0;
  for(int j=1; j<ny; j++) {
    for(int i=1; i<nx; i++) {
      norme += (V[j][i] - W[j][i]) * (V[j][i] - W[j][i]);
    }
  }

  // Impression du resultat.
  fprintf(stdout, "\n\n"
	  "   Valeurs de nx et ny  : %8d %8d\n"
	  "   Norme (PB si /= 0)   : %10.3E\n",
	  nx, ny, norme
	  );

  return EXIT_SUCCESS;

}
