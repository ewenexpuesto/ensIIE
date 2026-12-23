# Notes TP DNS

## Préparation de l'environnement

## Prise en main du client DNS

Le résultat de la commande est

```output
bash-4.2$ nslookup -type=A google.fr
Server:         172.30.140.11
Address:        172.30.140.11#53

Non-authoritative answer:
Name:   google.fr
Address: 142.251.39.99

(pcocc/38160) bash-4.2$ nslookup -type=A google.fr.
Server:         172.30.140.11
Address:        172.30.140.11#53

Non-authoritative answer:
Name:   google.fr
Address: 142.251.39.99

bash-4.2$ nslookup google.fr 8.8.8.8
Server:         8.8.8.8
Address:        8.8.8.8#53

Non-authoritative answer:
Name:   google.fr
Address: 142.250.179.99
```

## Mise en place d'un master DNS

Faire un save à la toute fin
