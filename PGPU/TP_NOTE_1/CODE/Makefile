FREEIMAGE_INSTALL=/pub/FISE_PGPU35/FreeImage_lib/
default: all

all:
	g++ -I${FREEIMAGE_INSTALL}/include modif_img.cpp -L${FREEIMAGE_INSTALL}/lib/ -lfreeimage -o modif_img.exe
	nvcc -I${FREEIMAGE_INSTALL}/include tp_note1_q1.cu -L${FREEIMAGE_INSTALL}/lib/ -lfreeimage -o tp_note1_q1.exe
	nvcc -I${FREEIMAGE_INSTALL}/include tp_note1_q2.cu -L${FREEIMAGE_INSTALL}/lib/ -lfreeimage -o tp_note1_q2.exe
	nvcc -I${FREEIMAGE_INSTALL}/include tp_note1_q3.cu -L${FREEIMAGE_INSTALL}/lib/ -lfreeimage -o tp_note1_q3.exe
	nvcc -I${FREEIMAGE_INSTALL}/include tp_note1_q4.cu -L${FREEIMAGE_INSTALL}/lib/ -lfreeimage -o tp_note1_q4.exe
clean:
	rm -f *.o modif_img.exe
