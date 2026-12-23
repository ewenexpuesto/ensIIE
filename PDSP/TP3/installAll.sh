#!/bin/bash

# Directory in which all dependencies will be installed.
# You can change it if you want
WORKING_DIR="."

if [ ! -d $WORKING_DIR ]; then
    mkdir -pv $WORKING_DIR
fi

sh installOTF2.sh $WORKING_DIR
sh installOpari2.sh $WORKING_DIR
sh installEZTrace.sh $WORKING_DIR

. $WORKING_DIR/*.env
