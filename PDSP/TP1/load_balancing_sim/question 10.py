from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler

task_sizes = [5, 5, 4, 4, 3, 3, 3]
num_pes = 3

tasks = Tasks.from_loads(task_sizes)
pes = PEs(num_pes)

# l'argument speed est défini à l'intérieur de la fonction list_scheduler_for_uniform_resources
scheduler = Scheduler(tasks, pes,  "list_scheduler_for_uniform_resources")
scheduler.work()
scheduler.stats()
scheduler.report()
scheduler.plot_all()