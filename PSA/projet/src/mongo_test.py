"""
Mongo trial
"""

# Imports
import pymongo
import datetime
import gridfs
import bson
import pickle
import numpy as np

# Loading db
client = pymongo.MongoClient()
db = client['test-database']

# db part
collection = db['test-collection']

# Some data to store and retrieve
post = {"author": "Mike",
        "text": "My first blog post!",
        "tags": ["mongodb", "python", "pymongo"],
        "date": datetime.datetime.utcnow()}

if collection.count_documents(filter={}) < 1:
        post_id = collection.insert_one(post).inserted_id
        print(post_id)
for i in collection.find():
        print(i)

# file storage part
# fs = gridfs.GridFSBucket(db, "matrices")
fs = gridfs.GridFS(db, "matrices")
# Some large data to store and retrieve

if len(fs.list()) < 2:
	bindat = bson.binary.Binary(
			pickle.dumps(
						np.array([	[1,0,0],
												[0,1,0],
												[0,1,0]],
							dtype = np.float64, order = 'F'), protocol = 2))
	print("put", fs.put(bindat, filename="a", metadata={"iteration":4, "run_id":0}))
print(fs.list())
print(dir(fs.find_one()))
file = fs.find_one()
print(file.read())
print(file.filename)
file = fs.get_last_version("a")
print(file.metadata)
print(file.filename)
print(file.read())
for f in fs.find({"filename": "a", "metadata":{"iteration":4}}):
	print("selection", f.filename)
	print("selection", f.metadata)
	print("selection", f.read())
for f in fs.find({}):
	print(f)

