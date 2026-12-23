"""Scheduling algorithms module. New algorithms are added here."""
import heapq
import random

limits = []

def roundrobin(tasks, pes):
    """Simple load-unaware round robin algorithm"""
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    for task in range(numtasks):
        mapping[task] = task % numpes
    return mapping

def greedy(tasks, pes):
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    loads = [0] * numpes # current load on each PE
    for task in range(numtasks):
        # find the PE with the least load
        min_pe = loads.index(min(loads))
        mapping[task] = min_pe
        loads[min_pe] += tasks.loads[task]
    return mapping

def sort_list(values, indices):
    """Sort values and indices in parallel, in decreasing order."""
    n = len(values)
    for i in range(n):
        for j in range(i + 1, n):
            if values[i] < values[j]:
                values[i], values[j] = values[j], values[i]
                indices[i], indices[j] = indices[j], indices[i]
    return values, indices

def lpt(tasks, pes):
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    loads = [0] * numpes # current load on each PE
    # we first sort the task indices in decreasing order of their loads
    task_indices = list(range(numtasks))
    _, sorted_indices = sort_list(tasks.loads.copy(), task_indices)

    for task in sorted_indices:
        # find the PE with the least load
        min_pe = loads.index(min(loads))
        # then greedyly assign the task to that PE
        mapping[task] = min_pe
        loads[min_pe] += tasks.loads[task]
    return mapping

def lpt_with_limits(tasks, pes): # limits is a list of maximum loads for each PE
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    loads = [0] * numpes # current load on each PE
    # we first sort the task indices in decreasing order of their loads
    task_indices = list(range(numtasks))
    _, sorted_indices = sort_list(tasks.loads.copy(), task_indices)

    for task in sorted_indices:
        # find the PE with the least load that can accommodate the task
        min_pe = -1
        min_load = float('inf')
        for pe in range(numpes):
            if loads[pe] + tasks.loads[task] <= limits[pe]:
                if loads[pe] < min_load:
                    min_load = loads[pe]
                    min_pe = pe
        if min_pe == -1:
            raise ValueError(f"Task {task} cannot be assigned to any PE without exceeding limits.")
        mapping[task] = min_pe
        loads[min_pe] += tasks.loads[task]
    return mapping

def list_scheduling_compact(tasks, pes):
    """Compact list scheduling: split the task list into contiguous groups and assign each group to one PE.

    If the number of tasks is not divisible by the number of PEs, the remaining tasks are
    distributed one by one to the first PEs.
    """
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks

    base = numtasks // numpes
    rest = numtasks % numpes

    task_index = 0
    for pe in range(numpes):
        group_size = base + (1 if pe < rest else 0)
        for _ in range(group_size):
            mapping[task_index] = pe
            task_index += 1

    return mapping

def list_scheduler_for_uniform_resources(tasks, pes):
    speed = [1, 2, 3]
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    loads = [0] * numpes
    for task in range(numtasks):
        min_pe = loads.index(min(loads))
        loads[min_pe] += tasks.loads[task] / speed[min_pe]
        mapping[task] = min_pe
    return mapping

# question 11
def dag(tasks, pes):
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    loads = [0] * numpes
    task_dependencies = tasks.dependencies
    ready_tasks = [task for task in range(numtasks) if not task_dependencies[task]]
    for task in range(numtasks):
        if task in ready_tasks:
            min_pe = loads.index(min(loads))
            mapping[task] = min_pe
            loads[min_pe] += tasks.loads[task]
    return mapping

# question 12
def dag_critical_path(tasks, pes):
    numtasks = tasks.num
    numpes = pes.num
    mapping = [-1] * numtasks
    loads = [0] * numpes
    task_dependencies = tasks.dependencies

    # Calculate the critical path length for each task
    critical_path_length = [0] * numtasks
    for task in range(numtasks):
        if not task_dependencies[task]:
            critical_path_length[task] = tasks.loads[task]
        else:
            critical_path_length[task] = tasks.loads[task] + max(critical_path_length[dep] for dep in task_dependencies[task])

    # Sort tasks by critical path length in descending order
    sorted_tasks = list(range(numtasks))
    for current_position in range(numtasks):
        for next_position in range(current_position + 1, numtasks):
            current_task = sorted_tasks[current_position]
            next_task = sorted_tasks[next_position]
            if critical_path_length[current_task] < critical_path_length[next_task]:
                sorted_tasks[current_position], sorted_tasks[next_position] = (sorted_tasks[next_position], sorted_tasks[current_position],)

    for task in sorted_tasks:
        min_pe = loads.index(min(loads))
        mapping[task] = min_pe
        loads[min_pe] += tasks.loads[task]
    return mapping

# question 13
def work_stealing(tasks, pes, policy="round_robin"):
    """Schedule tasks with per-PE queues and work stealing.

    Tasks are initially distributed round-robin. A PE drains its own queue
    first; when it becomes idle, it steals one task from another non-empty
    queue. The returned value remains the usual task-to-PE mapping expected by
    Scheduler.

    Supported policies are ``round_robin``, ``local_round_robin``, ``random``
    and ``largest_task``. Random stealing uses a local seeded generator so
    repeated experiments are reproducible.
    """
    numtasks = tasks.num
    numpes = pes.num
    if numpes <= 0:
        raise ValueError("work stealing requires at least one PE")
    if policy not in {"round_robin", "local_round_robin", "random", "largest_task"}:
        raise ValueError("unknown work-stealing policy: " + policy)

    queues = [[] for _ in range(numpes)]
    for task in range(numtasks):
        queues[task % numpes].append(task)

    mapping = [-1] * numtasks
    next_victim = [0] * numpes
    rng = random.Random(0)
    running = []

    def choose_victim(thief):
        candidates = [pe for pe in range(numpes) if pe != thief and queues[pe]]
        if not candidates:
            return None
        if policy == "largest_task":
            return max(candidates, key=lambda pe: (tasks.loads[queues[pe][0]], -pe))
        if policy == "random":
            return rng.choice(candidates)
        if policy == "local_round_robin":
            for offset in range(1, numpes):
                victim = (thief + offset) % numpes
                if queues[victim]:
                    return victim
            return None
        for offset in range(numpes):
            victim = (next_victim[thief] + offset) % numpes
            if victim != thief and queues[victim]:
                next_victim[thief] = (victim + 1) % numpes
                return victim
        return None

    def assign(thief):
        if queues[thief]:
            task = queues[thief].pop(0)
        else:
            victim = choose_victim(thief)
            if victim is None:
                return False
            if policy == "largest_task":
                task = max(queues[victim], key=lambda item: (tasks.loads[item], -item))
                queues[victim].remove(task)
            else:
                task = queues[victim].pop(0)
        mapping[task] = thief
        heapq.heappush(running, (tasks.loads[task], thief, task))
        return True

    for pe in range(numpes):
        assign(pe)

    while running:
        finish_time = running[0][0]
        completed = []
        while running and running[0][0] == finish_time:
            _, pe, _ = heapq.heappop(running)
            completed.append(pe)
        for pe in completed:
            assign(pe)

    return mapping


def work_stealing_round_robin(tasks, pes):
    return work_stealing(tasks, pes, "round_robin")


def work_stealing_local_round_robin(tasks, pes):
    return work_stealing(tasks, pes, "local_round_robin")


def work_stealing_random(tasks, pes):
    return work_stealing(tasks, pes, "random")


def work_stealing_largest_task(tasks, pes):
    return work_stealing(tasks, pes, "largest_task")