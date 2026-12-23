#!/bin/bash

PRODUCER=fr.ensiie.rabbitmq.tutorial.RPCClient2
CONSUMER=fr.ensiie.rabbitmq.tutorial.RPCServer2

if [ $# = 0 ]; then
    CONSUMERCMD="java"
    PRODUCERCMD="java"
elif [ $# = 1 ] && [ $1 = "--xterm" ]; then
    CONSUMERCMD="xterm -bg white -fg black -fa 'Monospace' -fs 12 -T 'CONSUMER' -e java"
    PRODUCERCMD="java"
else
    echo "usage: ./run.sh [--xterm]"
    exit 1
fi

CLASSPATH=./target/dependency/*:./target/classes:./target/test-classes

if netstat -nlp 2> /dev/null | grep -q "5672"; then
    docker stop rabbitmq
    docker rm rabbitmq
fi
sleep 1
docker run -itd --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4.1.4-management
sleep 5
$CONSUMERCMD -cp ${CLASSPATH} ${CONSUMER} &
TOREMOVE=$!
sleep 2
docker exec rabbitmq rabbitmqctl list_queues name durable auto_delete
docker exec rabbitmq rabbitmqctl list_exchanges
docker exec rabbitmq rabbitmqctl list_bindings
sleep 2
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 0 &
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 1 &
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 2 &
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 3 &
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 4 &
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 5 &
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} 6 &
sleep 5
echo END OF TEST
if [ $# = 1 ] && [ $1 = "--xterm" ]; then
    echo "type a line break to terminate the script"
    read x
fi
echo FORCE CLOSE OF CONSUMER
kill -15 $TOREMOVE 2>/dev/null
sleep 2
docker stop rabbitmq
docker rm rabbitmq
