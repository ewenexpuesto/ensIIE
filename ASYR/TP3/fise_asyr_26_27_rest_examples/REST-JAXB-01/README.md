This module contains the example of the lecture on JAXB (pages 31 to 33).

To compile and install, execute the following command:
 ```
 mvn clean install
 ```

To run the JAVA example, execute the following command:

```
mvn exec:java@marshall
```
  OR
```
java -classpath $CLASSPATH:./target/rest-jaxb-example-1.0-SNAPSHOT.jar:./target/dependency/* jaxb.Marshall
```


It creates an instance of the class Skier.  Then, it marshalls the
object into an XML structure that is written to stdout and into the file bd.mar.  Finally, it reads and unmarshalls the object from the file, and it writes the new instance to stdout.
