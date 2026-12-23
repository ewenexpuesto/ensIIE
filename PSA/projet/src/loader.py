import mongo
import bson
import pickle
import numpy as np

_db_connector = mongo.mongo()

def read_from_storage(collection, identifier):
    """
    dir, filename
    """
    return _db_connector.read_collection_from_mongodb(collection, identifier)

def write_to_storage(collection, data):
    return _db_connector.write_collection_to_mongodb(collection, data)

def overwrite_storage(collection, identifier, data):
    return _db_connector.overwrite_mongo(collection, identifier, data)

# gridfs part

def serialize(data):
    return bson.binary.Binary(
			pickle.dumps(np.array(data, dtype = np.float64, order = 'F')))

def deserialize(sdata):
    return pickle.loads(sdata)

def write_big_storage(collectionname, filename, metadata, serialized_data):
    return _db_connector.write_gridfs(collectionname, filename, metadata, serialized_data)

def read_big_storage(collectionname, filename):
    return _db_connector.read_gridfs(collectionname, filename)

def read_specific_big_storage(collectionname, identifier):
    return _db_connector.read_specific_gridfs(collectionname, identifier)