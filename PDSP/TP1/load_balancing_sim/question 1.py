from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler

task_sizes = [6, 12, 8, 15, 4, 9, 11]
num_pes = 4

tasks = Tasks.from_loads(task_sizes)
pes = PEs(num_pes)

scheduler = Scheduler(tasks, pes, "roundrobin")
scheduler.work()
scheduler.stats()
scheduler.report()
scheduler.plot_all()