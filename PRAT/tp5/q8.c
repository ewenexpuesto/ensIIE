#include <assert.h>
#include "mthread/include/mthread.h"

static mthread_sem_t sem;
static int counter = 0;

void *worker(void *arg) {
  for (int i = 0; i < 100; ++i) {
    int res = mthread_sem_wait(&sem);
    assert(res == 0); // vérifie que le sémaphore est bien initialisé
    counter++;
    res = mthread_sem_post(&sem);
    assert(res == 0); // vérifie que le thread a bien post
  }
  return NULL;
}

int main() {
  mthread_init_scheduler_fifo_class(1);

  // un seul thread à la fois dans la section critique
  int res = mthread_sem_init(&sem, 1);
  assert(res == 0);

  mthread_attr_t attr = {0};
  attr.vp = 0;

  mthread_t t1 = mthread_create_thread(&attr, worker, NULL);
  mthread_t t2 = mthread_create_thread(&attr, worker, NULL);

  void *join_res = NULL;
  res = mthread_join(t1, &join_res);
  assert(res == 0);
  res = mthread_join(t2, &join_res);
  assert(res == 0);

  // normalement il doit y avoir 2 * 100 incréments.
  assert(counter == 200);

  return 0;
}
