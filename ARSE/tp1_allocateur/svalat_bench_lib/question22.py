import matplotlib.pyplot as plt

xs, ys = [], []
with open("data_hp_malloc.dat") as f:
    for line in f:
        parts = line.split()
        xs.append(float(parts[0]))
        ys.append(float(parts[1]))

plt.figure()
plt.title("Temps vs Taille du buffer (hp_malloc)")
plt.xlabel("mem_size")
plt.ylabel("time (s)")
plt.grid(True)
plt.plot(xs, ys, marker="o", markersize=1)
plt.tight_layout()
plt.savefig("question22.png")