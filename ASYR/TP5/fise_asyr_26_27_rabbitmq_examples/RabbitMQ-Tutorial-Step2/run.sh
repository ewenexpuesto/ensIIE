#!/bin/bash

PRODUCER=fr.ensiie.rabbitmq.tutorial.NewTask
CONSUMER=fr.ensiie.rabbitmq.tutorial.Worker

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
sleep 10
$CONSUMERCMD -cp ${CLASSPATH} ${CONSUMER} 'Worker 1'&
TOREMOVE1=$!
docker exec rabbitmq rabbitmqctl list_queues name durable auto_delete
$CONSUMERCMD -cp ${CLASSPATH} ${CONSUMER} 'Worker 2'&
TOREMOVE2=$!
docker exec rabbitmq rabbitmqctl list_queues name durable auto_delete
sleep 2
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} "wait one second."
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} "wait two seconds.."
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} "wait three seconds..."
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} "wait four seconds...."
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} "wait five seconds....."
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
