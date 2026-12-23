This helloworld example is extracted and adapted from
https://github.com/javaee/glassfish-samples/tree/master/ws/javaee7/ejb/hello-stateless-ejb

To create the docker image, start the container, test it, and stop and remove it:
docker build -t glassfish-ensiie - < ../EJB-Jakarta-01-hello-stateless/dockerfile

docker run -itd --name glassfish -p 3700:3700 -p 8080:8080 -p 4848:4848 -p 8181:8181 glassfish-ensiie
docker ps
CONTAINER ID   IMAGE ...
225d1149c706   glassfish-ensiie ...
 docker exec glassfish asadmin --help
 docker stop glassfish
 docker rm glassfish

To compile and install, execute the following command:
 mvn clean install

To run the example:
 ./run.sh
 
