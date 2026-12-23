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

    if (j < width*height)
    {
      // si le j est en haut
      if (j >= width*height/2)
      {
        // si le j est à gauche, saturation orange, dans ce cas le blockIdx.x est pair
        if (blockIdx.x % 4 < 2)
        {
          d_img[j * 3 + 0] = 255 - d_img[j * 3 + 0];
          d_img[j * 3 + 1] = 255/2;
          d_img[j * 3 + 2] = d_img[j * 3 + 2] / 4;
        }
        // en haut à droite, sans saturation
        else if(blockIdx.x % 4 >= 2)
        {
          unsigned int grey = d_tmp[j * 3 + 0] * 0.299 + d_tmp[j * 3 + 1] * 0.587 + d_tmp[j * 3 + 2] * 0.114;
          d_img[j * 3 + 0] = grey;
          d_img[j * 3 + 1] = grey;
          d_img[j * 3 + 2] = grey;
        }
        else
        {
          printf("Erreur : j = %d\n", j);
        }
      }
      // si le j est en bas
      else if (j < width*height/2)
      {
        if(blockIdx.x % 4 < 2)
          {
            // en bas à gauche saturation rouge
            d_img[j * 3 + 0] = 255/2;
            d_img[j * 3 + 1] = d_img[j * 3 + 1] / 2;
            d_img[j * 3 + 2] = d_img[j * 3 + 2] / 2;
          }
        else if(blockIdx.x % 4 >= 2)
          {
            // en bas à droite, saturation violette
            d_img[j * 3 + 0] = d_img[j * 3 + 0] / 2;
            d_img[j * 3 + 1] = d_img[j * 3 + 1] / 4;
            d_img[j * 3 + 2] = 255/1.5;
          }
        else
          {
            printf("Erreur : j = %d\n", j);
          }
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
  // int blockSize = 16;
  // int number_of_blocks_x = (width + blockSize - 1) / blockSize;
  // int number_of_blocks_y = (height + blockSize - 1) / blockSize;
  cudaMalloc(&d_img, 3 * width * height * sizeof(unsigned int));
  cudaMalloc(&d_tmp, 3 * width * height * sizeof(unsigned int));
  cudaMemcpy(d_img, img, 3 * width * height * sizeof(unsigned int), cudaMemcpyHostToDevice);
  cudaMemcpy(d_tmp, img, 3 * width * height * sizeof(unsigned int), cudaMemcpyHostToDevice);
  int threadsPerBlock = width/4; // pour diviser la largeur par 4 en se repérant avec le mod 4 du blockId ; on doit diviser par 4 car si on divise juste par 2, on dépasse la limite du nombre de threadsPerBlock en cuda
  int blocksPerGrid = height*4; // on a bien threadsPerBlock * blocksPerGrid = width*height
  // dim3 dimGrid(number_of_blocks_x, number_of_blocks_y);
  // dim3 dimBlock(blockSize, blockSize);
  printf("threadsPerBlock = %d, blocksPerGrid = %d\n", threadsPerBlock, blocksPerGrid);
  kernel<<<blocksPerGrid, threadsPerBlock>>>(d_img, d_tmp, width, height);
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
