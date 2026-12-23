from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler

task_sizes = []
num_pes = 2

tasks = Tasks.from_loads(task_sizes)
pes = PEs(num_pes)

scheduler = Scheduler(tasks, pes, "list_scheduling")
scheduler.work()
scheduler.stats()
scheduler.report()
scheduler.plot_all()