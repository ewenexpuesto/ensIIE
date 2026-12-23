#!/bin/bash

if [ $# -ne 1 ]; then
    echo "usage: ./installOTF2.sh working_dir"
    exit 1
elif [ ! -d $1 -o ! -r $1 ]; then
    echo "The folder in which the script will be executed is not readable or does not exists."
    exit 2
fi

path=$1

mkdir -p $path/src
mkdir -p $path/install
ORIGINAL_DIR=$path/src
INSTALL_DIR=$path/install

cd "$ORIGINAL_DIR"

if [ ! -d "otf2" ]; then
    echo "Downloading OTF2 (required for EZTrace and StarPU)"
    wget https://zenodo.org/records/7390099/files/otf2-3.0.2.tar.gz > /dev/null
    tar -xvf otf2-3.0.2.tar.gz > /dev/null
    rm -rf otf2-3.0.2.tar.gz
    mv otf2-3.0.2 otf2
fi
if [ ! -d "$INSTALL_DIR/otf2" ]; then
    # patching to comply with Python 3.13 
    echo "Patching for Python 3.13 compliance"
    f="$ORIGINAL_DIR/otf2/build-config/py-compile"
    [ -f "$f" ] || { echo "Cannot find file to patch : $f" >&2; exit 1; }
    if grep -q "from importlib import import_module as imp" "$f"; then
   	echo "Already patched, moving on..."
    else
        sed -i -E 's/^([[:space:]]*)import sys, os, py_compile, imp/\1import sys, os, py_compile\n\1from importlib import import_module as imp/' "$f"
    fi
    
    echo "Installing OTF2 (required for EZTrace and StarPU)"
    cd otf2
    ./configure -prefix="$INSTALL_DIR"/otf2 2>&1 | tee "$ORIGINAL_DIR"/otf2.config
    make -j 2>&1 | tee "$ORIGINAL_DIR"/otf2.build
    make install 2>&1 | tee "$ORIGINAL_DIR"/otf2.install
    cd "$ORIGINAL_DIR"
    #Move all the logs files
    echo "Moving the log files to logfiles/"
    mkdir -p logfiles
    mv ./*.config ./*.build ./*.install logfiles/
else
    echo "OTF2 already installed."
fi

soft_name="otf2"

#Make the .env file
cd "$path"
if [ -e "$soft_name.env" ]; then
    rm -f "$soft_name.env"
fi

echo "Creating the $path/$soft_name.env file."
dir="$INSTALL_DIR/$soft_name"
[ -d "$dir/bin" ] && echo "export PATH=\"$dir/bin:\$PATH\"" >> $soft_name.env
[ -d "$dir/lib" ] && echo "export LD_LIBRARY_PATH=\"$dir/lib:\$LD_LIBRARY_PATH\"" >> $soft_name.env
[ -d "$dir/lib32" ] && echo "export LD_LIBRARY_PATH=\"$dir/lib32:\$LD_LIBRARY_PATHh\"" >> $soft_name.env
[ -d "$dir/lib64" ] && echo "export LD_LIBRARY_PATH=\"$dir/lib64:\$LD_LIBRARY_PATHh\"" >> $soft_name.env

