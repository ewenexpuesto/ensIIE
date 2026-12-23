# This script reads data from MongoDB collection, computes the Riemann norm integral
# and normalization constant A, pads the matrices with zeros on the edges,
# and writes the updated data back to MongoDB.

# import json
import pickle
import pprint

import consts
import math
import sys
import json
# from mongo import dbname, host, mongo, password, username
from loader import overwrite_storage, read_big_storage, read_from_storage, serialize, write_big_storage, write_to_storage
import numpy as np
import hashlib

from utilities import store_matrices

class preprocessor:
    def __init__(self):
        # load and patch
        self._parse_args()
        with open(self.path_to_json, 'r') as f:
            self.data = json.load(f)
        # self._read_data_from_mongodb(self.input_collection, self.run_tag)
        self.iteration0 = {
            "tag": self.data['run']['tag'],
            "metadata":{
                "iteration":0
            }
        }
        dx, dy = self._spacing()
        self.data['grid']["dx"] = dx
        self.data['grid']["dy"] = dy
        self._add_hash()
        overwrite_storage('configs', {'run.tag':self.data['run']['tag']}, self.data)
        
        self._generate_case()
        #pprint.pprint(
        
        overwrite_storage('iterations',
                          {'tag':self.data['run']['tag'],'metadata.iteration':0},
                          self.iteration0) # ^2026-04-14-
        #)


    def _parse_args(self):
        if len(sys.argv) == 1:
            self.path_to_json = 'examples/demo/default.json'
        elif len(sys.argv) != 2:
            # https://dubrayn.github.io/PSA/project.html#9
            raise ValueError("Usage: python preprocessor.py <path/to/json>")
        else:
            self.path_to_json = 'out/produce/' + sys.argv[1]
            # self.run_tag = sys.argv[2]

    def _add_hash(self):
        """
        hashes the configuration to detect changes with a very high probability
        """
        dhash = hashlib.md5()
        encoded = json.dumps(self.data, sort_keys=True).encode()
        dhash.update(encoded)
        self.iteration0['configuration_hash'] = dhash.hexdigest()

    def compute_local_pot(self, x, y):
        ptype = self.data["wave"]["type"]
        if ptype == "2dho":
            return (x * x + y * y) / 9.0
        return 0.0

    def _generate_case(self):
        # Initialize MongoDB client for writing generated data

        x_min = self.data['grid']["x_min"]
        x_max = self.data['grid']["x_max"]
        n_x = self.data['grid']["n_x"]
        y_min = self.data['grid']["y_min"]
        y_max = self.data['grid']["y_max"]
        n_y = self.data['grid']["n_y"]

        x_0 = self.data["wave"]["parameters"]["x0"]
        y_0 = self.data["wave"]["parameters"]["y0"]
        omega = self.data["wave"]["parameters"]["omega"]
        A = self.data["wave"]["parameters"]["A"]
        k_x = self.data["wave"]["parameters"]["kx"]
        k_y = self.data["wave"]["parameters"]["ky"]
        
        x_step = (x_max - x_min) / (n_x - 1)
        y_step = (y_max - y_min) / (n_y - 1)
        x_values = [x_min + i * x_step for i in range(n_x)]
        y_values = [y_min + i * y_step for i in range(n_y)]

        self.psi_real = []
        self.psi_imag = []
        self.potential = []
        path_to_potential = self.data["wave"]["path_to_pot_pickle_dump"]
        was_potential_definied = path_to_potential != ""
        if was_potential_definied:
            with open(path_to_potential, "rb") as f:
                self.potential = pickle.load(f)
                # pprint.pprint(self.potential)

        for y in y_values:
            real_row = []
            imag_row = []
            potential_row = []

            for x in x_values:
                gaussian = math.exp(-(((x - x_0) ** 2 + (y - y_0) ** 2) / (omega ** 2)))
                phase = k_x * x + k_y * y

                real_row.append(A * gaussian * math.cos(phase))
                imag_row.append(A * gaussian * math.sin(phase))
                if not was_potential_definied:
                    potential_row.append(self.compute_local_pot(x, y))

            self.psi_real.append(real_row)
            self.psi_imag.append(imag_row)
            if not was_potential_definied:
                self.potential.append(potential_row)
        # options: the user dumps the python list or he converts to a numpy array and dump it...
        # for QoL: only dump a python list

        self._normalize_psi() # normalizes psi and register previous norm (!= 1.0)
        self._normalize_psi() # normalizes psi and register previous norm (~= 1.0)
        self._pad_data()

        metadata = {"iteration":0, "run_tag":self.data["run"]["tag"], "configuration_hash":self.iteration0['configuration_hash']}

        store_matrices(metadata, self.psi_real, self.psi_imag, self.potential)

        # print(read_big_storage("matrices", "pot_np"))

    # Fonction pour calculer les espacements dx et dy à partir des données

    def _spacing(self):
        if ("x_min" in self.data['grid'] and
            "x_max" in self.data['grid'] and
            "n_x" in self.data['grid'] and
            "y_min" in self.data['grid'] and
            "y_max" in self.data['grid'] and
            "n_y" in self.data['grid']):
            nx = int(self.data['grid']["n_x"])
            ny = int(self.data['grid']["n_y"])
            if nx > 1 and ny > 1:
                dx = (float(self.data['grid']["x_max"]) - float(self.data['grid']["x_min"])) / (nx - 1)
                dy = (float(self.data['grid']["y_max"]) - float(self.data['grid']["y_min"])) / (ny - 1)
                return dx, dy

        return 1.0, 1.0

    # Fonction de normalisation

    def _normalize_psi(self):

        rows = self.data['grid']['n_x']
        cols = self.data['grid']['n_y']
        dx, dy = self._spacing()

        integral = 0.0
        for i in range(rows):
            for j in range(cols):
                re = self.psi_real[i][j]
                im = self.psi_imag[i][j]
                integral += (re * re + im * im) * dx * dy

        norm = math.sqrt(integral)

        for i in range(rows):
            for j in range(cols):
                self.psi_real[i][j] /= norm
                self.psi_imag[i][j] /= norm

        self.iteration0['metadata']['riemann_norm_integral'] = integral
        self.iteration0['metadata']['riemann_norm'] = norm
        self.iteration0['metadata']["A"] = 1.0 / norm

    # Fonctions de padding

    def _pad_matrix(matrix):
        cols = len(matrix[0])
        padded = [[0.0] * (cols + 2)]
        for row in matrix:
            padded.append([0.0] + row + [0.0])
        padded.append([0.0] * (cols + 2))
        return padded


    def _pad_data(self):
        dx, dy = self._spacing()

        self.psi_real = preprocessor._pad_matrix(self.psi_real)
        self.psi_imag = preprocessor._pad_matrix(self.psi_imag)
        self.potential = preprocessor._pad_matrix(self.potential)

        self.data['grid']["n_x"] = int(self.data['grid']["n_x"]) + 2
        self.data['grid']["n_y"] = int(self.data['grid']["n_y"]) + 2

        self.data['grid']["x_min"] = float(self.data['grid']["x_min"]) - dx
        self.data['grid']["x_max"] = float(self.data['grid']["x_max"]) + dx

        self.data['grid']["y_min"] = float(self.data['grid']["y_min"]) - dy
        self.data['grid']["y_max"] = float(self.data['grid']["y_max"]) + dy

        self.data['grid']["zero_edge_padding"] = True

# Main

# Argument parsing
if __name__ == '__main__':
    preprocessor()



# Changed: Write to MongoDB with derived collection name (add _padded suffix)
# mongo_client = mongo(username, password, host, dbname)
# output_collection = f"{input_collection}_padded"
# mongo_client.write_collection_to_mongodb(output_collection, data)
# print(f"Wrote {output_collection} to MongoDB")
