#include <cuda_runtime.h>
#include <stdlib.h>
#include <stdio.h>
#include <iostream>
#include <string.h>
#include "FreeImage.h"

#define WIDTH 1920
#define HEIGHT 1024
#define BPP 24 // Since we're outputting three 8 bit RGB values

using namespace std;

__global__ void kernel(unsigned int *d_img, unsigned int *d_tmp, unsigned int width, unsigned int height)
{
    int j = blockIdx.x * blockDim.x + threadIdx.x;
    int i = blockIdx.y * blockDim.y + threadIdx.y;

    // 25 car c'est un multiple de blockSize
    __shared__ unsigned int rouge[25][25]; // 5 fois 5 pixels
    __shared__ unsigned int vert[25][25];
    __shared__ unsigned int bleu[25][25];

    // Le pixel en position (i,j) se retrouve à la position (height-i, j)
    if (i < height && j < width)
    {
      // on applique le flou gaussien au pixel (i,j)
      unsigned int somme_rouge = 0;
      unsigned int somme_vert = 0;
      unsigned int somme_bleu = 0;
      // si on ne sort pas du bord
      if (i > 2 && i < height-3 && j > 2 && j < width-3)
      {
        // chaque thread remplit une partie de la shared memory
        rouge[threadIdx.y][threadIdx.x] = d_tmp[((i * width) + j) * 3 + 0];
        vert[threadIdx.y][threadIdx.x] = d_tmp[((i * width) + j) * 3 + 1];
        bleu[threadIdx.y][threadIdx.x] = d_tmp[((i * width) + j) * 3 + 2];
        __syncthreads();
        // LE FLOU GAUSSIEN FONCTIONNE SI ON INVERSE LES COMMENTAIRES ET LES DECOMMENTAIRES DANS LES LIGNES SUIVANTES, MAIS SANS MEMOIRE PARTAGEE
        // rouge
        somme_rouge = 0;
        //somme_rouge += 2* (d_tmp[(((i-2) * width) + (j-2))*3 + 0] + d_tmp[(((i-2) * width) + (j+2))*3 + 0] + d_tmp[(((i+2) * width) + (j-2))*3 + 0] + d_tmp[(((i+2) * width) + (j+2))*3 + 0]);
        somme_rouge += 2* (rouge[threadIdx.y-2][threadIdx.x-2] + rouge[threadIdx.y-2][threadIdx.x+2] + rouge[threadIdx.y+2][threadIdx.x-2] + rouge[threadIdx.y+2][threadIdx.x+2]);
        //somme_rouge += 4* (d_tmp[(((i-1) * width) + (j-2))*3 + 0] + d_tmp[(((i-1) * width) + (j+2))*3 + 0] + d_tmp[(((i+1) * width) + (j-2))*3 + 0] + d_tmp[(((i+1) * width) + (j+2))*3 + 0] + d_tmp[(((i-2) * width) + (j-1))*3 + 0] + d_tmp[(((i-2) * width) + (j+1))*3 + 0] + d_tmp[(((i+2) * width) + (j-1))*3 + 0] + d_tmp[(((i+2) * width) + (j+1))*3 + 0]);
        somme_rouge += 4* (rouge[threadIdx.y-1][threadIdx.x-2] + rouge[threadIdx.y-1][threadIdx.x+2] + rouge[threadIdx.y+1][threadIdx.x-2] + rouge[threadIdx.y+1][threadIdx.x+2] + rouge[threadIdx.y-2][threadIdx.x-1] + rouge[threadIdx.y-2][threadIdx.x+1] + rouge[threadIdx.y+2][threadIdx.x-1] + rouge[threadIdx.y+2][threadIdx.x+1]);
        //somme_rouge += 5* (d_tmp[(((i-0) * width) + (j-2))*3 + 0] + d_tmp[(((i-0) * width) + (j+2))*3 + 0] + d_tmp[(((i+2) * width) + (j-0))*3 + 0] + d_tmp[(((i+2) * width) + (j+0))*3 + 0]);
        somme_rouge += 5* (rouge[threadIdx.y][threadIdx.x-2] + rouge[threadIdx.y][threadIdx.x+2] + rouge[threadIdx.y+2][threadIdx.x] + rouge[threadIdx.y+2][threadIdx.x]);
        //somme_rouge += 9* (d_tmp[(((i-1) * width) + (j-1))*3 + 0] + d_tmp[(((i-1) * width) + (j+1))*3 + 0] + d_tmp[(((i+1) * width) + (j-1))*3 + 0] + d_tmp[(((i+1) * width) + (j+1))*3 + 0]);
        somme_rouge += 9* (rouge[threadIdx.y-1][threadIdx.x-1] + rouge[threadIdx.y-1][threadIdx.x+1] + rouge[threadIdx.y+1][threadIdx.x-1] + rouge[threadIdx.y+1][threadIdx.x+1]);
        //somme_rouge += 12* (d_tmp[(((i-0) * width) + (j-1))*3 + 0] + d_tmp[(((i-0) * width) + (j+1))*3 + 0] + d_tmp[(((i+1) * width) + (j-0))*3 + 0] + d_tmp[(((i+1) * width) + (j+0))*3 + 0]);
        somme_rouge += 12* (rouge[threadIdx.y][threadIdx.x-1] + rouge[threadIdx.y][threadIdx.x+1] + rouge[threadIdx.y+1][threadIdx.x] + rouge[threadIdx.y+1][threadIdx.x]);
        //somme_rouge += 15* (d_tmp[(((i-0) * width) + (j-0))*3 + 0]);
        somme_rouge += 15* (rouge[threadIdx.y][threadIdx.x]);
        somme_rouge = somme_rouge /159;
        int idx = ((i * width) + j) * 3;
        d_img[idx + 0] = somme_rouge;

        // vert
        somme_vert = 0;
        //somme_vert += 2* (d_tmp[(((i-2) * width) + (j-2))*3 + 1] + d_tmp[(((i-2) * width) + (j+2))*3 + 1] + d_tmp[(((i+2) * width) + (j-2))*3 + 1] + d_tmp[(((i+2) * width) + (j+2))*3 + 1]);
        somme_vert += 2* (vert[threadIdx.y-2][threadIdx.x-2] + vert[threadIdx.y-2][threadIdx.x+2] + vert[threadIdx.y+2][threadIdx.x-2] + vert[threadIdx.y+2][threadIdx.x+2]);
        //somme_vert += 4* (d_tmp[(((i-1) * width) + (j-2))*3 + 1] + d_tmp[(((i-1) * width) + (j+2))*3 + 1] + d_tmp[(((i+1) * width) + (j-2))*3 + 1] + d_tmp[(((i+1) * width) + (j+2))*3 + 1] + d_tmp[(((i-2) * width) + (j-1))*3 + 1] + d_tmp[(((i-2) * width) + (j+1))*3 + 1] + d_tmp[(((i+2) * width) + (j-1))*3 + 1] + d_tmp[(((i+2) * width) + (j+1))*3 + 1]);
        somme_vert += 4* (vert[threadIdx.y-1][threadIdx.x-2] + vert[threadIdx.y-1][threadIdx.x+2] + vert[threadIdx.y+1][threadIdx.x-2] + vert[threadIdx.y+1][threadIdx.x+2] + vert[threadIdx.y-2][threadIdx.x-1] + vert[threadIdx.y-2][threadIdx.x+1] + vert[threadIdx.y+2][threadIdx.x-1] + vert[threadIdx.y+2][threadIdx.x+1]);
        //somme_vert += 5* (d_tmp[(((i-0) * width) + (j-2))*3 + 1] + d_tmp[(((i-0) * width) + (j+2))*3 + 1] + d_tmp[(((i+2) * width) + (j-0))*3 + 1] + d_tmp[(((i+2) * width) + (j+0))*3 + 1]);
        somme_vert += 5* (vert[threadIdx.y][threadIdx.x-2] + vert[threadIdx.y][threadIdx.x+2] + vert[threadIdx.y+2][threadIdx.x] + vert[threadIdx.y+2][threadIdx.x]);
        //somme_vert += 9* (d_tmp[(((i-1) * width) + (j-1))*3 + 1] + d_tmp[(((i-1) * width) + (j+1))*3 + 1] + d_tmp[(((i+1) * width) + (j-1))*3 + 1] + d_tmp[(((i+1) * width) + (j+1))*3 + 1]);
        somme_vert += 9* (vert[threadIdx.y-1][threadIdx.x-1] + vert[threadIdx.y-1][threadIdx.x+1] + vert[threadIdx.y+1][threadIdx.x-1] + vert[threadIdx.y+1][threadIdx.x+1]);
        //somme_vert += 12* (d_tmp[(((i-0) * width) + (j-1))*3 + 1] + d_tmp[(((i-0) * width) + (j+1))*3 + 1] + d_tmp[(((i+1) * width) + (j-0))*3 + 1] + d_tmp[(((i+1) * width) + (j+0))*3 + 1]);
        somme_vert += 12* (vert[threadIdx.y][threadIdx.x-1] + vert[threadIdx.y][threadIdx.x+1] + vert[threadIdx.y+1][threadIdx.x] + vert[threadIdx.y+1][threadIdx.x]);
        //somme_vert += 15* (d_tmp[(((i-0) * width) + (j-0))*3 + 1]);
        somme_vert += 15* (vert[threadIdx.y][threadIdx.x]);
        somme_vert = somme_vert /159;
        d_img[idx + 1] = somme_vert;

        // bleu
        somme_bleu = 0;
        //somme_bleu += 2* (d_tmp[(((i-2) * width) + (j-2))*3 + 2] + d_tmp[(((i-2) * width) + (j+2))*3 + 2] + d_tmp[(((i+2) * width) + (j-2))*3 + 2] + d_tmp[(((i+2) * width) + (j+2))*3 + 2]);
        somme_bleu += 2* (bleu[threadIdx.y-2][threadIdx.x-2] + bleu[threadIdx.y-2][threadIdx.x+2] + bleu[threadIdx.y+2][threadIdx.x-2] + bleu[threadIdx.y+2][threadIdx.x+2]);
        //somme_bleu += 4* (d_tmp[(((i-1) * width) + (j-2))*3 + 2] + d_tmp[(((i-1) * width) + (j+2))*3 + 2] + d_tmp[(((i+1) * width) + (j-2))*3 + 2] + d_tmp[(((i+1) * width) + (j+2))*3 + 2] + d_tmp[(((i-2) * width) + (j-1))*3 + 2] + d_tmp[(((i-2) * width) + (j+1))*3 + 2] + d_tmp[(((i+2) * width) + (j-1))*3 + 2] + d_tmp[(((i+2) * width) + (j+1))*3 + 2]);
        somme_bleu += 4* (bleu[threadIdx.y-1][threadIdx.x-2] + bleu[threadIdx.y-1][threadIdx.x+2] + bleu[threadIdx.y+1][threadIdx.x-2] + bleu[threadIdx.y+1][threadIdx.x+2] + bleu[threadIdx.y-2][threadIdx.x-1] + bleu[threadIdx.y-2][threadIdx.x+1] + bleu[threadIdx.y+2][threadIdx.x-1] + bleu[threadIdx.y+2][threadIdx.x+1]);
        //somme_bleu += 5* (d_tmp[(((i-0) * width) + (j-2))*3 + 2] + d_tmp[(((i-0) * width) + (j+2))*3 + 2] + d_tmp[(((i+2) * width) + (j-0))*3 + 2] + d_tmp[(((i+2) * width) + (j+0))*3 + 2]);
        somme_bleu += 5* (bleu[threadIdx.y][threadIdx.x-2] + bleu[threadIdx.y][threadIdx.x+2] + bleu[threadIdx.y+2][threadIdx.x] + bleu[threadIdx.y+2][threadIdx.x]);
        //somme_bleu += 9* (d_tmp[(((i-1) * width) + (j-1))*3 + 2] + d_tmp[(((i-1) * width) + (j+1))*3 + 2] + d_tmp[(((i+1) * width) + (j-1))*3 + 2] + d_tmp[(((i+1) * width) + (j+1))*3 + 2]);
        somme_bleu += 9* (bleu[threadIdx.y-1][threadIdx.x-1] + bleu[threadIdx.y-1][threadIdx.x+1] + bleu[threadIdx.y+1][threadIdx.x-1] + bleu[threadIdx.y+1][threadIdx.x+1]);
        //somme_bleu += 12* (d_tmp[(((i-0) * width) + (j-1))*3 + 2] + d_tmp[(((i-0) * width) + (j+1))*3 + 2] + d_tmp[(((i+1) * width) + (j-0))*3 + 2] + d_tmp[(((i+1) * width) + (j+0))*3 + 2]);
        somme_bleu += 12* (bleu[threadIdx.y][threadIdx.x-1] + bleu[threadIdx.y][threadIdx.x+1] + bleu[threadIdx.y+1][threadIdx.x] + bleu[threadIdx.y+1][threadIdx.x]);
        //somme_bleu += 15* (d_tmp[(((i-0) * width) + (j-0))*3 + 2]);
        somme_bleu += 15* (bleu[threadIdx.y][threadIdx.x]);
        somme_bleu = somme_bleu /159;
        d_img[idx + 2] = somme_bleu;
        __syncthreads();
      }
    }

// Pour les couleurs
//     for ( int y =0; y<height/2; y++)
//   {
//     for ( int x =0; x<width/2; x++)
//     {
//       // if( x < (width/2 * 0.75) || y < (height/2 * 0.65))
//       {
//         int idx = ((y * width) + x) * 3;
//         d_img[idx + 0] /= 2;
//         d_img[idx + 1] /= 4;
//         d_img[idx + 2] = 0xFF / 1.5;
//       }
//     }
//   }

//   for ( int y =height/2; y<height; y++)
//   {
//     for ( int x =width/2; x<width; x++)
//     {
//       // if( x >= ((width/2) + (width/2 * 0.25)) || y >= ((height/2) + (height/2 * 0.35)))
//       {
//         int idx = ((y * width) + x) * 3;
//         d_img[idx + 0] = 0xFF - d_img[idx + 0];
//         d_img[idx + 1] = 0xFF / 2;
//         d_img[idx + 2] /= 4;
//       }
//     }
//   }

//   for ( int y =height/2; y<height; y++)
//   {
//     for ( int x = 0; x < width / 2; x++)
//     {
//       // if( x < (width/2 * 0.75) || y >= (height/2) + (height/2 * 0.35))
//       {
//         int idx = ((y * width) + x) * 3;
//         d_img[idx + 0] = 0xFF / 2;
//         d_img[idx + 1] /= 2;
//         d_img[idx + 2] /= 2;
//       }
//     }
//   }

//   for ( int y = 0; y < height / 2; y++)
//   {
//     for ( int x = width/2; x < width; x++)
//     {
//       // if( x >= ((width/2) + (width/2 * 0.25)) || y < (height/2 * 0.65))
//       {
//         int idx = ((y * width) + x) * 3;
//         int grey = d_img[idx+0]*0.299 + d_img[idx+1]*0.587 + d_img[idx+2]*0.114;
//         //d_img[idx + 0] = 0xFF - d_img[idx + 0];
//         //d_img[idx + 1] = 0xFF - d_img[idx + 1];
//         //d_img[idx + 2] = 0xFF - d_img[idx + 2];
//         d_img[idx + 0] = grey;
//         d_img[idx + 1] = grey;
//         d_img[idx + 2] = grey;
//       }
//     }
//  }
}

int main (int argc , char** argv)
{
  FreeImage_Initialise();
  const char *PathName = "img.jpg";
  const char *PathDest = "new_img.png";
  // load and decode a regular file
  FREE_IMAGE_FORMAT fif = FreeImage_GetFileType(PathName);

  FIBITMAP* bitmap = FreeImage_Load(FIF_JPEG, PathName, 0);

  if(! bitmap )
    exit( 1 ); //WTF?! We can't even allocate images ? Die !

  unsigned width  = FreeImage_GetWidth(bitmap);
  unsigned height = FreeImage_GetHeight(bitmap);
  unsigned pitch  = FreeImage_GetPitch(bitmap);

  fprintf(stderr, "Processing Image of size %d x %d\n", width, height);

  unsigned int *img = (unsigned int*) malloc(sizeof(unsigned int) * 3 * width * height);
  unsigned int *d_img = (unsigned int*) malloc(sizeof(unsigned int) * 3 * width * height);
  unsigned int *d_tmp = (unsigned int*) malloc(sizeof(unsigned int) * 3 * width * height);

  BYTE *bits = (BYTE*)FreeImage_GetBits(bitmap);
  for ( int y =0; y<height; y++)
  {
    BYTE *pixel = (BYTE*)bits;
    for ( int x =0; x<width; x++)
    {
      int idx = ((y * width) + x) * 3;
      img[idx + 0] = pixel[FI_RGBA_RED];
      img[idx + 1] = pixel[FI_RGBA_GREEN];
      img[idx + 2] = pixel[FI_RGBA_BLUE];
      pixel += 3;
    }
    // next line
    bits += pitch;
  }

  memcpy(d_img, img, 3 * width * height * sizeof(unsigned int));
  memcpy(d_tmp, img, 3 * width * height * sizeof(unsigned int));

  // Kernel

  int blockSize = 5; // comme ça j'ai accès dans le même bloc aux voisins nécessaires au calcul du filtre sans que cela ne coûte trop cher d'aller dans un autre bloc
  int number_of_blocks_x = (width + blockSize - 1) / blockSize;
  int number_of_blocks_y = (height + blockSize - 1) / blockSize;
  cudaMalloc(&d_img, 3 * width * height * sizeof(unsigned int));
  cudaMalloc(&d_tmp, 3 * width * height * sizeof(unsigned int));
  cudaMemcpy(d_img, img, 3 * width * height * sizeof(unsigned int), cudaMemcpyHostToDevice);
  cudaMemcpy(d_tmp, img, 3 * width * height * sizeof(unsigned int), cudaMemcpyHostToDevice);
  dim3 dimGrid(number_of_blocks_x, number_of_blocks_y);
  dim3 dimBlock(blockSize, blockSize);
  kernel<<<dimGrid, dimBlock>>>(d_img, d_tmp, width, height);
  cudaMemcpy(img, d_img, 3 * width * height * sizeof(unsigned int), cudaMemcpyDeviceToHost);

  // Copy back
  //memcpy(img, final, 3 * width * height * sizeof(unsigned int));

  bits = (BYTE*)FreeImage_GetBits(bitmap);
  for ( int y =0; y<height; y++)
  {
    BYTE *pixel = (BYTE*)bits;
    for ( int x =0; x<width; x++)
    {
      RGBQUAD newcolor;

      int idx = ((y * width) + x) * 3;
      newcolor.rgbRed = img[idx + 0];
      newcolor.rgbGreen = img[idx + 1];
      newcolor.rgbBlue = img[idx + 2];

      if(!FreeImage_SetPixelColor(bitmap, x, y, &newcolor))
      { fprintf(stderr, "(%d, %d) Fail...\n", x, y); }

      pixel+=3;
    }
    // next line
    bits += pitch;
  }

  if( FreeImage_Save (FIF_PNG, bitmap , PathDest , 0 ))
    cout << "Image successfully saved ! " << endl ;
  FreeImage_DeInitialise(); //Cleanup !

  cudaFree(d_img);
  cudaFree(d_tmp);

  free(img);
  // pas besoin sinon segfault
  //free(d_img);
  //free(d_tmp);
}
