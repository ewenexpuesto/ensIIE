This module contains the example of the lecture on JSON (pages 34 to 35).

To compile and install, execute the following command:
```
mvn clean install
```

To run the JAVA example, execute the following command:
```
  mvn exec:java@marshall
```

It creates an instance of the class Skier.  Then, it marshalls the object into a JSON structure that is written to stdout and into the file bd.mar.  Finally, it reads and unmarshalls the object from the file, and it writes the new instance to stdout.
