
## Compile 

To compile and install, execute the following command: 
```
mvn clean install
```

## Start the server

You can start a server and then some clients using two consoles, the server being in the first console. So, in the first console, execute the following command:
```
mvn exec:java@server
```

NB: as indicated in the `pom.xml` file, the class of the server is
`server.Main`. More precisely, in the configuration of Maven plugin `exec-maven-plugin`, the name of the class is the one provided in the `<execution>` tag with id `server`.

Later, in order to stop the server, hit return in this first console.

## Test the server 

### Run the Junit Tests

Before executing the JUnit test, stop the server if previously started in the console.

```
mvn test -Dtest=b.TestSkiersRestClient
```

NB: as indicated in the command, the test class to execute is
`b.TestSkiersRestClient`. Use command `mvn test` to execute all the test classes.

### Test in a Web Browser client

Secondly, the server can be tested using a Web browser.

Start the server in the console:
```
mvn exec:java@server
```

In a browser, test the following URL:
- <http://localhost:8083/MyServer/application.wadl>

- <http://localhost:8083/MyServer/skiers/init>
- <http://localhost:8083/MyServer/skiers/all>
- <http://localhost:8083/MyServer/skiers/searchByAge?age=73>

- <http://localhost:8083/MyServer/calc/add?a=3&b=4>
- <http://localhost:8083/MyServer/calc/sub?a=3&b=4>
- <http://localhost:8083/MyServer/hello>
- <http://localhost:8083/MyServer/hello/chantal>
- <http://localhost:8083/MyServer/hello/replaceby?newmsg="Good morning">
- <http://localhost:8083/MyServer/hello/chantal>

In order to stop the server, hit return in the console.

### Run JAVA clients

Start the server in the first console:
```
mvn exec:java@server
```

Then, in the second console, execute the following commands:

```
mvn exec:java@client-skier
```
```
mvn exec:java@client-hello
```
```
mvn exec:java@client-calc
```

For debugging purpose, you may want to log information on `stderr` (e.g., query URL):

```
mvn exec:java@client-skier -Djava.util.logging.config.file=src/main/resources/logging.properties
```
