#include "solver.h"
#include <armadillo>

struct complex_mat psi_BTCS(struct complex_mat psi_t, arma::mat V, double m, double dx, double dy, double dt, int max_iter, double epsilon)
{
    struct complex_mat g_curr = psi_t;
    struct complex_mat g_next = psi_t;

    for (int k = 0; k < max_iter; ++k)
    {
        double err_re;
        double err_im;
        double err;
        do
        {
            g_next.re_mat =
                psi_t.re_mat - dt *
                                   ((-1 / h_bar * V % g_curr.im_mat - h_bar / m / dx / dx * g_curr.im_mat - h_bar / m / dy / dy * g_curr.im_mat) +
                                    (h_bar / 2 / m / dx / dx *
                                         (shift(g_curr.im_mat, -1, 1) + shift(g_curr.im_mat, +1, 1)) +
                                     h_bar / 2 / m / dy / dy *
                                         (shift(g_curr.im_mat, -1, 0) + shift(g_curr.im_mat, +1, 0))));

            g_next.im_mat =
                psi_t.im_mat + dt *
                                   ((-1 / h_bar * V % g_curr.re_mat - h_bar / m / dx / dx * g_curr.re_mat - h_bar / m / dy / dy * g_curr.re_mat) +
                                    (h_bar / 2 / m / dx / dx *
                                         (shift(g_curr.re_mat, -1, 1) + shift(g_curr.re_mat, +1, 1)) +
                                     h_bar / 2 / m / dy / dy *
                                         (shift(g_curr.re_mat, -1, 0) + shift(g_curr.re_mat, +1, 0))));

            g_next.re_mat.row(0).zeros();
            g_next.re_mat.row(g_next.re_mat.n_rows - 1).zeros();
            g_next.re_mat.col(0).zeros();
            g_next.re_mat.col(g_next.re_mat.n_cols - 1).zeros();

            g_next.im_mat.row(0).zeros();
            g_next.im_mat.row(g_next.im_mat.n_rows - 1).zeros();
            g_next.im_mat.col(0).zeros();
            g_next.im_mat.col(g_next.im_mat.n_cols - 1).zeros();

            err_re = arma::norm(g_next.re_mat - g_curr.re_mat, "inf");
            err_im = arma::norm(g_next.im_mat - g_curr.im_mat, "inf");
            err = err_im;
            err = err_im;
            if (err_re > err_im)
            {
                err = err_re;
            }
            g_curr = g_next;
        } while (err > epsilon);
        psi_t = g_next;
    }

    return g_curr;
}

struct complex_mat psi_CTCS(struct complex_mat psi_t, arma::mat V, double m, double dx, double dy, double dt, int max_iter, double epsilon)
{
    arma::mat op_im_t =
        (-1 / h_bar * V % psi_t.im_mat - h_bar / m / dx / dx * psi_t.im_mat - h_bar / m / dy / dy * psi_t.im_mat) +
        (h_bar / 2 / m / dx / dx *
             (shift(psi_t.im_mat, -1, 1) + shift(psi_t.im_mat, +1, 1)) +
         h_bar / 2 / m / dy / dy *
             (shift(psi_t.im_mat, -1, 0) + shift(psi_t.im_mat, +1, 0)));

    arma::mat op_re_t =
        (-1 / h_bar * V % psi_t.re_mat - h_bar / m / dx / dx * psi_t.re_mat - h_bar / m / dy / dy * psi_t.re_mat) +
        (h_bar / 2 / m / dx / dx *
             (shift(psi_t.re_mat, -1, 1) + shift(psi_t.re_mat, +1, 1)) +
         h_bar / 2 / m / dy / dy *
             (shift(psi_t.re_mat, -1, 0) + shift(psi_t.re_mat, +1, 0)));

    struct complex_mat g_curr = psi_t;
    struct complex_mat g_next = psi_t;

    for (int k = 0; k < max_iter; ++k)
    {
        double err_re;
        double err_im;
        double err;
        do
        {
            arma::mat op_im_guess =
                (-1 / h_bar * V % g_curr.im_mat - h_bar / m / dx / dx * g_curr.im_mat - h_bar / m / dy / dy * g_curr.im_mat) +
                (h_bar / 2 / m / dx / dx *
                     (shift(g_curr.im_mat, -1, 1) + shift(g_curr.im_mat, +1, 1)) +
                 h_bar / 2 / m / dy / dy *
                     (shift(g_curr.im_mat, -1, 0) + shift(g_curr.im_mat, +1, 0)));

            arma::mat op_re_guess =
                (-1 / h_bar * V % g_curr.re_mat - h_bar / m / dx / dx * g_curr.re_mat - h_bar / m / dy / dy * g_curr.re_mat) +
                (h_bar / 2 / m / dx / dx *
                     (shift(g_curr.re_mat, -1, 1) + shift(g_curr.re_mat, +1, 1)) +
                 h_bar / 2 / m / dy / dy *
                     (shift(g_curr.re_mat, -1, 0) + shift(g_curr.re_mat, +1, 0)));

            g_next.re_mat = psi_t.re_mat - (dt / 2.0) * (op_im_t + op_im_guess);
            g_next.im_mat = psi_t.im_mat + (dt / 2.0) * (op_re_t + op_re_guess);

            g_next.re_mat.row(0).zeros();
            g_next.re_mat.row(g_next.re_mat.n_rows - 1).zeros();
            g_next.re_mat.col(0).zeros();
            g_next.re_mat.col(g_next.re_mat.n_cols - 1).zeros();

            g_next.im_mat.row(0).zeros();
            g_next.im_mat.row(g_next.im_mat.n_rows - 1).zeros();
            g_next.im_mat.col(0).zeros();
            g_next.im_mat.col(g_next.im_mat.n_cols - 1).zeros();

            err_re = arma::norm(g_next.re_mat - g_curr.re_mat, "inf");
            err_im = arma::norm(g_next.im_mat - g_curr.im_mat, "inf");
            err = err_im;
            if (err_re > err_im)
            {
                err = err_re;
            }
            g_curr = g_next;
        } while (err > epsilon);
        psi_t.re_mat = g_next.re_mat;
        psi_t.im_mat = g_next.im_mat;

        op_im_t =
            (-1 / h_bar * V % psi_t.im_mat - h_bar / m / dx / dx * psi_t.im_mat - h_bar / m / dy / dy * psi_t.im_mat) +
            (h_bar / 2 / m / dx / dx *
                 (shift(psi_t.im_mat, -1, 1) + shift(psi_t.im_mat, +1, 1)) +
             h_bar / 2 / m / dy / dy *
                 (shift(psi_t.im_mat, -1, 0) + shift(psi_t.im_mat, +1, 0)));

        op_re_t =
            (-1 / h_bar * V % psi_t.re_mat - h_bar / m / dx / dx * psi_t.re_mat - h_bar / m / dy / dy * psi_t.re_mat) +
            (h_bar / 2 / m / dx / dx *
                 (shift(psi_t.re_mat, -1, 1) + shift(psi_t.re_mat, +1, 1)) +
             h_bar / 2 / m / dy / dy *
                 (shift(psi_t.re_mat, -1, 0) + shift(psi_t.re_mat, +1, 0)));

        g_curr = psi_t;
        g_next = psi_t;
    }

    return g_curr;
}