import numpy as np 
import matplotlib.pyplot as plt 
from matplotlib.colors import ListedColormap
import sys

fichier_res = sys.argv[1] 
nb_iter = int(sys.argv[2]) 


for i in range(nb_iter):
   fich = fichier_res + "-" + "%i.chkpt" %i  
   donnees = np.fromfile(fich, dtype=np.int32)
   xrow = donnees[0]
   ncol = donnees[1]
   iteration = donnees[2] 
   mat = np.reshape(donnees[3:],(xrow,ncol))


   cmap_colors = ['#FF0000', '#0000FF']  
   custom_cmap = ListedColormap(cmap_colors)

   plt.imshow(mat,origin="lower",aspect="auto", cmap=custom_cmap, vmin=0, vmax=1) ;
   plt.title("Jeu de la vie - iteration %i" %iteration)
   plt.colorbar(ticks=[0,1])
   plt.savefig("res-%s.png" %fich,dpi=200) 
   print("Sauvegarde de la figure pour iteration %i" %iteration)
   plt.clf()



