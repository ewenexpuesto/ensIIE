#!/bin/bash

export VLIBTOURMICROSERVICESDIR=${PWD}

cd $VLIBTOURMICROSERVICESDIR/vlibtour-visit-emulation-system/vlibtour-visit-emulation-server
./run_integration_tests.sh
result=$?
if ! [ "$result" = 0 ]; then
    echo -e "\033[0;31mSome problems in the integration tests... Do not continue.\033[0m"
    exit 1
fi

cd $VLIBTOURMICROSERVICESDIR/vlibtour-bikestation
./run_integration_tests.sh
result=$?
if ! [ "$result" = 0 ]; then
    echo -e "\033[0;31mSome problems in the integration tests... Do not continue.\033[0m"
    exit 1
fi

cd $VLIBTOURMICROSERVICESDIR/vlibtour-tour-management-system
./run_integration_tests.sh
result=$?
if ! [ "$result" = 0 ]; then
    echo -e "\033[0;31mSome problems in the integration tests... Do not continue.\033[0m"
    exit 1
fi

cd $VLIBTOURMICROSERVICESDIR/vlibtour-lobby-room-system/vlibtour-lobby-room-server
./run_integration_tests.sh
result=$?
if ! [ "$result" = 0 ]; then
    echo -e "\033[0;31mSome problems in the integration tests... Do not continue.\033[0m"
    exit 1
fi

# Exercise 2: run the Visit Emulation proxy integration test manually.
# Terminal 1: build the tourist application.
# cd /home/ewene/ENSIIE/S5/ASYR/Projet
# source PATH.txt
# cd vlibtour-applications/vlibtour-tourist-application
# mvn clean install
#
# Terminal 2: start the Visit Emulation server and check that it is ready.
# cd /home/ewene/ENSIIE/S5/ASYR/Projet
# source PATH.txt
# cd vlibtour-microservices/vlibtour-visit-emulation-system/vlibtour-visit-emulation-server
# ./start_visit_emulation_server.sh Dalton ParisBigTour
# curl -i http://localhost:8888/VisitEmulation/visitemulation/getCurrentPosition/Joe
#
# After the server is ready, run this in Terminal 1.
# mvn failsafe:integration-test failsafe:verify
#
# After the tests, stop the server in Terminal 2:
# server_pid=$(cat "$HOME/.vlibtour/visit_emulation_server")
# ps -p "$server_pid" -o pid=,args=
# kill "$server_pid"

exit 0
