#include <stdlib.h>
#include <stdio.h>
#include <math.h>

int main() 
{
    int n = 1000000;
    int count_inside = 0;
    int count_outside = 0;
    for (int i = 0; i < n; i++) 
    {
        double x = (double) rand() / RAND_MAX;
        double y = (double) rand() / RAND_MAX;
        double distance = sqrt(x * x + y * y);
        if (distance <= 1.0) {
            count_inside++;
        } else {
            count_outside++;
        }
    }
    double pi_estimate = 4.0 * count_inside / n;
    printf("Estimated value of pi: %f\n", pi_estimate);
}
