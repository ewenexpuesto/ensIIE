import hashlib
import json

from loader import read_big_storage, read_specific_big_storage, serialize, write_big_storage


def store_matrices(metadata, psi_real, psi_imag, potential):
    psi_real_np = serialize(psi_real)
    psi_real_res = write_big_storage("matrices", "psi_real_np", metadata, psi_real_np)
    psi_imag_np = serialize(psi_imag)
    psi_imag_res = write_big_storage("matrices", "psi_imag_np", metadata, psi_imag_np)
    pot_np = serialize(potential)
    pot_np_res = write_big_storage("matrices", "pot_np", metadata, pot_np)
    # print(read_big_storage('matrices', 'pot_np')[0])
    # print(read_specific_big_storage('matrices', {"filename":'pot_np'})[0])
    # print(read_specific_big_storage('matrices', {"filename":'pot_np', "metadata.iteration":0})[0])
    # print(f"Wrote {psi_real_res}, {psi_imag_res} and {pot_np_res} to MongoDB")

def get_hash_of_data(data):
    """
    hashes the configuration to detect changes with a very high probability
    """
    dhash = hashlib.md5()
    encoded = json.dumps(data, sort_keys=True).encode()
    dhash.update(encoded)
    return dhash.hexdigest()

def get_hash_of_file(filepath):
    with open(filepath, 'r') as f:
        return get_hash_of_data(json.load(f))