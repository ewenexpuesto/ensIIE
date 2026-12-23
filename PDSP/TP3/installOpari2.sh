#!/bin/bash

if [ $# -ne 1 ]; then
    echo "usage: ./installOpari.sh working_dir"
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

if [ ! -d "opari2" ]; then
    echo "Downloading Opari2 (required to trace OpenMP with EZTrace)"
    wget https://perftools.pages.jsc.fz-juelich.de/cicd/opari2/tags/opari2-2.0.8/opari2-2.0.8.tar.gz > /dev/null
    tar -xvf opari2-2.0.8.tar.gz > /dev/null
    rm -rf opari2-2.0.8.tar.gz
    mv opari2-2.0.8 opari2
fi
if [ ! -d "$INSTALL_DIR/opari2" ]; then
    echo "Installing Opari2 (required for EZTrace)"
    cd opari2
    ./configure -prefix="$INSTALL_DIR"/opari2 2>&1 | tee "$ORIGINAL_DIR"/opari2.config
    make -j 2>&1 | tee "$ORIGINAL_DIR"/opari2.build
    make install 2>&1 | tee "$ORIGINAL_DIR"/opari2.install
    cd "$ORIGINAL_DIR"
    #Move all the logs files
    echo "Moving the log files to logfiles/"
    mkdir -p logfiles
    mv ./*.config ./*.build ./*.install logfiles/
else
    echo "opari2 already installed."
fi

soft_name="opari2"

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

