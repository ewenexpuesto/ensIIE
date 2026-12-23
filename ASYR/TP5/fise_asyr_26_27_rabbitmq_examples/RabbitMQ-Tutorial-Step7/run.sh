#!/bin/bash

PRODUCER=fr.ensiie.rabbitmq.tutorial.PublisherConfirms

CLASSPATH=./target/dependency/*:./target/classes:./target/test-classes

if netstat -nlp 2> /dev/null | grep -q "5672"; then
    docker stop rabbitmq
    docker rm rabbitmq
fi
sleep 1
docker run -itd --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4.1.4-management
sleep 10
echo "start experiment"
java -cp ${CLASSPATH} ${PRODUCER}
sleep 2
docker exec rabbitmq rabbitmqctl list_queues name durable auto_delete
sleep 2
echo END OF TEST
echo FORCE CLOSE OF CONSUMER
sleep 2
docker stop rabbitmq
docker rm rabbitmq

