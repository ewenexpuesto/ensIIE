#!/bin/bash

PRODUCER=fr.ensiie.rabbitmq.tutorial.EmitLogDirect
CONSUMER=fr.ensiie.rabbitmq.tutorial.ReceiveLogsDirect

if [ $# = 0 ]; then
    CONSUMERCMD1="java"
    CONSUMERCMD2="java"
    PRODUCERCMD="java"
elif [ $# = 1 ] && [ $1 = "--xterm" ]; then
    CONSUMERCMD1="xterm -bg white -fg black -fa 'Monospace' -fs 12 -T 'CONSUMER-1' -e java"
    CONSUMERCMD2="xterm -bg white -fg black -fa 'Monospace' -fs 12 -T 'CONSUMER-2' -e java"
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
sleep 10
$CONSUMERCMD1 -cp ${CLASSPATH} ${CONSUMER} ReceiveLogsDirect1 error &
TOREMOVE1=$!
$CONSUMERCMD2 -cp ${CLASSPATH} ${CONSUMER} ReceiveLogsDirect2 info warning error &
TOREMOVE2=$!
sleep 2
docker exec rabbitmq rabbitmqctl list_queues name durable auto_delete
docker exec rabbitmq rabbitmqctl list_exchanges
docker exec rabbitmq rabbitmqctl list_bindings
sleep 2
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} info "message one"
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} debug "message two"
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} error "message three"
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} info "message four"
sleep 1
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} debug "message five"
sleep 5
echo END OF TEST
if [ $# = 1 ] && [ $1 = "--xterm" ]; then
    echo "type a line break to terminate the script"
    read x
fi
echo FORCE CLOSE OF CONSUMER
kill -15 $TOREMOVE1 $TOREMOVE2 2>/dev/null
sleep 2
docker stop rabbitmq
docker rm rabbitmq
