# https://dubrayn.github.io/PSA/project.html#9
import argparse
import pprint
from typing import Any
import test_struct_mod
# for some reason cpp_mod won't load...
import numpy as np
from loader import deserialize, write_to_storage
from mongo import mongo, username, password, host, dbname
from utilities import get_hash_of_data, store_matrices

# todo parametrize script
class solver:
    args: Any
    mongo_client: Any
    hash: str
    input_conf: Any

    def __init__(self):        
        self.args = self._parse_args()
        self.mongo_client = mongo(username, password, host, dbname)
        self._load_conf()
        self._load_matrices()

    def _parse_args(self):
        parser = argparse.ArgumentParser(
            description="Computes the different frames of a variation of psi."
        )
        parser.add_argument(
            "run_tag",
            nargs="?",
            default="default",
            help="Run tag") # could be mutliple choice
        
        return parser.parse_args()

    def _load_matrices(self):
        # todo: detect when the preprocessor was nt run
        metadata, spsi_real_np = self.mongo_client.read_specific_gridfs(
            "matrices",
            {"filename":"psi_real_np", "metadata.configuration_hash":self.conf_hash})
        if (metadata == None):
            print("Matrices could not be found, did you run preprocessor ?")
            exit(-1)
        self.start_iteration = metadata['iteration']
        self.psi_real_np = deserialize(spsi_real_np)
        # ! assumption: if psi_real_np had the time to be stored then subsequent matrix have been stored
        # safe because all it0 matrixes are checked and it+1 matrixes may fall back to it matrix

        metadata, spsi_imag_np = self.mongo_client.read_specific_gridfs(
            "matrices",
            {"filename":"psi_imag_np", "metadata.configuration_hash":self.conf_hash, "metadata.iteration": self.start_iteration})
        if (metadata == None):
            print("Matrices could not be found, did you run preprocessor ?")
            exit(-1)

        self.psi_imag_np = deserialize(spsi_imag_np)

        metadata, spot_np = self.mongo_client.read_specific_gridfs(
            "matrices",
            {"filename":"pot_np", "metadata.configuration_hash":self.conf_hash, "metadata.iteration": self.start_iteration})
        if (metadata == None):
            print("Matrices could not be found, did you run preprocessor ?")
            exit(-1)
        self.pot_np      = deserialize(spot_np)


    def _load_conf(self):
        # if "V" not in input_pot:
        #     raise ValueError("Collection V_2DHO_padded must contain key V.")

        # print(self.args.run_tag)
        self.input_conf = self.mongo_client.read_collection_from_mongodb("configs", {"run.tag": self.args.run_tag})
        # todo: detect when config changes
        # print(self.input_conf)
        self.conf_hash = get_hash_of_data(self.input_conf)
        # print('input_conf')
        # pprint.pprint(self.input_conf)
        # print(self.conf_hash)

        self.input_it = self.mongo_client.read_last_from_mongodb("iterations", {"tag": self.args.run_tag}, {"metadata.iteration":-1})

    def compute(self):
        # if "psi_real" not in input_data or "psi_imag" not in input_data:
        #     raise ValueError("Collection %s must contain psi_real and psi_imag." % collection_name)

        dx = self.input_conf['grid']['dx']
        dy = self.input_conf['grid']['dy']
        # todo: any better ways to load the json as numpy array upfront ?
        psi_as_cmat = test_struct_mod.complex_mat()
        psi_as_cmat.re_mat = self.psi_real_np
        psi_as_cmat.im_mat = self.psi_imag_np
        for i in range(self.start_iteration, self.input_conf['run']['nb_it']):
            # todo: parametrize nb_iteration within C++ code
            match self.input_conf["time"]["scheme"]:
                case "FTCS":
                    psi_dt = test_struct_mod.psi_FTCS(psi_as_cmat,
                                                self.pot_np, self.input_conf['constants']['m'],
                                                dx, dy, self.input_conf['time']['dt_ftcs'])
                    # break - no breaks in python...
                case "BTCS":
                    psi_dt = test_struct_mod.psi_BTCS(psi_as_cmat,
                                                self.pot_np, self.input_conf['constants']['m'],
                                                dx, dy, self.input_conf['time']['dt_btcs'], 500, 1e-5)
                case "CTCS":
                    psi_dt = test_struct_mod.psi_CTCS(psi_as_cmat,
                                                self.pot_np, self.input_conf['constants']['m'],
                                                dx, dy, self.input_conf['time']['dt_ctcs'], 50, 1e-3)
                case _:
                    print("No time scheme provided")
                    exit(-1)
                    # break - no breaks in python...
            self.input_it['metadata']['iteration'] = i+1
            self.input_it['metadata']['riemann_norm_integral'] = np.sum((psi_dt.re_mat ** 2 + psi_dt.im_mat ** 2)*dx*dy)
            self.input_it['metadata']['riemann_norm'] = np.sqrt(self.input_it['metadata']['riemann_norm_integral'])

            metadata = {
                "iteration":self.input_it['metadata']['iteration'],
                "run_tag":self.input_conf["run"]["tag"],
                "configuration_hash":self.input_it['configuration_hash']
            }
            store_matrices(metadata, psi_dt.re_mat, psi_dt.im_mat, self.pot_np)
            if '_id' in self.input_it: # why does the id spawns again ? it was removed !!! whatever
                del self.input_it['_id']
            write_to_storage('iterations',
                          self.input_it) # ^2026-04-14-
            # input_conf['psi_real'] = psi_dt.re_mat.tolist()
            # input_conf['psi_imag'] = psi_dt.im_mat.tolist()

            # output_collection = collection_name.replace('iterations', f'{i:05}')
            # self.mongo_client.write_collection_to_mongodb('iterations', self.input_conf)
            print(f"{i:>02} /",  self.input_conf['run']['nb_it'])
            psi_as_cmat = psi_dt 

        # print(self.input_data)

if __name__ == '__main__':
    solver().compute()