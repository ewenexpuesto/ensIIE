#include <mthread.h>
#include <mthread_thread.h>
#include <mthread_common_helpers.h>
#include <mthread_vp_internal.h>
#include <stdexcept>

int mthread_sem_init(mthread_sem_t *sem, int value) {
  if (sem == nullptr) {
    return MTHREAD_SEM_ERROR_INIT;
  }
  if (value < 0) {
    return MTHREAD_SEM_ERROR_INIT;
  }
  if (sem->initialized) {
    // si le sémaphore a déjà été initialisé
    return MTHREAD_SEM_ERROR_INIT;
  }
  sem->value = value;
  sem->initialized = true;
  sem->thread_list.head = nullptr;
  sem->thread_list.tail = nullptr;
  atomic_flag_clear(&(sem->thread_list_spinlock));
  return 0;
}

int mthread_sem_wait(mthread_sem_t *sem) {
  if (sem == nullptr) {
    return MTHREAD_SEM_ERROR_NULL;
  }
  if (!sem->initialized) {
    return MTHREAD_SEM_ERROR_INIT;
  }
  mthread_internal_spin_lock(&(sem->thread_list_spinlock));
  if (sem->value > 0) {
    sem->value--; // le thread est rentré dans le sémaphore
    mthread_internal_spin_unlock(&(sem->thread_list_spinlock));
    return 0;
  } 
  else { // sem->value <= 0, le thread doit attendre
    mthread_list_item_t thread_courant; // on utilise la structure fournie pour ajouter le thread courant à la liste d'attente du sémaphore
    thread_courant.thread = mthread_self(); // initialisation du thread courant
    insert_tail_in_list(&thread_courant, &sem->thread_list);
    mthread_block_self(&(sem->thread_list_spinlock));
    return 0;
  }
}

int mthread_sem_post(mthread_sem_t *sem) {
  if (sem == nullptr) {
    return MTHREAD_SEM_ERROR_NULL;
  }
  if (!sem->initialized) {
    return MTHREAD_SEM_ERROR_INIT;
  }
  mthread_internal_spin_lock(&(sem->thread_list_spinlock));
  if (sem->thread_list.head != nullptr) {
    mthread_list_item_t *thread_reveille = remove_head_in_list(&(sem->thread_list));
    mthread_internal_spin_unlock(&(sem->thread_list_spinlock));
    mthread_wake_thread(thread_reveille->thread);
    return 0;
  }
  else { // aucun thread en attente, on incrémente la valeur du sémaphore
    sem->value++;
    mthread_internal_spin_unlock(&(sem->thread_list_spinlock));
    return 0;
  }
}

int mthread_sem_getvalue(mthread_sem_t *sem, int *val) {
  if (sem == nullptr) {
    return MTHREAD_SEM_ERROR_NULL;
  }
  if (val == nullptr) {
    return MTHREAD_SEM_ERROR_NULL;
  }
  if (!sem->initialized) {
    return MTHREAD_SEM_ERROR_INIT;
  }
  mthread_internal_spin_lock(&(sem->thread_list_spinlock));
  int value = sem->value;
  mthread_internal_spin_unlock(&(sem->thread_list_spinlock));
  *val = value;
  return value;
}

int mthread_sem_trylock(mthread_sem_t *sem) {
  if (sem == nullptr) {
    return MTHREAD_SEM_ERROR_NULL;
  }
  if (!sem->initialized) {
    return MTHREAD_SEM_ERROR_INIT;
  }
  mthread_internal_spin_lock(&(sem->thread_list_spinlock));
  if (sem->value > 0) {
    sem->value--; // le thread est rentré dans le sémaphore
    mthread_internal_spin_unlock(&(sem->thread_list_spinlock));
    return 0;
  }
  else { // sem->value <= 0, le thread ne bloque pas
    mthread_internal_spin_unlock(&(sem->thread_list_spinlock));
    return MTHREAD_SEM_ERROR_ALREADY_LOCKED;
  }
}

