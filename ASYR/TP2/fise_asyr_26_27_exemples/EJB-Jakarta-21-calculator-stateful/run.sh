#!/bin/bash

CLIENT=enterprise.hello_stateful_client.HelloStatefulJavaClient

CLASSPATH=./ejb-21-hello-stateful-ejb-client/target/dependency/*:./ejb-21-hello-stateful-ejb-client/target/classes

mvn clean install

# if netstat -nlp 2> /dev/null | grep -q "[[:space:]]8080"; then
# echo "stop glassfish container"
#     docker stop glassfish
#     docker rm glassfish
# fi
# if netstat -nlp 2> /dev/null | grep -q "[[:space:]]4848"; then

# echo "stop glassfish container"
#     docker stop glassfish
#     docker rm glassfish
# fi
# if netstat -nlp 2> /dev/null | grep -q "[[:space:]]8181"; then

# echo "stop glassfish container"
#     docker stop glassfish
#     docker rm glassfish
# fi
# sleep 1
docker run -itd --name glassfish -p 3700:3700 -p 8080:8080 -p 4848:4848 -p 8181:8181 -v $PWD/ejb-21-hello-stateful-ejb-bean:/root/ejb-21-hello-stateful-ejb-bean glassfish-ensiie
sleep 1
docker exec glassfish asadmin start-domain domain1
sleep 1
docker exec glassfish asadmin deploy ejb-21-hello-stateful-ejb-bean/target/stateful-bean.jar
sleep 1
#java --add-opens=java.base/java.lang=ALL-UNNAMED -cp ${CLASSPATH} ${CLIENT}
docker run --rm --network container:glassfish -v "$PWD":/work -w /work maven:3.9-eclipse-temurin-21 java --add-opens=java.base/java.lang=ALL-UNNAMED -cp "${CLASSPATH}" ${CLIENT}
sleep 2
echo END OF TEST
echo FORCE CLOSE OF SERVER
sleep 2
docker exec glassfish asadmin undeploy stateful-bean
docker exec glassfish asadmin stop-domain domain1
docker stop glassfish
docker rm glassfish
mvn clean