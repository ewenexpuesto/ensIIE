# Prise en main

## `mpicc` : compilation 
`mpicc` se comporte comme un compilateur classique
```
prompt> mpicc monprog.c -o monprog.exe
```

## `mpirun` : exécution du programme MPI 
```bash
# Ici 4 processus (`-n 4`) tournent en local sur la station.
prompt> mpirun -n 4 ./monprog.exe
# Puis 2 processus 
prompt> mpirun -n 2 ./monprog.exe
```


# Installation de MPI sur votre ordinateur

Télécharger `mpich-4.3.0.tar.gz` à l'adresse http://www.mpich.org/static/downloads/4.3.0/mpich-4.3.0.tar.gz
```
cd /tmp
tar xvzf /votre/repertoire/de/telechargement/mpich-4.3.0.tar.gz 
```

Le dossier créé est le répertoire de compilation que l'on pourra détruire après installation définitive.

Configuration :

```
cd mpich-4.3.0
./configure --prefix=/usr/local/mpich-4.3.0 --disable-cxx --disable-fortran --disable-romio --enable-threads=runtime --with-device=ch3
```

Le répertoire désigné par `--prefix=` sera le répertoire d'installation définitive, le chemin donné ici n'est qu'un exemple.

Compilation (plusieurs minutes) :

```
make
```

Installation (en fonction du répertoire final d'installation peut nécessiter les droits root) :

```
sudo make install
```

# Environnement, compilation, exécution

Préparation environnement (à exécuter dans chaque nouveau shell ou à mettre dans votre `.bashrc`) :
```
export PATH=/usr/local/mpich-4.3.0/bin:$PATH
```

Après avoir écrit votre premier programme MPI `monprog.c`, compilez-le avec `mpicc` (`mpicc` se comporte comme un compilateur classique) :
```
prompt> mpicc monprog.c -o monprog.exe
```

On execute autant de fois que nécessaire le programme MPI avec `mpiexec` ou `mpirun` :
```
prompt> mpiexec -n 4 ./monprog.exe
prompt> mpirun -n 2 ./monprog.exe
prompt> etc ...
```

