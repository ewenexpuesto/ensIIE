# Converts the MongoDB simulation output into VTK format for visualization in Paraview.
import os
import sys

import numpy as np
from pyevtk.hl import gridToVTK
from loader import deserialize
from mongo import dbname, host, mongo, password, username

if len(sys.argv) == 1:
    run_tag = "default"
else:
    run_tag = sys.argv[1]

mongo_client = mongo(username, password, host, dbname)

input_conf = mongo_client.read_collection_from_mongodb("configs", {"run.tag": run_tag})
if not input_conf:
    sys.exit(0)

nb_it = input_conf.get('run', {}).get('nb_it', 30)
norms_csv_txt = 'it, norm, expected, delta_to_one, delta_to_previous\n'
previous = 1.0

for i in range(nb_it):
    input_it = mongo_client.read_collection_from_mongodb("iterations", {"tag": run_tag, "metadata.iteration": i})
    if not input_it:
        break

    nx = input_conf['grid']["n_x"] + 2
    ny = input_conf['grid']["n_y"] + 2

    x = np.linspace(input_conf['grid']["x_min"]-input_conf['grid']['dx'],
                    input_conf['grid']["x_max"]+input_conf['grid']['dx'],
                    nx, dtype=np.float64)
    y = np.linspace(input_conf['grid']["y_min"]-input_conf['grid']['dy'],
                    input_conf['grid']["y_max"]+input_conf['grid']['dy'],
                    ny, dtype=np.float64)
    z = np.array([0.0], dtype=np.float64)

    _, spsi_real = mongo_client.read_specific_gridfs(
            "matrices",
            {
                "filename":"psi_real_np",
                "metadata.configuration_hash":input_it['configuration_hash'],
                "metadata.iteration": i})
    psi_real = deserialize(spsi_real)
    _, spsi_imag = mongo_client.read_specific_gridfs(
        "matrices",
        {
            "filename":"psi_imag_np",
            "metadata.configuration_hash":input_it['configuration_hash'],
            "metadata.iteration": i})
    psi_imag = deserialize(spsi_imag)
    _, spot = mongo_client.read_specific_gridfs(
        "matrices",
        {
            "filename":"pot_np",
            "metadata.configuration_hash":input_it['configuration_hash'],
            "metadata.iteration": i})
    pot = deserialize(spot)
    modulus = np.sqrt(psi_real * psi_real + psi_imag * psi_imag)

    output_base = os.path.join("./out/produce", run_tag+f"-{i:>04}")
    os.makedirs('./out/produce', exist_ok=True)
    gridToVTK(output_base, x, y, z, pointData={
        "pot":pot.reshape((nx,ny,1), order="C"),
        "psi_real":psi_real.reshape((nx,ny,1), order="C"),
        "psi_imag":psi_real.reshape((nx,ny,1), order="C"),
        "modulus": modulus.reshape((nx, ny, 1), order="C")})
    print(f"{output_base}.vtr generated")
    norms_csv_txt += f"{i}, {input_it['metadata']['riemann_norm']}, 1.00000, {input_it['metadata']['riemann_norm']-1.0}, {input_it['metadata']['riemann_norm']-previous}\n"
    previous = input_it['metadata']['riemann_norm']

with open(f'{output_base}.csv', "w") as f:
    f.write(norms_csv_txt)
print(f"{output_base}.csv generated")