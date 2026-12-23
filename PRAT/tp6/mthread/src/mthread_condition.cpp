#include <mthread.h>
#include <mthread_common_helpers.h>
#include <mthread_thread.h>
#include <mthread_vp_internal.h>
#include <stdexcept>

int mthread_cond_init(mthread_cond_t *cond) {
  if (cond == nullptr) {
    return MTHREAD_COND_ERROR_NULL;
  }
  if (cond -> initialized) {
    return MTHREAD_COND_ERROR_INIT;
  }
  cond -> initialized = true;
  cond -> wait_list.head = NULL; // initialisation de wait_list
  cond -> wait_list.tail = NULL;
  atomic_flag_clear(&(cond->spinlock));
  return 0;
}

int mthread_cond_signal(mthread_cond_t *cond) {
  if (cond == nullptr) {
    return MTHREAD_COND_ERROR_NULL;
  }
  if (!cond -> initialized) {
    return MTHREAD_COND_ERROR_INIT;
  }

  if (cond->wait_list.head == nullptr) {
    return 0;
  }

  mthread_internal_spin_lock(&(cond->spinlock));
  mthread_list_item_t *head = remove_head_in_list(&(cond->wait_list));
  mthread_internal_spin_unlock(&(cond->spinlock));
  
  mthread_wake_thread(head->thread);

  return 0;
}

int mthread_cond_wait(mthread_cond_t *cond, mthread_mutex_t *mut) {
  if (!cond -> initialized) {
    return MTHREAD_COND_ERROR_INIT;
  }

  mthread_internal_spin_lock(&(cond -> spinlock));
  mthread_list_item_t head;
  mthread_t current_thread = mthread_self(); // mthread_self() retourne un pointeur vers la structure de thread courante
  head.thread = current_thread; // head.thread pointe vers la struct de thread courante
  insert_tail_in_list(&head, &(cond -> wait_list));

  if (mthread_mutex_unlock(mut) != 0) { // si le mutex n'est pas vérouillé
    mthread_internal_spin_unlock(&(cond->spinlock)); // dans ce cas, on laisse le thread dans la liste d'attente mais on unlock pour éviter de blquer les autres threads
    return MTHREAD_COND_ERROR_NOT_LOCKED;
  }

  mthread_block_self(&(cond->spinlock)); // on peut bloquer le thread

  return 0;
}

int mthread_cond_broadcast(mthread_cond_t *cond) {
  if (cond == nullptr) {
    return MTHREAD_COND_ERROR_NULL;
  }
  if (!cond -> initialized) {
    return MTHREAD_COND_ERROR_INIT;
  }

  while (true) { // réveille tous les threads en attente
    mthread_internal_spin_lock(&(cond->spinlock));
    bool empty = (cond->wait_list.head == nullptr); // vérifie si la liste d'attente est vide
    mthread_internal_spin_unlock(&(cond->spinlock));

    if (empty) { // si la liste d'attente est vide, on arrête la boucle
      break;
    }

    mthread_cond_signal(cond); // sinon, on réveille un thread et on recommence la boucle pour vérifier s'il en reste d'autres à réveiller
  }

  return 0;
}

int mthread_cond_destroy(mthread_cond_t *cond) {
  if (!cond -> initialized) {
    return MTHREAD_COND_ERROR_INIT;
  }
  cond -> initialized = false;
  cond -> wait_list.head = nullptr;
  cond -> wait_list.tail = nullptr;
  atomic_flag_clear(&(cond->spinlock));
  return 0;
}
