import matplotlib.pyplot as plt

# Temps écoulé mesuré avec perf stat, en secondes.
threads = [2, 4, 8]
times = {
    "pi": [0.041091377, 0.035968855, 0.015156626],
    "pi1": [0.040783529, 0.021836553, 0.026517899],
    "pi2": [0.867733849, 2.612493999, 3.987594142],
    "pi3": [1.750049346, 3.430466947, 5.230359665],
}

# Trace une courbe par exécutable pour comparer leur temps selon le nombre de threads.
for program, values in times.items():
    plt.plot(threads, values, marker="o", label=program)

plt.xlabel("Nombre de threads")
plt.ylabel("Temps écoulé (secondes)")
plt.title("Temps d'exécution selon le nombre de threads")
plt.yscale("log", base=10)
plt.xticks(threads)
plt.grid(True, linestyle="--", alpha=0.5)
plt.legend(title="Exécutable")
plt.tight_layout()
plt.savefig("temps_execution.png", dpi=150)
plt.show()
