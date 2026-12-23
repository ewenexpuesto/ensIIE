#!/bin/bash

PRODUCER=fr.ensiie.rabbitmq.tutorial.EmitLogTopic
CONSUMER=fr.ensiie.rabbitmq.tutorial.ReceiveLogsTopic

if [ $# = 0 ]; then
    CONSUMERCMD1="java"
    CONSUMERCMD2="java"
    CONSUMERCMD3="java"
    PRODUCERCMD="java"
elif [ $# = 1 ] && [ $1 = "--xterm" ]; then
    CONSUMERCMD1="xterm -bg white -fg black -fa 'Monospace' -fs 12 -T 'CONSUMER-1' -e java"
    CONSUMERCMD2="xterm -bg white -fg black -fa 'Monospace' -fs 12 -T 'CONSUMER-2' -e java"
    CONSUMERCMD3="xterm -bg white -fg black -fa 'Monospace' -fs 12 -T 'CONSUMER-3' -e java"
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
$CONSUMERCMD1 -cp ${CLASSPATH} ${CONSUMER} 'ReceiveLogsTopic1' '#' &
TOREMOVE1=$!
$CONSUMERCMD2 -cp ${CLASSPATH} ${CONSUMER} 'ReceiveLogsTopic2' '*.orange.*' &
TOREMOVE2=$!
$CONSUMERCMD3 -cp ${CLASSPATH} ${CONSUMER} 'ReceiveLogsTopic3' '*.*.rabbit' 'lazy.#' &
TOREMOVE3=$!
sleep 2
docker exec rabbitmq rabbitmqctl list_queues name durable auto_delete
docker exec rabbitmq rabbitmqctl list_exchanges
docker exec rabbitmq rabbitmqctl list_bindings
sleep 2
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} quick.orange.rabbit "message one"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} lazy.orange.elephant "message two"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} quick.orange.fox "message three"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} lazy.brown.fox "message four"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} lazy.pink.rabbit "message five"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} quick.brown.fox "message six"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} orange "message seven"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} quick.orange.male.rabbit "message eight"
$PRODUCERCMD -cp ${CLASSPATH} ${PRODUCER} lazy.orange.male.rabbit "message nine"
sleep 5
echo END OF TEST
if [ $# = 1 ] && [ $1 = "--xterm" ]; then
    echo "type a line break to terminate the script"
    read x
fi
echo FORCE CLOSE OF CONSUMER
kill -15 $TOREMOVE1 $TOREMOVE2 $TOREMOVE3 2>/dev/null
sleep 2
docker stop rabbitmq
docker rm rabbitmq
