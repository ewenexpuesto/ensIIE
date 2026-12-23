#!/bin/bash

if [ $# -ne 1 ]; then
    echo "usage: ./installEZTrace.sh working_dir"
    exit 1
elif [ ! -d $1 -o ! -r $1 ]; then
    echo "The folder in which the script will be executed is not readable or does not exists."
    exit 2
fi

# Working directory
path="$1"

# Setup subfolders
mkdir -p $path/src
mkdir -p $path/install
ORIGINAL_DIR=$path/src
INSTALL_DIR=$path/install


# We need OTF2 to install EZTrace, so charge it
if [ -f "$path/otf2.env" ]; then
    . "$path/otf2.env"
else
    echo "Did not found an installation of OTF2. Run ./installOTF2.sh before running $0. ABORTING"
    exit 3
fi

# We need Opari2 to install EZTrace, so charge it
if [ -f "$path/opari2.env" ]; then
    . "$path/opari2.env"
else
    echo "Did not found an installation of Opari2. Run ./installOpari2.sh before running $0. ABORTING"
    exit 4
fi


cd $ORIGINAL_DIR

#ezTrace OTF2
if [ ! -d "eztrace" ]; then
    echo "Downloading EZTrace"
    git clone https://gitlab.com/eztrace/eztrace.git > /dev/null
fi
if [ ! -d "$INSTALL_DIR"/eztrace_otf2 ]; then
    echo "Installing EZTrace"
    cd eztrace
    rm -rf build_otf2 && mkdir -p build_otf2 && cd build_otf2
    cmake .. \
          -DEZTRACE_ENABLE_MPI=ON \
          -DEZTRACE_ENABLE_OPENMP=ON\
          -DCMAKE_INSTALL_PREFIX="$INSTALL_DIR"/eztrace_otf2 \
          -DCMAKE_BUILD_TYPE=Release 2>&1 | tee "$ORIGINAL_DIR"/eztrace_otf2.config
    make -j 2>&1 | tee "$ORIGINAL_DIR"/eztrace_otf2.build
    make install 2>&1 | tee "$ORIGINAL_DIR"/eztrace_otf2.install
    cd "$ORIGINAL_DIR"
else
    echo "EZTrace is already installed."
fi


#Move all the logs files
echo "Moving the log files to logfiles/"
mkdir -p logfiles
mv ./*.config ./*.build ./*.install logfiles/

#Make the .env file
cd "$ORIGINAL_DIR"/..
rm -f eztrace.env

echo "Creating the $path/eztrace_otf2.env file."
if [ -d "$INSTALL_DIR/eztrace_otf2" ]; then
  echo "# eztrace_otf2"
  echo "export PATH=\"$INSTALL_DIR/eztrace_otf2/bin:\$PATH\""
  echo "export LD_LIBRARY_PATH=\"$INSTALL_DIR/eztrace_otf2/lib[\"32\"\"64\"]?:\$LD_LIBRARY_PATH\""
fi >> eztrace.env


