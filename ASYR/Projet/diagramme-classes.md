# Diagramme de classes VLibTour

```mermaid
classDiagram
    class Tour {
        +int tid
        +String name
        +String description
        +List~POI~ ordered_list_of_POI
    }

    class POI {
        +int poid
        +String name
        +String description
        +double latitude
        +double longitude
        +int duration_minutes
    }

    class Group {
        +int gid
        +String group_name
        +String password
        +List~Tourist~ members
        +notify_the_location_of_a_participant(participant: Tourist): void
    }

    class Tourist {
        +int touristid
        +String name
        +double latitude
        +double longitude
        +boolean has_subscribed_to_location_information
        +list_the_set_of_tours() : List~Tour~
        +get_a_tour(tid: int) : Tour
        +get_a_poi(poid: int) : POI
        +create_a_group_and_join_it(tid: int, group_name: String, password: String)
        +join_a_group(group_name: String, password: String)
        +subscribe_to_location_information(): void
        +remove_subscription_to_location_information(): void
        +publish_location(): void
        +get_current_position(): double latitude, double longitude
        +get_next_POI_position(): double latitude, double longitude
        +step_in_current_path(): double latitude, double longitude
        +steps_in_visit(): double latitude, double longitude
    }

    class VlibTourTourManagementService {
        <<interface>>
        +create_a_tour(tid: int, name: String, description: String) : void
        +create_a_poi(poid: int, name: String, description: String, latitude: double, longitude: double, duration_minutes: int) : void
        +add_a_poi_to_a_tour(tour: Tour, poi: POI) : void
        +list_the_set_of_tours() : List~Tour~
        +get_a_tour(tid: int) : Tour
        +get_a_poi(poid: int) : POI
    }

    class VlibStation {
        +int stationid
        +String name
        +double latitude
        +double longitude
        +int number_of_available_bikes
        +int number_of_available_parking_spaces
    }

    Tour "0..*" o-- "0..*" POI : contains
    Tour "1" -- "0..*" Group : is the subject of
    Group "0..*" o-- "1..*" Tourist : has members
```

Ici sont que les uses cases pour le démonstrateur (pour ce projet).
Le `tid` du Tour est un entier et pas une chaîne de caractères, tout comme le `poid`. La latitude et longitude sont des doubles.
Un Tour peut n'avoir aucun POI car cela évite les soucis si on supprime un POI.
On doit pouvoir connaître la position d'une personne.
Le gid d'un groupe est contrairement à ce qui est dit dans l'énoncé ne sera pas la concaténation du nom du tour et du nom du touriste. Un touriste pourra se connecter à un groupe déjà créé à partir du nom du groupe et password.
POI a une duration 
emptyToursAndPOIs() a été enlévé du code car car il était présent dans le code de base mais pas dans le cahier des charges
Les opérations de gestion et de consultation sont exposées par l'interface distante `VlibTourTourManagementService`.