"""Scheduling algorithms module.
New algorithms are added here.

Notes
-----

A scheduling algorithm receives two parameters:

jobs : List of Job objects
    the current queue of jobs that were submitted to the system but
    not yet scheduled.
cluster : Cluster object
    the Cluster object, which contains the list of nodes in the
    simulation.

These parameters are read but NEVER modified by the scheduler. It will
return a decision, it will NOT actually schedule jobs.


A scheduling algorithm returns a tuple, with three values in this order:

boolean
    is the algorithm returning a decision? If this value is False,
    that means the algorithm has decided not to schedule tasks at
    this moment. In that case, the other two values are irrelevant.
Job
    the Job object describing the job chosen to be executed next.
"""


def fcfs(jobs, cluster, clock):
    """First Come, First Served scheduler.

    Parameters
    ----------
    jobs : list of Job objects
        Queue of available jobs
    cluster : Cluster object
        Cluster containing the nodes required by jobs
    clock : int
        Current clock. Useful for debugging and advanced functions

    Returns
    -------
    bool, Job
        True if a job can be scheduled + the job to be scheduled

    Notes
    -----
    This scheduler will schedule jobs in arrival order.
    If the next job in arrival order cannot be scheduled (because
    there are not enough nodes available), we DO NOT schedule
    others jobs from the queue (we'll wait).
    """
    nextjob = jobs[0]  # we will schedule the first job from the queue

    if cluster.available_nodes >= nextjob.nodes:
        # if we have enough available nodes, we can run the job.
        # For that we will take the N first available nodes
        # (where N is the number of nodes requested by the job)
        return (True, nextjob)
    else:
        # we do NOT have enough nodes, so we will not schedule applications
        return (False, None)


def ff(jobs, cluster, clock):
    """First Fit scheduler.

    Parameters
    ----------
    jobs : list of Job objects
        Queue of available jobs
    cluster : Cluster object
        Cluster containing the nodes required by jobs
    clock : int
        Current clock. Useful for debugging and advanced functions

    Returns
    -------
    bool, Job
        True if a job can be scheduled + the job to be scheduled

    Notes
    -----
    This scheduler will schedule the first job in the queue that
    fits within the available nodes.
    """
    # TODO
    for jobs in jobs:
        if cluster.available_nodes >= jobs.nodes:
            nextjob = jobs
            return (True, nextjob)
    return (False, None)


def sjf(jobs, cluster, clock):
    """Shortest-Job First scheduler.

    Parameters
    ----------
    jobs : list of Job objects
        Queue of available jobs
    cluster : Cluster object
        Cluster containing the nodes required by jobs
    clock : int
        Current clock. Useful for debugging and advanced functions

    Returns
    -------
    bool, Job
        True if a job can be scheduled + the job to be scheduled

    Notes
    -----
    This scheduler will schedule the jobs that have the smallest
    requested run times first.
    It only considers jobs that could be run on the available nodes.
    In the case of a tie, it choses the job with the smallest identifier.
    """
    # TODO
    min = float('inf')
    for jobs in jobs:
        if cluster.available_nodes >= jobs.nodes:
            if jobs.requested_run_time < min:
                min = jobs.requested_run_time
                nextjob = jobs
    if min != float('inf'): # si la liste des jobs n'est pas vide
        return (True, nextjob)
    else:
        return (False, None)



def fcfs_easy(jobs, cluster, clock):
    """First Come, First Served scheduler with EASY backfilling.

    Parameters
    ----------
    jobs : list of Job objects
        Queue of available jobs
    cluster : Cluster object
        Cluster containing the nodes required by jobs
    clock : int
        Current clock. Useful for debugging and advanced functions

    Returns
    -------
    bool, Job
        True if a job can be scheduled + the job to be scheduled
    """
    # TODO
    # Tips:
    # 1. Discover if you can schedule the first job
    # 2. If you cannot, then discover when it could be first scheduled.
    #    Use the information on the dict in cluster.running_jobs
    #    for that. Each job has attributes 'expected_end' and
    #    'nodes'.
    # 3. Using the predicted information, check for the first job
    #    on the list that could be scheduled without delaying the
    #    first job (i.e., its requested_run_time should be smaller
    #    than the predicted start of the first job minus the current clock
    #    or it falls in the extra nodes available).
    # 1.
    if cluster.available_nodes >= jobs[0].nodes:
        return (True, jobs[0])
    # 2.
    else:
        # check if there is enough nodes to run the first job in the queue, if yes we find shadow time if no we keep checking the next time a job finishes
        # first we sort the running jobs by expected_end time without the sorted function
        sorted_running_jobs = []
        for job in cluster.running_jobs.values():
            if len(sorted_running_jobs) == 0:
                sorted_running_jobs.append(job)
            else:
                for i in range(len(sorted_running_jobs)):
                    if job.expected_end < sorted_running_jobs[i].expected_end:
                        sorted_running_jobs.insert(i, job)
                        break
                    elif i == len(sorted_running_jobs) - 1:
                        sorted_running_jobs.append(job)
                        break
        shadow_time = None
        available_nodes = cluster.available_nodes
        for job in sorted_running_jobs:
            shadow_time = job.expected_end
            available_nodes += job.nodes
            if available_nodes >= jobs[0].nodes:
                break
        if shadow_time == None:
            return (False, None)
    # 3.
        # get number of nodes available at shadow time
        available_nodes = cluster.available_nodes
        for job in sorted_running_jobs:
            if job.expected_end <= shadow_time:
                available_nodes += job.nodes

        extra_nodes = available_nodes - jobs[0].nodes
        for job in jobs[1:]:
            if job.nodes <= extra_nodes and job.requested_run_time <= shadow_time - clock:
                return (True, job)
        return (False, None)

def number_of_available_nodes(jobs, cluster, time):
    """Returns the number of available nodes in the cluster at a given time.

    Parameters
    ----------
    jobs : list of Job objects
        Queue of available jobs
    cluster : Cluster object
        Cluster containing the nodes required by jobs
    time : int
        Time at which to check the number of available nodes.

    Returns
    -------
    int
        Number of available nodes in the cluster at the given time.
    """
    available_nodes = cluster.total_nodes
    # get the start time and end time of each job in the cluster and check if it is running at the given time
    for job in jobs:
        if job.expected_end > time and job.schedule_time <= time and job.expected_end != -1:
            available_nodes -= job.nodes
    return available_nodes

# placer le job, et faire passer les jobs qui restent avant si posssible dans les trous
# voir shadow time
# le problème ici pour que le makespan corresponde est qu'on peut dépasser le temps des jobs que l'on met si on a assez de processeurs