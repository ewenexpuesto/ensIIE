#!/usr/bin/env bash
sudo systemctl start mongod

mongosh --eval '
db = db.getSiblingDB("db");
db.dropDatabase();
'
