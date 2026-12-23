CC = gcc
CFLAGS = -Wall -Wextra -O0
PTH_LIBS = -lpth

all: question_4 question_5 question_7 question_8

question_4: question_4.c
	$(CC) $(CFLAGS) -pthread -o $@ $< $(PTH_LIBS)

question_5: question_5.c
	$(CC) $(CFLAGS) -pthread -o $@ $<

question_7: question_7.c
	$(CC) $(CFLAGS) -pthread -o $@ $< $(PTH_LIBS)

question_8: question_8.c
	$(CC) $(CFLAGS) -pthread -o $@ $<

clean:
	rm -f question_4 question_5 question_7 question_8
