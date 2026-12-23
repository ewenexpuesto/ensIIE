# cd bindings; python3 setup.py install --install-data out/data --install-lib out/lib
from setuptools import setup, Extension
import numpy

# module1 = Extension('_cpp_mod', # underscore is mandatory
#                     sources = ['cpp.i', '../src/solver.cpp'],
#                     swig_opts=['-I../inc',"-I.","-I./include/armanpy/", '-c++', '-Wall'],
#                     include_dirs=['../inc', './include/armanpy', numpy.get_include()],
#                     libraries = ['m', 'z', 'armadillo'])

module2 = Extension('_test_struct_mod', # underscore is mandatory
                    sources = ['test_struct.i', '../src/test_struct.cpp', '../src/solver.cpp'],
                    swig_opts=['-I../inc',"-I.","-I./include/armanpy/", '-c++', '-Wall'],
                    include_dirs=['../inc', './include/armanpy', numpy.get_include()],
                    libraries = ['m', 'z', 'armadillo'],)

# module3 = Extension('_armanpy_mod',
#                     include_dirs = ['./include/armanpy/', numpy.get_include()],
#                     libraries = ['m', 'z', 'armadillo'],
#                     sources = ['armanpy_patch.i', 'myclass.cpp'],
#                     swig_opts = ["-c++", "-Wall", "-I.", "-I./include/armanpy/"])

setup (name = 'cpp_package',
       py_modules = [
 #          'cpp_mod',
           'test_struct_mod'],
       version = '1.0',
       description = 'Bindings for mathehatical animator of a Schröndinger wave function.',
       ext_modules = [
           module2])