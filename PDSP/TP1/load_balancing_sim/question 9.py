from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler

task_sizes = [5, 5, 4, 4, 3, 3, 3]
num_pes = 3

tasks = Tasks.from_loads(task_sizes)
pes = PEs(num_pes)

scheduler = Scheduler(tasks, pes, "lpt")
scheduler.work()
scheduler.stats()
scheduler.report()
scheduler.plot_all()