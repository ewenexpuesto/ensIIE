# https://dubrayn.github.io/PSA/project.html#9
import argparse
import test_struct_mod
# for some reason cpp_mod won't load...
import numpy as np
from mongo import mongo, username, password, host, dbname


def parse_args():
    parser = argparse.ArgumentParser(
        description="Computes the different frames of a variation of psi."
    )
    parser.add_argument(
        "input_collection",
        choices=["all", "2DHO_both", "young_both", "quantum_tunneling_both"],
        default="all",
        help="Input MongoDB collection") # could be mutliple choice
    
    parser.add_argument(
        "nb_it",
        type=int,
        nargs="?",
        default=100,
        help="Number of iterations",
    )
    parser.add_argument(
        "--scheme",
        type=str.upper,
        choices=["FTCS", "BTCS", "CTCS"],
        default="FTCS",
        help="Time stepping scheme to use.",
    )
    parser.add_argument(
        "--max-iter",
        "--btcs-max-iter",
        dest="max_iter",
        type=int,
        default=50,
        help="Maximum iterations for iterative schemes (BTCS/CTCS).",
    )
    parser.add_argument(
        "--epsilon",
        "--btcs-epsilon",
        dest="epsilon",
        type=float,
        default=1e-10,
        help="Convergence tolerance for iterative schemes (BTCS/CTCS).",
    )
    return parser.parse_args()

args = parse_args()
mongo_client = mongo(username, password, host, dbname)

input_collection_names = []

if args.input_collection == 'all':
    input_collection_names = ["2DHO_both", "young_both", "quantum_tunneling_both"]
else:
    input_collection_names = [args.input_collection]

input_pot = mongo_client.read_collection_from_mongodb("V_2DHO_padded")
if "V" not in input_pot:
    raise ValueError("Collection V_2DHO_padded must contain key V.")


for collection_name in input_collection_names:
    input_data = mongo_client.read_collection_from_mongodb(collection_name)
    if "psi_real" not in input_data or "psi_imag" not in input_data:
        raise ValueError("Collection %s must contain psi_real and psi_imag." % collection_name)

    dx = input_data['dx']
    dy = input_data['dy']
    # todo: any better ways to load the json as numpy array upfront ?
    psi_as_cmat = test_struct_mod.complex_mat()
    dt_ftcs = input_data.get('dt_ftcs', input_data.get('dt'))
    dt_btcs = input_data.get('dt_btcs', input_data.get('dt', dt_ftcs))
    dt_ctcs = input_data.get('dt_ctcs', input_data.get('dt', dt_ftcs))
    base_collection_name = collection_name.removesuffix('_both')
    scheme_suffix = args.scheme.lower()

    for i in range(args.nb_it):
        current_re = np.array(input_data['psi_real'], dtype=np.float64, order='F')
        current_im = np.array(input_data['psi_imag'], dtype=np.float64, order='F')
        psi_as_cmat.re_mat = current_re
        psi_as_cmat.im_mat = current_im
        if collection_name == '2DHO_both':
            pot_as_armamat = np.array(input_pot['V'], dtype = np.float64, order = 'F')
        else:
            pot_as_armamat = np.zeros((len(input_pot['V']), len(input_pot['V'][0])),  dtype = np.float64, order = 'F')

        if args.scheme == "FTCS":
            psi_dt = test_struct_mod.psi_FTCS(
                psi_as_cmat,
                pot_as_armamat,
                input_data['m'],
                input_data['dx'],
                input_data['dy'],
                dt_ftcs,
            )
        elif args.scheme == "BTCS":
            if not hasattr(test_struct_mod, "psi_BTCS"):
                raise RuntimeError(
                    "psi_BTCS is not exposed in test_struct_mod. Rebuild SWIG bindings first."
                )
            psi_dt = test_struct_mod.psi_BTCS(
                psi_as_cmat,
                pot_as_armamat,
                input_data['m'],
                input_data['dx'],
                input_data['dy'],
                dt_btcs,
                args.max_iter,
                args.epsilon,
            )
        else:  # CTCS
            psi_dt = test_struct_mod.psi_CTCS(
                psi_as_cmat,
                pot_as_armamat,
                input_data['m'],
                input_data['dx'],
                input_data['dy'],
                dt_ctcs,
                args.max_iter,
                args.epsilon,
            )

        input_data['riemann_norm_integral'] = np.sum((psi_dt.re_mat ** 2 + psi_dt.im_mat ** 2)*dx*dy)
        input_data['riemann_norm'] = np.sqrt(input_data['riemann_norm_integral'])
        input_data['psi_real'] = psi_dt.re_mat.tolist()
        input_data['psi_imag'] = psi_dt.im_mat.tolist()
        input_data['scheme'] = args.scheme
        input_data['max_iter'] = args.max_iter
        input_data['epsilon'] = args.epsilon

        output_collection = f"{base_collection_name}_{scheme_suffix}_{i:05}"
        mongo_client.write_collection_to_mongodb(output_collection, input_data)
        print(i)