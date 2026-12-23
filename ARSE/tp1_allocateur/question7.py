import matplotlib.pyplot as plt

xs, ys = [], []
with open("data_huge.dat") as f:
    for line in f:
        parts = line.split()
        xs.append(float(parts[0]))
        ys.append(float(parts[1]))

plt.figure()
plt.title("Temps vs Taille du buffer (huge pages)")
plt.xlabel("mem_size")
plt.ylabel("time (s)")
plt.grid(True)
plt.plot(xs, ys, marker="o", markersize=1)
plt.tight_layout()
plt.savefig("question7.png")
print("Graph saved as question7.png")