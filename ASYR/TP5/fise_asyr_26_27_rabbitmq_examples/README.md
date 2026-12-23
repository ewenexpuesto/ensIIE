# Réponse aux questions

## 1. What is the effect of the execution of the two following statements ?
```
channel.queueDeclare(QUEUE_NAME, false, false, false, null);
channel.queueDeclare(QUEUE_NAME, false, false, false, null);
```

La signature de queueDeclare est `channel.queueDeclare(queue, durable, exclusive, autoDelete, arguments);`. Cette méthode crée une queue qui s'appelle QUEUE_NAME dans le canal channel pour laisser patienter les messages qui arrivent. Le premier `channel.queueDeclare(QUEUE_NAME, false, false, false, null);` crée une queue QUEUE_NAME qui :
- n'est pas persistente au redémarrage du serveur
- peut être utilisée par d'autres connexions (queue publique)
- la queue persiste même si le dernier consommateur qui l'écoutait se déconnecte
Le deuxième `channel.queueDeclare(QUEUE_NAME, false, false, false, null);` est redondant et ne devrait pas causer pas de problème tant que les arguments sont les mêmes (source : https://www.rabbitmq.com/docs/queues ; "Declaring a queue will cause it to be created if it does not already exist. The declaration will have no effect if the queue does already exist and its attributes are the same as those in the declaration.")

## 2. What is the type of the content of a message ?

Un message doit être marshalled du java par le producteur en le format accepté par le consommateur (json ou xml par exemple) puis en octet (byte[]). C'est cela que RabbitMQ va transporté au consommateur, qui après va effectuer la conversion inverse. Source : https://www.rabbitmq.com/client-libraries/java-api-guide#publishing

## 3. What is the semantics of an acknowledgement ?

Un acknowledgement ne fait pas que s'assurer que le paquet a été reçu par le consommateur comme en TCP, mais que le message a été aussi traité. D'après https://www.rabbitmq.com/docs/4.3/reliability, "A consuming application should not acknowledge messages until it has done whatever it needs to do with them: recorded them in a data store, forwarded them on, or performed any other operation. Once it does so, the broker is free to mark the delivery for deletion.". Donc après le traitement, le message est supprimé par le broker définitivement. Avant cela, il est gardé pour retransmission.

## 4. What is the semantics of the assignement autoAck=false ? Does this concern the producer or the consumer ?

Source : https://www.rabbitmq.com/docs/confirms#acknowledgement-modes. "In automatic acknowledgement mode, a message is considered to be successfully delivered immediately after it is sent. This mode trades off higher throughput (as long as the consumers can keep up) for reduced safety of delivery and consumer processing. This mode is often referred to as "fire-and-forget". Unlike with manual acknowledgement model, if consumers's TCP connection or channel is closed before successful delivery, the message sent by the server will be lost. Therefore, automatic message acknowledgement should be considered unsafe and not suitable for all workloads." Cette situation correspond au cas d'usage de l'acknoledgement décrit en question 3. Le consommateur doit confirmer explicitement le traitement du message en envoyant un acknowledgement.

D'après le cours : 
- `autoAck=true` : Once delivered, the server immediately marks the
message for deletion. Risk : may be lost if the consumer fails
- `autoAck=false` : The server waits for an explicit acknowledgement. Risk : memory leakage if the consumer forgot to send the acknowledgement

Cela concerne donc le consommateur.

## 5. How to make the sending of messages reliable, including when the broker fails ?

D'après le cours : 
- il faut déclarer la queue et le message comme durables, donc avec notamment `channel.queueDeclare(QUEUE_NAME, true, false, false, null);`, qui survivra avec le démarrage du broker
- il faut déclarer les messages de la queue comme persistents avec le "deliveryMode". D'après https://www.rabbitmq.com/tutorials/amqp-concepts, cela veut dire que "Messages may be published as persistent, which makes the broker persist them to disk. If the server is restarted the system ensures that received persistent messages are not lost.". Avec sans surprise le désavantage que "Publishing messages as persistent affects performance"

## 6. What is the semantics of the following two lines ?
```
int prefetchCount = 1;
channel.basicQos(prefetchCount);
```

D'après https://www.rabbitmq.com/docs/consumer-prefetch, `prefetchCount = 1` sert à limiter à 1 le nombre de messages unacknowledged (pas acknowledge) qu'un consommateur peut avoir simultanément.

## 7. What are the (four value) properties of the queue created with the following instruction ?
```
String queueName = channel.queueDeclare().getQueue();
```

Celle instruction utilise la déclaration de queue sans argument. Il n'y a pas d'exemple dans la documentation officielle (https://www.rabbitmq.com/docs/3.13/queues) sur la valeur de `queue_name, durable, exclusive, autoDelete, arguments` dans ce cas, mais d'après https://docs.spring.io/spring-amqp/docs/3.0.0/api/org/springframework/amqp/rabbit/core/RabbitAdmin.html, le nom est généré par le serveur, `durable=false`, `exclusive=true` et `autoDelete=true` et les `arguments` sont vides (ils sont facultatifs de base).

## 8. What happpens if one publishes to an exchange that has no queues bound to it ?

D'après https://www.rabbitmq.com/docs/publishers :
- "When a published message cannot be routed to any queue (e.g. because there are no bindings defined for the target exchange), and the publisher set the mandatory message property to false (this is the default), the message is discarded or republished to an alternate exchange, if any."
- "When a published message cannot be routed to any queue, and the publisher set the mandatory message property to true, the message will be returned to it. The publisher must have a returned message handler set up in order to handle the return (e.g. by logging an error or retrying with a different exchange)"

## 9. Is it legal to have several queues bound to the same exchange with the same binding key ?

D'après https://www.rabbitmq.com/tutorials/tutorial-four-go-amqp10, "It is perfectly legal to bind multiple queues with the same binding key.".

## 10. What is the maximum size of a routing key ?

D'après https://www.rabbitmq.com/tutorials/tutorial-five-python#topic-exchange, "There can be as many words in the routing key as you like, up to the limit of 255 bytes."

## 11. What are the two meta-characters (or wildcards) of a binding key ? Which semantics ?

D'après le cours (page 31/62), il existe deux wildcards : 
- `*` : exactement un mot
- `#` : zéro, un ou plusieurs mots

Exemple du cours : `*.orange.*` ou `lazy.#`

## 12. How does one simulates an exchange of type fanout or of type direct with an exchange of type topic ?

D'après le cours à partir de la page 28/62, un fanout exchange est un type d'exchange qui diffuse chaque message à toutes les queues qui lui sont liées, sans regarder de routing key. Un direct exchange est un exchange RabbitMQ qui route les messages en fonction d'une correspondance exacte entre la routing key du message (R) et la binding key de la queue (K). A fanout exchange peut être simulé avec un topic exchange en utilisant une binding key `#` car cela correspond à toutes les routing keys. Un direct exchange peut être simulé avec un topic exchange en utilisant une binding key sans wildcards de telle sorte que le routing se produise que quand la routing key correspond exactement à la binding key.

## 13. How does one specify that the content is of type JSON ?

D'après le cours page 32/62, il faut définir la propriété `contentType` : "contentType : Used to describe the mime-type of the encoding (e.g., application/json)"

## 14. What is the semantics of the property correlationId of a message ?

D'après le cours, `correlationId` sert à associer une réponse à une requête ("correlate RPC responses with requests")

## 15. What is the role of the JAVA class BlockingQueue ? and of the JAVA class ArrayBlockingQueue ?

D'après la documentation Java https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/concurrent/BlockingQueue.html, une `BlockingQueue` est une queue qui permet à un thread d'attendre qu'un élément soit disponible lors de la lecture, ou qu'une place soit libre lors de l'insertion. Elle facilite donc la communication et la synchronisation entre producteurs et consommateurs. Et une `ArrayBlockingQueue` est "a classic 'bounded buffer', in which a fixed-sized array holds elements inserted by producers and extracted by consumers." et "Once created, the capacity cannot be changed.". C'est donc une implémentation de `BlockingQueue`