This helloworld example is extracted and adapted from
https://github.com/javaee/glassfish-samples/tree/master/ws/javaee7/ejb/hello-stateless-ejb

Modification of ejb-31-entity-bean-example to test generation of unique entity identifiers by the database. Implementation with String ids.
Items inserted in the database are not removed so that you can check with the ij tool what is stored in the database.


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
 
 
Check the content of the database.
Once you have run the example and populated the Database, you can check its content with the ij interactive tool. 

To use the ij tool in order to check the content of the derby database, first launch a bash shell:
 docker exec -it glassfish bash

Then launch the ij tool:
 ij

And connect to the derby database:
 connect 'jdbc:derby://localhost:1527/sun-appserv-samples';
 
Test commands using the ij tool:
show tables;
describe customer;
select * from customer;
describe order_table;
select * from order_table;
exit;
exit

After you are done, do not forget to undeploy the EJB component and to stop the glassfish docker container:
docker exec glassfish asadmin undeploy entity-bean
docker exec glassfish asadmin stop-database
docker exec glassfish asadmin stop-domain domain1
docker stop glassfish
docker rm glassfish







