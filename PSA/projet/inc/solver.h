#ifndef SOLVER_H
#define SOLVER_H

#include <armadillo>
#include <cmath>

/*

Not needed (initial state)

list of xs
list of ys
t

->

generates psi(t0+t,xs,ys) a mat (xs*ys)

*/

/*
several ways to represent the data:
two layers for real part and imaginary part double[2][nx][ny]
or two components -> struct
*/

struct complex_mat
{
    arma::mat re_mat;
    arma::mat im_mat;
};

// todo: parametrise h_bar
const double h_bar = 1.0;

/**
 * @brief Computes psi using
 *
 */
/*
    psi_0 and V have the same size (nx+2) * (ny+2)
    to handle borders.
    -> behaviour at borders: 0s

    0  0  0
    0 Mat 0
    0  0  0

    V is real
    ds: [dx, dy, dt]
*/
struct complex_mat psi_FTCS(struct complex_mat psi_0, arma::mat V, double m,
                            double dx, double dy, double dt);

/*
    BTCS method
    psi_t and V must have the same size.
    Matrices are assumed to include a one cell border left, right top and bottom.
    Border values are kept equal to psi_t during the iteration.
*/
struct complex_mat psi_BTCS(struct complex_mat psi_t, arma::mat V,
                            double m, double dx, double dy, double dt,
                            int max_iter, double tol);

/*
    CTCS method
    psi_prev, psi_t and V must have the same size.
    Matrices are assumed to include a one cell border left, right top and bottom.
    Border values are kept equal to psi_t during the iteration.
*/
struct complex_mat psi_CTCS(struct complex_mat psi_t, arma::mat V,
                            double m, double dx, double dy, double dt,
                            int max_iter, double epsilon);

#endif
