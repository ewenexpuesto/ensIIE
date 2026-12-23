# This script reads data from MongoDB collection, computes the Riemann norm integral
# and normalization constant A, pads the matrices with zeros on the edges,
# and writes the updated data back to MongoDB.

# import json
import math
import sys
import json
from mongo import dbname, host, mongo, password, username

# todo: add optionnal argument to switch between mongodb or files

def read_data_from_mongodb(collection_name, identifier):
    mongo_client = mongo(username, password, host, dbname)
    data = mongo_client.read_collection_from_mongodb(collection_name, identifier)

    if "psi_real" in data and "psi_imag" not in data:
        raise ValueError("psi_real requires psi_imag.")
    if "psi_imag" in data and "psi_real" not in data:
        raise ValueError("psi_imag requires psi_real.")
    if "psi_real" not in data and "V" not in data:
        raise ValueError("MongoDB collection must contain psi fields or V.")

    return data

def read_data_from_file(path):
    with open(path, "r", encoding="utf-8") as file:
        data = json.load(file)
    
    if "psi_real" in data and "psi_imag" not in data:
        raise ValueError("psi_real requires psi_imag.")
    if "psi_imag" in data and "psi_real" not in data:
        raise ValueError("psi_imag requires psi_real.")
    if "psi_real" not in data and "V" not in data:
        raise ValueError("MongoDB collection must contain psi fields or V.")

    return data


# Fonction pour calculer les espacements dx et dy à partir des données

def spacing(data):
    if "x" in data and "y" in data and len(data["x"]) > 1 and len(data["y"]) > 1:
        return data["x"][1] - data["x"][0], data["y"][1] - data["y"][0]

    if ("x_min" in data and "x_max" in data and "n_x" in data and "y_min" in data and "y_max" in data and "n_y" in data):
        nx = int(data["n_x"])
        ny = int(data["n_y"])
        if nx > 1 and ny > 1:
            dx = (float(data["x_max"]) - float(data["x_min"])) / (nx - 1)
            dy = (float(data["y_max"]) - float(data["y_min"])) / (ny - 1)
            return dx, dy

    return 1.0, 1.0

# Fonction de normalisation

def normalize_data(data):
    psi_real = data["psi_real"]
    psi_imag = data["psi_imag"]

    rows = len(psi_real)
    cols = len(psi_real[0])

    dx, dy = spacing(data)
    data["dx"] = dx
    data["dy"] = dy

    integral = 0.0
    for i in range(rows):
        for j in range(cols):
            re = psi_real[i][j]
            im = psi_imag[i][j]
            integral += (re * re + im * im) * dx * dy

    norm = math.sqrt(integral)

    for i in range(rows):
        for j in range(cols):
            psi_real[i][j] /= norm
            psi_imag[i][j] /= norm

    data["riemann_norm_integral"] = integral
    data["riemann_norm"] = norm
    data["A"] = 1.0 / norm


# Fonctions de padding

def pad_matrix(matrix):
    cols = len(matrix[0])
    padded = [[0.0] * (cols + 2)]
    for row in matrix:
        padded.append([0.0] + row + [0.0])
    padded.append([0.0] * (cols + 2))
    return padded


def pad_data(data):
    dx, dy = spacing(data)

    if "psi_real" in data:
        data["psi_real"] = pad_matrix(data["psi_real"])
    if "psi_imag" in data:
        data["psi_imag"] = pad_matrix(data["psi_imag"])
    if "V" in data:
        data["V"] = pad_matrix(data["V"])

    if "n_x" in data:
        data["n_x"] = int(data["n_x"]) + 2
    if "n_y" in data:
        data["n_y"] = int(data["n_y"]) + 2

    if "x_min" in data and "x_max" in data:
        data["x_min"] = float(data["x_min"]) - dx
        data["x_max"] = float(data["x_max"]) + dx

    if "y_min" in data and "y_max" in data:
        data["y_min"] = float(data["y_min"]) - dy
        data["y_max"] = float(data["y_max"]) + dy

    data["zero_edge_padding"] = True


if len(sys.argv) != 2:
    raise ValueError("Usage: python preprocessor.py <input_collection>")

input_collection = sys.argv[1]
data = read_data_from_mongodb(input_collection)

pad_data(data)

if "psi_real" in data:
    normalize_data(data)

# Write preprocessed data to derived collections.
# Solver expects psi collections to use the _both suffix.
mongo_client = mongo(username, password, host, dbname)
if "psi_real" in data:
    output_collection = f"{input_collection}_both"
else:
    output_collection = f"{input_collection}_padded"
mongo_client.write_collection_to_mongodb(output_collection, data)
print(f"Wrote {output_collection} to MongoDB")
