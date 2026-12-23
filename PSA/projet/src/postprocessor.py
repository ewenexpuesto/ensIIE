# Converts the MongoDB simulation output into VTK format for visualization in Paraview.
# How to use: python src/postprocessor.py <all|collection> [nb_it]
# - all: process all collection patterns (2dho, young, quantum_tunneling)
# - collection: process a specific collection pattern (e.g. 2dho)
# - nb_it: number of iterations to process (default: 100)

# import json
import os
import sys

import numpy as np
from pyevtk.hl import gridToVTK
from mongo import dbname, host, mongo, password, username

if len(sys.argv) < 2 or len(sys.argv) > 3:
    raise ValueError("Usage: python postprocessor.py <all|collection> [nb_it]")

input_arg = sys.argv[1]
nb_it = int(sys.argv[2]) if len(sys.argv) == 3 else 100

if input_arg == "all":
    patterns = [
        "2dho",
        "young",
        "quantum_tunneling",
    ]
else:
    patterns = [input_arg]

mongo_client = mongo(username, password, host, dbname)

norms_csv_txt='it, norm, expected, delta\n'
for pattern in patterns:
    for i in range(nb_it):
        collection_name = f"{pattern}_{i:04}"
        data = mongo_client.read_collection_from_mongodb(collection_name)
        if not data:
            continue

        # with open(json_path, "r", encoding="utf-8") as file:
        #     data = json.load(file)

        nx = data["n_x"]
        ny = data["n_y"]

        x = np.linspace(data["x_min"], data["x_max"], nx, dtype=np.float64)
        y = np.linspace(data["y_min"], data["y_max"], ny, dtype=np.float64)
        z = np.array([0.0], dtype=np.float64)

        psi_real = np.array(data["psi_real"], dtype=np.float64)
        psi_imag = np.array(data["psi_imag"], dtype=np.float64)
        modulus = np.sqrt(psi_real * psi_real + psi_imag * psi_imag)

        # output_base = os.path.splitext(json_path)[0]
        output_base = os.path.join("./out/produce", collection_name)
        gridToVTK(output_base, x, y, z, pointData={"N": modulus.reshape((nx, ny, 1), order="C")})
        print(f"{output_base}.vtr generated")
        norms_csv_txt += f"{i}, {data['riemann_norm']}, 1.00000, {data['riemann_norm']-1.0}\n"

    outname=pattern.replace("****.json", "norms.csv")
    with open(f'out/produce/{outname}', "w") as f:
        f.write(norms_csv_txt)
    print(f"{outname} generated")