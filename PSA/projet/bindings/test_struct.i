%module test_struct_mod
%{
#define SWIG_FILE_WITH_INIT
#include "solver.h"
#include "test_struct.h"
%}
%include "armanpy.i"
%include "solver.h"
%include "test_struct.h"