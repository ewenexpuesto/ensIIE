from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler
import sched.algorithms as alg

task_sizes = [6, 12, 8, 15, 4, 9, 11]
num_pes = 4
limits = [20, 25, 30, 15]
alg.limits = limits

tasks = Tasks.from_loads(task_sizes)
pes = PEs(num_pes)

scheduler = Scheduler(tasks, pes, "lpt_with_limits")
scheduler.work()
scheduler.stats()
scheduler.report()
scheduler.plot_all()