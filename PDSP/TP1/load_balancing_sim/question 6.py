from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler

small_tasks = [6, 12, 8, 15, 4, 9, 11]
small_pes = 4

large_tasks = [18, 25, 30, 12, 22, 35, 28, 40, 10, 16,
               14, 19, 27, 32, 9, 21, 23, 29, 11, 17,
               26, 13, 24, 31, 7, 15, 20, 34, 8, 18]
large_pes = 6

scenarios = [
    ("small", small_tasks, small_pes),
    ("large", large_tasks, large_pes),
]

for name, task_sizes, num_pes in scenarios:
    print(f"\n=== Scenario: {name} ({len(task_sizes)} tasks, {num_pes} PEs) ===")

    tasks = Tasks.from_loads(task_sizes)
    pes = PEs(num_pes)

    for algorithm in ["roundrobin", "greedy", "lpt"]:
        print(f"\n--- Algorithm: {algorithm} ---")
        scheduler = Scheduler(tasks, pes, algorithm)
        scheduler.work()
        scheduler.stats()
        scheduler.report()
        scheduler.plot_all()