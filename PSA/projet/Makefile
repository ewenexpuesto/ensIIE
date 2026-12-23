CXXC=g++
# CXXCFLAGS= -Wall -Wextra -g -MMD -O3 -std=c++20
CXXCFLAGS=-Wall -Wextra -g -MMD -std=c++20
# -O3 -march=native
# -Werr
HEADER=-Iinc/ -Iext/armadillo/include
LXXDFLAGS=-L./ext/armadillo -larmadillo -lblas
EXEC=out/bin/exec
DEPDIR=out/dep
OBJDIR=out/obj
SRCDIR=src
TESTDIR=test/src
PYTHON?=$(if $(wildcard .venv/bin/python),.venv/bin/python,python3)
BINDINGS_PYTHON?=$(if $(wildcard .venv/bin/python),../.venv/bin/python,python3)

SRCS=$(wildcard $(SRCDIR)/*.cpp)
OBJS=$(patsubst $(SRCDIR)/%.cpp,$(OBJDIR)/%.o,$(SRCS))
DEPS=$(patsubst $(SRCDIR)/%.cpp,$(DEPDIR)/%.d,$(SRCS))
TESTINC=$(wildcard $(TESTDIR)/inc/*.h)
TESTSRC=$(patsubst $(TESTDIR)/inc/%.h,$(TESTDIR)/$(SRCDIR)/%.cpp,$(TESTINC))

# Solver scheme and parameters, can be overridden from command line
SCHEME?=FTCS
BTCS_MAX_ITER?=50
BTCS_EPSILON?=1e-10
MAX_ITER?=$(BTCS_MAX_ITER)
EPSILON?=$(BTCS_EPSILON)

generate_2DHO_inputs:
	$(PYTHON) src/00-generate_example.py 2dho
	$(PYTHON) src/01-preprocessor.py 2DHO
	$(PYTHON) src/01-preprocessor.py V_2DHO

generate_young_inputs:
	$(PYTHON) src/00-generate_example.py young
	$(PYTHON) src/01-preprocessor.py young
	$(PYTHON) src/01-preprocessor.py V_young

generate_quantum_tunneling_inputs:
	$(PYTHON) src/00-generate_example.py quantum_tunneling
	$(PYTHON) src/01-preprocessor.py quantum_tunneling
	$(PYTHON) src/01-preprocessor.py V_quantum_tunneling

start_pipeline_2DHO:
	make generate_2DHO_inputs
	$(PYTHON) src/02-solver.py 2DHO_both 30 --scheme $(SCHEME) --max-iter $(MAX_ITER) --epsilon $(EPSILON)
# 	make generate_2DHO_inputs
# 	$(PYTHON) src/02-solver.py
# 	$(PYTHON) src/postprocessor.py

start_pipeline_young:
	make generate_young_inputs
	$(PYTHON) src/02-solver.py young_both 30 --scheme $(SCHEME) --max-iter $(MAX_ITER) --epsilon $(EPSILON)

start_pipeline_quantum_tunneling:
	make generate_quantum_tunneling_inputs
	$(PYTHON) src/02-solver.py quantum_tunneling_both 30 --scheme $(SCHEME) --max-iter $(MAX_ITER) --epsilon $(EPSILON)

start_pipeline_all:
	make generate_quantum_tunneling_inputs
	make generate_young_inputs
	make generate_2DHO_inputs
	$(PYTHON) src/02-solver.py all 30 --scheme $(SCHEME) --max-iter $(MAX_ITER) --epsilon $(EPSILON)

start_paraview:
	LD_LIBRARY_PATH=$(PWD)/ext/ParaView-6.1.0-RC2-MPI-Linux-Python3.12-x86_64/lib:$${LD_LIBRARY_PATH} $(PWD)/ext/ParaView-6.1.0-RC2-MPI-Linux-Python3.12-x86_64/bin/paraview
# libGL.so.1
# /usr/lib/x86_64-linux-gnu/libGL.so.1
test_preprocessor:
	

refresh_bindings:
	cd bindings; $(BINDINGS_PYTHON) setup.py install
	# ensures imports works
	$(PYTHON) -c "import test_struct_mod"

install_boost:
	sudo apt install libboost-dev

# not working:
install_armanpy:
	cd ext; git clone https://github.com/tkoyat/armanpy
	cmake . -DARMADILLO_INCLUDE_DIR=/usr/include/ -DARMADILLO_LIBRARIES=/usr/lib/libarmadillo.so --fresh
	cmake

# within venv
example:
	cd examples/armanpy_python3; $(PYTHON) setup.py install; $(PYTHON) test.py

in:
	bash -c 'source out/venv/bin/activate && bash'

build_armadillo:
	sudo apt install libarmadillo-dev
	mkdir -p out/ext/armadillo
#	cd out/ext/armadillo; cmake -DCMAKE_BUILD_TYPE=Debug -B ../../../ext/armadillo;
	cd ext/armadillo; cmake -DCMAKE_BUILD_TYPE=Debug -DCMAKE_INSTALL_PREFIX=out/ext/armadillo -B ../../out/ext/armadillo
	cd out/ext/armadillo; make; make install
# ./configure --prefix./out/ext/armadillo

# build_bindings:
# 	mkdir -p bindings/out bindings/out/build bindings/out/wrapper
# 	bash -c 'source out/venv/bin/activate;\
# 	 cd bindings;\
# 	 python3 ./setup.py install; # not compatible with windows'
# 	cd bindings; mv build out/build;\
# 	mv cpp_package.egg-info out/cpp_package.egg-info;\
# 	mv cpp_mod.py out/build; 

install_bindings_requirements:
	apt install python3-pip python3-venv
	python3 -m venv out/venv
	bash -c 'source out/venv/bin/activate; python3 -m pip install setuptools numpy'

install_mongodb:
	sudo apt update
	sudo apt install -y gnupg curl
	curl -fsSL https://pgp.mongodb.com/server-8.0.asc \
	| sudo gpg -o /usr/share/keyrings/mongodb-server-8.0.gpg --dearmor
	echo "deb [arch=amd64,arm64 signed-by=/usr/share/keyrings/mongodb-server-8.0.gpg] \
	https://repo.mongodb.org/apt/ubuntu noble/mongodb-org/8.0 multiverse" \
	| sudo tee /etc/apt/sources.list.d/mongodb-org-8.0.list
	sudo apt update
	sudo apt install -y mongodb-org


run: out/bin/dep_test
	./out/bin/dep_test

download_swig:
	apt install automake libpcre2-dev bison flex
	cd ext; if ls swig; then echo -n; else git clone https://github.com/swig/swig.git; fi
	mkdir -p out/ext/swig
#	cd ext/swig; ./autogen.sh; bash -c './configure --prefix $$(pwd)/../../out/ext; make; make install'
# ^ local install
	cd ext/swig; chmod +x autogen.sh; ./autogen.sh; chmod +x configure; ./configure; make; make install
# ^ system install

compile_setup_py:



all: out/bin/dep_test

# all: $(EXEC)

## New

out/tests/dep_test.cpp: test/test-armadillo.h
	cxxtestgen --error-printer -o $@ $<

test_armadillo: out/bin/dep_test

out/bin/dep_test: out/obj/dep_test.o
	g++ -o $@ $^ $(LXXDFLAGS)

### Old
plotly:
	$(PYTHON) -m http.server

povray: output.df3
	povray +Ivisu.pov +Ooutput.png +W800 +H600

doc/theme/doxygen-awesome.css:
	git submodule init
	git submodule update

doc: $(SRCS) doc/theme/doxygen-awesome.css
	doxygen doc/Doxyfile

# tests: out/obj/runner.o out/obj/basis.o
# todo fix dependencies problem to make the code cleaner
tests: out/bin/runner

out/bin/runner: out/obj/runner.o out/obj/basis.o out/obj/poly.o out/obj/math_extras.o
	g++ -o out/bin/runner $^ $(LXXDFLAGS)

# out/obj/runner.o: test/tests.h inc/basis.h
# 	cxxtestgen --error-printer -o out/tests/runner.cpp test/tests.h
# 	$(CXX) -Wall -Wextra -g -o out/obj/runner.o -c $(HEADER) out/tests/runner.cpp

# out/obj/basis.o: src/basis.cpp inc/basis.h
# 	$(CXX) -Wall -Wextra -g -o out/obj/basis.o -c $(HEADER) src/basis.cpp

out/tests/runner.cpp: test/tests.h inc/basis.h
	cxxtestgen --error-printer -o out/tests/runner.cpp $<

# out/obj/runner.o: out/tests/runner.cpp
# 	$(CXX) -Wall -Wextra -g -o $@ -c $(HEADER) $^

# out/obj/basis.o: src/basis.cpp
# 	$(CXX) $(CXXCFLAGS) -o $@ -c $(HEADER) $^

out/obj/%.o: out/tests/%.cpp	
	$(CXX) $(CXXCFLAGS) $(HEADER) -c $< -o $@
	@mv $(OBJDIR)/$*.d $(DEPDIR)/$*.d

$(OBJDIR)/%.o: $(SRCDIR)/%.cpp
	$(CXX) $(CXXCFLAGS) $(HEADER) -c $< -o $@
	@mv $(OBJDIR)/$*.d $(DEPDIR)/$*.d

-include $(DEPS)

$(EXEC): $(OBJS)
	$(CXX) -o $@ $^ $(LXXDFLAGS) 

.PHONY: clean doc plot

plot:
	$(PYTHON) -m http.server
	open misc/plot.html

exec:
	out/bin/exec

clean:
	rm -f $(EXEC)
	rm -f $(OBJS)
	rm -f $(DEPS)
