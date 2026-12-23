#include "armadillo"
#include <cxxtest/TestSuite.h>
#include <iostream>
#include <stdio.h>

class TestSuite : public CxxTest::TestSuite
{
public:
  void testArmadillo(void)
  {
    putchar('\n');
    puts("Armadillo version: ");
    std::cout << arma::arma_version().as_string() << std::endl;
    arma::mat a = {{1, 0, 0}, {0, 2, 0}, {0, 0, 4}};
    putchar('\n');
    a.print();
  }

  void test_shift(void)
  {
    arma::mat a = {{1, 0, 0}, {0, 2, 0}, {0, 0, 4}};
    putchar('\n');
    a.print();
    putchar('\n');
    // arma::mat c = shift(a, 1, 0);
    /*
    Moved down
    */
    arma::mat c = shift(a, 1, 1);
    putchar('\n');
    c.print();
    putchar('\n');
    arma::mat b = {{0, 1, 0}, {0, 0, 2}, {4, 0, 0}};
    bool res = arma::approx_equal(c, b, "absdiff", 0.002);
    TS_ASSERT(res);
  }

  void test_col(void)
  {
    arma::mat a = {{1, 0, 0}, {0, 2, 0}, {0, 0, 4}};
    putchar('\n');
    a.print();
    putchar('\n');
    // arma::mat c = shift(a, 1, 0);
    /*
    Moved down
    */
    arma::mat c = a.col(0);
    putchar('\n');
    c.print();
    putchar('\n');
  }

  void testTest(void) { TS_WARN("TestSuite ran successfully"); }
};