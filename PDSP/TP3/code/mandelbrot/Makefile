BIN= mandelbrot_gui mandelbrot mandelbrot_par mandelbrot_gui_par

all:$(BIN)

mandelbrot_gui: mandelbrot_seq.c
	gcc -L/usr/X11R6/lib -DWITH_DISPLAY mandelbrot_seq.c -o $@ -fopenmp  -lX11

mandelbrot: mandelbrot_seq.c
	gcc mandelbrot_seq.c -o $@ -fopenmp

mandelbrot_gui_par: mandelbrot_par.c
	gcc -L/usr/X11R6/lib -DWITH_DISPLAY mandelbrot_par.c -o $@ -fopenmp  -lX11

mandelbrot_par: mandelbrot_par.c
	gcc mandelbrot_par.c -o $@ -fopenmp

run : mandelbrot_par
	./run.sh $^ 2000
	./run.sh $^ 5000
	./run.sh $^ 10000
clean:
	rm -f $(BIN)
