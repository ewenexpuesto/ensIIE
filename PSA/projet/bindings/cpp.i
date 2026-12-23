%module cpp_mod
%{
#define SWIG_FILE_WITH_INIT
#include "solver.h"
%}
%include "armanpy.i"
%include "solver.h"