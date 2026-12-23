FROM debian:stable
# expose the port so that i can be forwarded
EXPOSE 27017
# Install build tools, doxygen, cxxtest, and Python development

RUN apt-get update \
    && apt-get install -y git g++ gcc make gdb doxygen\
    man-db cxxtest cmake libblas-dev liblapack-dev python3 \
    libpcre2-dev automake bison flex libarmadillo-dev \
    curl python3 python3-pip python3-venv libboost-all-dev python3-numpy mesa-utils \
    libgl1-mesa-dev libglu1-mesa-dev freeglut3-dev libxcb-cursor0 locales xorg swig mongo sudo ffmpeg\
    bash-completion
RUN curl -fsSL https://www.mongodb.org/static/pgp/server-7.0.asc | sudo gpg -o /usr/share/keyrings/mongodb-server-7.0.gpg --dearmor && \
    echo "deb [ arch=amd64,arm64 signed-by=/usr/share/keyrings/mongodb-server-7.0.gpg ] https://repo.mongodb.org/apt/ubuntu jammy/mongodb-org/7.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-7.0.list && \
    apt-get update && \
    apt-get install -y mongodb-org

RUN apt-get clean
# libpcre2-dev automake bison flex: swig

# Optionally set a working directory
WORKDIR /workspace

CMD ["sleep", "infinity"]