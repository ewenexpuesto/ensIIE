import pprint

import gridfs.errors
from pymongo import MongoClient
import pymongo.errors
import gridfs

import consts

username, password, host, dbname = 'user0', 'pwd0', '127.0.0.1', 'db'

class mongo:
    def __init__(self, username=username, password=password, host=host, dbname=dbname):
        self.client = MongoClient('mongodb://%s:%s@%s/%s' % (username, password, host, dbname))
        self.db = self.client[dbname]

    # gridfs
    # ======

    def write_gridfs(self, collectionname, filename, metadata, serialized_data):
        try:
            fs = gridfs.GridFS(self.db, collectionname)
            
            result = fs.put(serialized_data, filename=filename, metadata=metadata)
            # ex: fs.put(bindat,  filename="a", metadata={"iteration":4, "run_id":0})

            if consts.debug:
                print(result)
            return result
        except pymongo.errors.OperationFailure as e:
            print("ERROR: %s" % (e))

    # def info_gridfs(self, collectionname, filename):

    def read_gridfs(self, collectionname, filename):
        fs = gridfs.GridFS(self.db, collectionname)
        try:
            file = fs.get_last_version(filename)
            return (file.metadata, file.read())
        except gridfs.errors.NoFile:
            return (None,None)
    
    def read_specific_gridfs(self, collectionname, identifier):
        fs = gridfs.GridFS(self.db, collectionname)
        # files = fs.find(identifier).to_list()
        # if len(files) > 1:
        #     print("warning: too many files corresponding to identifier")
        file = fs.find(identifier).sort({ "uploadDate": -1 }).limit(1).to_list()[0]
        # print(file)
        if file:
            return (file.metadata, file.read())
        else:
            return (None, None)
    

    # document
    # ========    

    def overwrite_mongo(self, collectionname, identifier, data):
        try:
            pycollection = self.db[collectionname]
            document = data

            
            if consts.debug:
                print(document)

            if len(document) == 0:
                print("No data to insert into data %s" % collectionname)
                return

            result = pycollection.replace_one(identifier, document, True)
            if consts.debug:
                print("overwrote")
                pprint.pprint(pycollection.find_one(identifier))
                pprint.pprint(result)
            return result
        except pymongo.errors.OperationFailure as e:
            print("ERROR: %s" % (e))

    def write_collection_to_mongodb(self, collectionname, data):
        try:
            pycollection = self.db[collectionname]
            document = data

            if consts.debug:
                print(document)

            if len(document) == 0:
                print("No data to insert into data %s" % collectionname)
                return

            result = pycollection.insert_one(document)
            if consts.debug:
                print(result)
            return result
            # for d in pycollection.find({"_id": {"$in": result.inserted_ids}}):
            #     print(str(d))

            # for doc_id in result.inserted_ids:
            #     pycollection.delete_one({"_id": doc_id})

            # print("after...")
            # for d in pycollection.find({"_id": {"$in": result.inserted_ids}}):
            #     print(str(d))
        except pymongo.errors.OperationFailure as e:
            print("ERROR: %s" % (e))

    def read_collection_from_mongodb(self, collectionname, identifier):
        try:
            pycollection = self.db[collectionname]
            data = pycollection.find_one(identifier)
            
            if data == None:
                print("No data found in data %s" % collectionname)
                return {}
            del data['_id']
            return data
        except pymongo.errors.OperationFailure as e:
            print("ERROR: %s" % (e))
            return {}

    def read_last_from_mongodb(self, collectionname, identifier, sort_identifier):
        try:
            pycollection = self.db[collectionname]
            data = None
            for d in pycollection.find(identifier).sort(sort_identifier).limit(1): # one element loop
                data = d
            
            if data == None:
                print("No data found in data %s" % collectionname)
                return {}
            del data['_id']
            return data
        except pymongo.errors.OperationFailure as e:
            print("ERROR: %s" % (e))
            return {}
