commencer par max_reduc_complex.c
mpirun -n 4 ./a.out 100 avec 100 qui crée un tableau avec 100 nombres complexes et le but est de retrouver le module du nombre
On manipule des données qui ne sont pas connues par mpi (les nombres complexes)
D'abord définir un type dérivé avec type_continus
Ensuite on veut le nombre complexe qui a la plus grande des normes
Donner la fonction MPI qui applique l'opérateur norme max sur les nombres complexes
Puis utiliser mpi all reduce avec le type dérivé et qui renvoie une variable de type complexe qui aura la norme max.