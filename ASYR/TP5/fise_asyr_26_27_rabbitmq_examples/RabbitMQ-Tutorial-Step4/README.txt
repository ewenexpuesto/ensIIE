This tutorial step is extracted and adapted from
https://www.rabbitmq.com/getstarted.html

The RabbitMQ broker is deployed pragmatically during the JUnit test of
the module. In addition, we use the RabbitMQ Management Plugin through
the HTTP-based API (cf. https://www.rabbitmq.com/management.html) with
the JAVA client Hop (cf. https://github.com/rabbitmq/hop). To this
end, before executing the tests, install the plugin with the following
command:
$ rabbitmq-plugins --offline enable rabbitmq_management

To execute and test, launch the following command:
$ mvn clean install

To run in a console using shell commands the different entities with
the same scenario as the one programmed in the JUnit test, execute the
following script:
$ ./run.sh

To execute the integration tests:
$ mvn failsafe:integration-test failsafe:verify
