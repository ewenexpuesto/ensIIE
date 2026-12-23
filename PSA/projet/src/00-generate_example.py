import argparse
import math

import numpy as np
import pickle
import sys
import argparse
import consts
from loader import overwrite_storage, read_from_storage, write_to_storage
import pprint

def choose_case(case_name):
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
            "t_max": 10.0,
            "dt_ftcs": 0.02 / 800.0,
            "dt_btcs": 0.02 / 40.0,
            "dt_ctcs": 0.02 / 4.0
        },
        "run": {
            "tag":"default",
            "nb_it": 30 # 300,000
        },
        "query": [
          "all"]
    }

    if case_name == "2dho":
        return {
            **base,
            "x0": 0.0,
            "y0": 0.0,
            "omega": 2.06,
            "A": 1.0 / (2.0 * math.pi),
            "kx": 0.0,
            "ky": 0.0,
            "potential_type": "harmonic",
            "psi_collection": "2DHO",
            "v_collection": "V_2DHO",
        }

    if case_name == "young":
        return {
            **base,
            "x0": 0.0,
            "y0": -5.0,
            "omega": 2.0,
            "A": 1.0 / (2.0 * math.pi),
            "kx": 0.0,
            "ky": 5.0,
            "potential_type": "none",
            "psi_collection": "young",
            "v_collection": "V_young",
        }

    if case_name == "quantum_tunneling":
        return {
            **base,
            "x0": 0.0,
            "y0": -5.0,
            "omega": 2.0,
            "A": 1.0 / (2.0 * math.pi),
            "kx": 0.0,
            "ky": 2.0,
            "potential_type": "none",
            "psi_collection": "quantum_tunneling",
            "v_collection": "V_quantum_tunneling",
        }

    raise ValueError("Unknown case. Choose one of: 2dho, young, quantum_tunneling")

if len(sys.argv) < 1:
    raise ValueError("Usage: python src/generate_example.py [2dho|young|quantum_tunneling|other]")
elif len(sys.argv) > 2:
    raise ValueError("Usage: python src/generate_example.py [2dho|young|quantum_tunneling|other]")


parser = argparse.ArgumentParser(
    description="Generate initial wavefunction and potential datasets in MongoDB."
)
parser.add_argument(
    "template",
    nargs="?",
    choices=["2dho","young","quantum_tunneling","other"],
    default="young",
    help="Template to customise") # could be mutliple choice

# generate_case(sys.argv[1])
parsed = parser.parse_args()
# print(parsed)
# print(
overwrite_storage("templates", {"run.tag":"default"}, choose_case(parsed.template))
if consts.debug:
    # print()
    pprint.pprint(read_from_storage("templates", {"run.tag":"default"}))
    # pprint.pprint(read_from_storage("templates", {"run_tag":"default"}))
