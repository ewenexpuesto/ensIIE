from sched.inputs import Tasks, PEs
from sched.scheduler import Scheduler

task_sizes = [
	8, 4, 6, 3, 5, 7, 2, 4, 6
]

# Chaque tâche dépend des tâches indiquées par son index.
task_dependencies = [
	[],       # 0
	[],       # 1
	[0],      # 2
	[0],      # 3
	[1],      # 4
	[1, 2],   # 5
	[2, 3],   # 6
	[4, 5],   # 7
	[6, 7],   # 8
]
num_pes = 3

tasks = Tasks.from_loads(task_sizes)
tasks.dependencies = task_dependencies
pes = PEs(num_pes)

scheduler = Scheduler(tasks, pes,  "dag")
scheduler.work()
scheduler.stats()
scheduler.report()
scheduler.plot_all()