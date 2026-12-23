#!/bin/bash

CLIENT=enterprise.entity_bean_client.HelloStatelessJavaClient

CLASSPATH=./ejb-31-entity-bean-example-client/target/dependency/*:./ejb-31-entity-bean-example-client/target/classes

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
docker stop glassfish
docker rm glassfish
sleep 1
docker run -itd --name glassfish -p 3700:3700 -p 8080:8080 -p 4848:4848 -p 8181:8181 -v $PWD/ejb-31-entity-bean-example-bean:/root/ejb-31-entity-bean-example-bean glassfish-ensiie
sleep 1
docker exec glassfish asadmin start-domain domain1
sleep 1
docker exec glassfish asadmin start-database
sleep 1
docker exec glassfish asadmin deploy ejb-31-entity-bean-example-bean/target/entity-bean.jar
sleep 1
echo "début liste des composants!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!"
docker exec glassfish asadmin list-components
echo "fin liste des composants!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!"
sleep 1
#java --add-opens=java.base/java.lang=ALL-UNNAMED -cp ${CLASSPATH} ${CLIENT}
docker run --rm --network container:glassfish -v "$PWD":/work -w /work maven:3.9-eclipse-temurin-21 java --add-opens=java.base/java.lang=ALL-UNNAMED -cp "${CLASSPATH}" ${CLIENT}
sleep 2
echo END OF TEST
echo FORCE CLOSE OF SERVER
sleep 2
# docker exec glassfish asadmin undeploy entity-bean
# docker exec glassfish asadmin stop-domain domain1
# docker stop glassfish
# docker rm glassfish
# mvn clean