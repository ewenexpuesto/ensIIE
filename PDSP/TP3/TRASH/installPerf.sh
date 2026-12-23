#!/bin/bash

if [ $# -ne 1 ]; then
    echo "usage: ./installPerf.sh working_dir"
    exit 1
elif [ ! -d $1 -o ! -r $1 ]; then
    echo "The folder in which the script will be executed is not readable or does not exists."
    exit 2
fi

# Working directory
path="$1"


#Make the .env file
cd $path
# create a folder with the
if [ -e "$path/perf.env" ]; then    
    rm -f "$path/perf.env"
fi

echo "Creating the $path/perf.env file."
#Sanity check
if [ -d $path -a -r $path ]; then
    echo "# perf"
    echo "export PATH=\"/pub/FISE_PDSP35/tp/tp3/perf/usr/lib:\$PATH\""
    echo "export LD_LIBRARY_PATH=\"/pub/FISE_PDSP35/tp/tp3/perf/dependencies/OpenCSD/decoder/lib/builddir:\$LD_LIBRARY_PATH\""
    echo "export LD_LIBRARY_PATH=\"/pub/FISE_PDSP35/tp/tp3/perf/usr/lib:\$LD_LIBRARY_PATH\""
fi >> "$path/perf.env"


