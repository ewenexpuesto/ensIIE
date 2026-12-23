#include <assert.h>
#include "mthread/include/mthread.h"

static mthread_cond_t cond;
static mthread_mutex_t mut;

static int start_work = 0; // pour indiquer aux threads de commencer à travailler
static int counter = 0;
static int finished_workers = 0;

enum { NB_WORKERS = 2, NB_ROUNDS = 5 };

void * worker(void *arg) {
  (void)arg;

  int res = mthread_mutex_lock(&mut); // lock pour accéder start_work
  assert(res == 0);

  for (int i = 0; i < NB_ROUNDS; i = i+1) {
    if (!start_work) { // si start_work n'est pas à 1, on attend que le master le mette à 1 pour commencer à travailler
      res = mthread_cond_wait(&cond, &mut);
      assert(res == 0);
      res = mthread_mutex_lock(&mut);
      assert(res == 0);
      i = i-1; // pour recommencer la boucle une fois que le thread est réveillé
      continue;
    }

    counter++;
  }

  finished_workers++;
  res = mthread_mutex_unlock(&mut);
  assert(res == 0);
  return NULL;
}

int main(void) {
  int res = 0;
  mthread_init_scheduler_fifo_class(1); // 1 VP

  res = mthread_mutex_init(NULL, &mut);
  assert(res == 0);
  res = mthread_cond_init(&cond);
  assert(res == 0);

  // initialisation des threads
  mthread_attr_t attr = {};
  attr.vp = 0;
  mthread_t workers[NB_WORKERS];
  for (int i = 0; i < NB_WORKERS; ++i) {
    workers[i] = mthread_create_thread(&attr, worker, NULL); // attr représente les attributs du thread, worker est la fonction à exécuter, NULL est l'argument passé à la fonction worker
    assert(workers[i] != NULL);
  }

  res = mthread_mutex_lock(&mut);
  assert(res == 0);
  start_work = 1;
  res = mthread_cond_broadcast(&cond);
  assert(res == 0);
  res = mthread_mutex_unlock(&mut);
  assert(res == 0);
  mthread_yield();

  void *join_res = NULL;
  for (int i = 0; i < NB_WORKERS; ++i) {
    res = mthread_join(workers[i], &join_res);
    assert(res == 0);
  }

  assert(counter == NB_WORKERS * NB_ROUNDS);
  assert(finished_workers == NB_WORKERS);

  res = mthread_cond_destroy(&cond);
  assert(res == 0);
  return 0;
}
