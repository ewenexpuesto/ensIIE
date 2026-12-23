#include <iostream>
#include "solver.h"
#include "test_struct.h"

void print_struct(struct my_struct s)
{
    std::cout << s.a << ',' << s.b << std::endl;
}

void print_cstruct(struct complex_mat cm)
{
    cm.im_mat.print();
    cm.re_mat.print();
}

struct complex_mat return_cmat()
{
    return {.re_mat = {{0, 1}, {2, 3}}, .im_mat = {{4, 5}, {6, 7}}};
}

void it_FTCS(struct complex_mat &psi_0, arma::mat &V, double &m,
             double &dx, double &dy, double &dt, struct complex_mat &res)
{
    res.re_mat =
        psi_0.re_mat - dt *                                          // i * i * Imaginary part
                           ((-1 / h_bar * V % psi_0.im_mat           // beginning of birst component within brackets
                             - (h_bar / m / dx / dx) * psi_0.im_mat  //
                             - h_bar / m / dy / dy * psi_0.im_mat) + // end of first component within brackets
                                                                     //
                            (h_bar / 2 / m / dx / dx *               // second term in sum within brackets
                                 (shift(psi_0.im_mat, -1, 1)         // psi'(x) = psi(x+dx) | move matrix left
                                  +                                  // -
                                  shift(psi_0.im_mat, +1,            //
                                        1)                           // psi'(x) = psi(x-dx) | move matrix right
                                  ) +                                // end of second term within brackets
                                                                     //
                             h_bar / 2 / m / dy / dy *               //
                                 (shift(psi_0.im_mat, -1, 0)         // psi'(y) = psi(y+dy) | move matrix up
                                  +                                  // -
                                  shift(psi_0.im_mat, +1,            //
                                        0)                           // psi'(y) = psi(y-dy) | move matrix down
                                  )));
    res.re_mat.col(0) = arma::zeros(psi_0.re_mat.n_rows, 1);
    res.re_mat.col(psi_0.re_mat.n_cols - 1) = arma::zeros(psi_0.re_mat.n_rows, 1);
    res.re_mat.row(0) = arma::zeros(1, psi_0.re_mat.n_cols);
    res.re_mat.row(psi_0.re_mat.n_rows - 1) = arma::zeros(1, psi_0.re_mat.n_cols);
    res.im_mat =                                                   // the same but inverting real part and im part
        psi_0.im_mat + dt *                                        //
                           (-1 / h_bar * V % psi_0.re_mat          //
                            - h_bar / m / dx / dx * psi_0.re_mat   //
                            - h_bar / m / dy / dy * psi_0.re_mat + //
                            +                                      //
                                h_bar /
                                2 / m / dx / dx *           //
                                (shift(psi_0.re_mat, -1, 1) // psi'(x) = psi(x+dx) | move matrix left
                                 +                          // -
                                 shift(psi_0.re_mat, +1,
                                       1) // psi'(x) = psi(x-dx) | move matrix right
                                 ) +
                            h_bar / 2 / m / dy / dy *
                                (shift(psi_0.re_mat, -1, 0) // psi'(y) = psi(y+dy) | move matrix up
                                 +                          // -
                                 shift(psi_0.re_mat, +1,
                                       0) // psi'(y) = psi(y-dy) | move matrix down
                                 ));
    res.im_mat.col(0) = arma::zeros(psi_0.im_mat.n_rows, 1);
    res.im_mat.col(psi_0.im_mat.n_cols - 1) = arma::zeros(psi_0.im_mat.n_rows, 1);
    res.im_mat.row(0) = arma::zeros(1, psi_0.im_mat.n_cols);
    res.im_mat.row(psi_0.im_mat.n_rows - 1) = arma::zeros(1, psi_0.im_mat.n_cols);
}

// https://dubrayn.github.io/PSA/project.html#24
struct complex_mat psi_FTCS(struct complex_mat psi_0, arma::mat V, double m,
                            double dx, double dy, double dt)
{
    struct complex_mat cmat;
    /*
    todo: overwrite the border lines and columns with inf and 0s
    psi_0 + (i * i) * dt * (-1/h_bar)
    psi_0 + (-1) * dt * (-1/h_bar)
    */
    for (int i = 0; i < 10000; i++)
    {
        it_FTCS(psi_0, V, m, dx, dy, dt, cmat);
        psi_0 = cmat;
    }
    return cmat; // utilise submat
}