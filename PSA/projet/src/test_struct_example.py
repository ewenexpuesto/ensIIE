import test_struct_mod
import ctypes
import numpy as np

# class MyStruct(ctypes.Structure):
    # _fields_ = [("re_mat", ctypes.POINTER(ctypes.c_double)), ("im_mat", ctypes.POINTER(ctypes.c_double))]

array = np.array([[0.1, 0.2], [0.3, 0.4]], dtype = np.float64, order = 'F').ctypes.data_as(ctypes.POINTER(ctypes.c_double))

a = test_struct_mod.return_cmat()
print("a: ", a)
"""
<test_struct_mod.complex_mat; proxy of <Swig Object of type 'complex_mat *' at 0x7c6e63f50d70> >
"""
print("a.im_mat: ", a.im_mat)
"""
array([[4., 5.],
       [6., 7.]])
"""
print("a.im_mat.data: ", a.im_mat.data)
"""
<memory at 0x7c6e644569b0>
"""
print("a.im_mat.dtype: ", a.im_mat.dtype)
"""
dtype('float64')
"""
print("a.im_mat.flags: ", a.im_mat.flags);
"""
  C_CONTIGUOUS : False
  F_CONTIGUOUS : True
  OWNDATA : True
  WRITEABLE : True
  ALIGNED : True
  WRITEBACKIFCOPY : False
"""

b = test_struct_mod.complex_mat()
b.im_mat = np.array([[0.1, 0.2], [0.3, 0.4]], dtype = np.float64, order = 'F')
b.re_mat = np.array([[0.5, 0.6], [0.7, 0.8]], dtype = np.float64, order = 'F')

test_struct_mod.print_cstruct(b)