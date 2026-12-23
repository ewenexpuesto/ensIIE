# Example generator for psi and potential data.
# Writes generated data to MongoDB collections instead of JSON files.
# How to use: python src/generate_example_phi0_and_V.py <case>
# Cases:
# - 2dho
# - young
# - quantum_tunneling

# import json
from json import dump
import math
import os
import sys

import numpy as np
import pickle
import argparse
import consts
from loader import overwrite_storage, read_from_storage, write_to_storage
import pprint

def choose_case(case_name, tag, scheme, nb_it):
    base = {
        "constants":{
            "h_bar": 1.0,
            "m": 1.0
        },
        "grid":{
            "x_min": -10.0,
            "x_max": 10.0,
            "n_x": 101,
            "y_min": -10.0,
            "y_max": 10.0,
            "n_y": 101
        },
        "time":{
            "scheme": scheme, # FTCS, BTCS, CTCS
            # "t_max": 10.0,
            "dt_ftcs": 0.02 / 800.0,
            "dt_btcs": 0.02 / 40.0,
            "dt_ctcs": 0.02 / 4.0
        },
        "run": {
            "tag":tag,
            "nb_it": nb_it # 300,000 - todo: have t_max instead of nb_it in the user data, and compute nb_it
        },
        "query": [
          "all"],
        "existing_data": { # ignored if mode == default
            "psi_real_mongo_id": "",
            "psi_imag_mongo_id": ""
        }
    }

    if case_name == "2dho":
        return {
            **base,
            "wave":{
                "type":"2dho",
                # implicit potential to be generated
                "path_to_pot_pickle_dump": "", # dump of python list of list of floats representing matrix of local potentials
                "parameters":{
                    "n":"0", # forced to 0 anyway
                    "x0": 0.0,
                    "y0": 0.0,
                    "omega": 2.06,
                    "A": 1.0 / (2.0 * math.pi),
                    "kx": 0.0,
                    "ky": 0.0
                }
            }
        }
    """
    "potential_type": "harmonic",
    "psi_output": "psi0_2DHO.json",
    "v_output": "V_2DHO.json",
    """

    if case_name == "young":
        l = []
        for i in range(101):
            l2 = []
            for j in range(101):
                a = 0.0
                if i == 50 and (abs(j-50) > 10 or abs(j-50) < 10):
                    a = 100.0
                l2.append(a)
            l.append(l2)
        with open('examples/demo/pot_young.json', 'wb') as f:
            pickle.dump(l, f)
        return {
            **base,
            "wave":{
                "type":"young",
                "path_to_pot_pickle_dump": "examples/demo/pot_young.json", # dump of python list of list of floats representing matrix of local potentials
                "parameters":{
                    "n":"0", # forced to 0 anyway
                    "x0": 0.0,
                    "y0": -5.0,
                    "omega": 2.0,
                    "A": 1.0 / (2.0 * math.pi),
                    "kx": 0.0,
                    "ky": 5.0
                },
            }
        }
    """
    "potential_type": "none",
    "psi_output": "young.json",
    "v_output": "V_young.json",
    """

    if case_name == "quantum_tunneling":
        return {
            **base,
            "wave":{
                "type":"quantum",
                "path_to_pot_pickle_dump": "", # dump of python list of list of floats representing matrix of local potentials
                "parameters":{
                    "n":"0", # forced to 0 anyway
                    "x0": 0.0,
                    "y0": -5.0,
                    "omega": 2.0,
                    "A": 1.0 / (2.0 * math.pi),
                    "kx": 0.0,
                    "ky": 2.0},
            }
        }
    """
    "potential_type": "none",
    "psi_output": "quantum_tunneling.json",
    "v_output": "V_quantum_tunneling.json",
    """

    if case_name == "other":
        return {
            **base,
            "wave":{
                "type":"other",
                "path_to_pot_pickle_dump": "", # dump of python list of list of floats representing matrix of local potentials
                "parameters":{
                    "n":"1",
                    # rest is ignored
                    "x0": 0.0,
                    "y0": -5.0,
                    "omega": 2.0,
                    "A": 1.0 / (2.0 * math.pi),
                    "kx": 0.0,
                    "ky": 2.0},
            }
        }

    raise ValueError("Unknown case. Choose one of: 2dho, young, quantum_tunneling, other")

parser = argparse.ArgumentParser(
    description="Simulates a user input or provides a specific template for the user to fill."
)
parser.add_argument(
    "template",
    nargs="?",
    choices=["2dho","young","quantum_tunneling","other"],
    default="young",
    help="Template to customise") # could be mutliple choice

parser.add_argument(
    "scheme",
    nargs="?",
    choices=["FTCS", "BTCS", "CTCS"],
    default="FTCS",
    help="scheme") # could be mutliple choice


parser.add_argument(
    "output",
    nargs="?",
    default="default",
    help="base output name") # could be mutliple choice

parser.add_argument(
    "--nb-it",
    type=int,
    default=30,
    help="number of iterations stored in run.nb_it")

# generate_case(sys.argv[1])
parsed = parser.parse_args()
obj = choose_case(parsed.template, parsed.output, parsed.scheme, parsed.nb_it)
# print(parsed)
# print(
# overwrite_storage("templates", {"run.tag":"default"}, choose_case(parsed.template))
# with open(f'examples/demo/{parsed.output}.json', 'w') as f:
if not os.path.exists('out'):
    os.mkdir('out')
if not os.path.exists('out/produce'):
    os.mkdir('out/produce')
with open(f'out/produce/{parsed.output}.json', 'w') as f:
    dump(obj, f)

if consts.debug:
    # print()
    # pprint.pprint(read_from_storage("templates", {"run.tag":"default"}))
    # pprint.pprint(read_from_storage("templates", {"run_tag":"default"}))
    pprint.pprint(obj)