# - Config file for the Armadillo package
# It defines the following variables
#  ARMADILLO_INCLUDE_DIRS - include directories for Armadillo
#  ARMADILLO_LIBRARY_DIRS - library directories for Armadillo (normally not used!)
#  ARMADILLO_LIBRARIES    - libraries to link against

# Tell the user project where to find our headers and libraries
set(ARMADILLO_INCLUDE_DIRS "/mnt/d/Seregon/Moi/Travail/School/ENSIIE/2A/prsa24/ea-prsa2026/ext/armadillo/tmp/include")
set(ARMADILLO_LIBRARY_DIRS "/mnt/d/Seregon/Moi/Travail/School/ENSIIE/2A/prsa24/ea-prsa2026/ext/armadillo")

# Our library dependencies (contains definitions for IMPORTED targets)
include("/mnt/d/Seregon/Moi/Travail/School/ENSIIE/2A/prsa24/ea-prsa2026/ext/armadillo/ArmadilloLibraryDepends.cmake")

# These are IMPORTED targets created by ArmadilloLibraryDepends.cmake
set(ARMADILLO_LIBRARIES armadillo)

