#ifndef TEST_STRUCT_H
#define TEST_STRUCT_H

#include "solver.h"

struct my_struct
{
    int a;
    int b;
};

void print_struct(struct my_struct s);
void print_cstruct(struct complex_mat cm);
struct complex_mat return_cmat();
struct complex_mat psi_FTCS(struct complex_mat psi_0, arma::mat V, double m,
                            double dx, double dy, double dt);
#endif // TEST_STRUCT_H