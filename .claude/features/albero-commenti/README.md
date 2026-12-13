# Albero dei commenti di un post

**Problema:** restituire tutti i commenti di un post annidati ad albero (commenti di primo livello, con dentro le risposte, con dentro le risposte alle risposte...).
**Opzione scelta:** A — query piatta + raggruppamento per padre + costruzione ricorsiva in Java. Stack: Java, Spring Boot 3, Spring Data JPA, MapStruct, PostgreSQL.

## Idea architetturale
Lo schema resta quello che c'è già: ogni commento conosce solo il proprio padre (modello "adjacency list", lista di adiacenza). Per leggere l'albero si fa una sola query che prende tutti i commenti del post in ordine di creazione, come lista piatta. In memoria la lista viene raggruppata in una mappa "id del padre → figli", e un metodo che richiama se stesso costruisce ogni nodo con dentro i suoi sotto-alberi, partendo dai commenti senza padre. Una query sola, a qualsiasi profondità.

È il primo dei due passaggi del task: il secondo riscriverà la lettura con una CTE ricorsiva in SQL (`WITH RECURSIVE`), riusando la stessa costruzione in Java.

## Workflow
1. Riceve la richiesta con l'id del post → 2. Controlla che il post esista → 3. Carica i commenti del post in una lista piatta ordinata → 4. Li raggruppa per padre → 5. Costruisce l'albero ricorsivamente dai commenti di primo livello → 6. Risponde con la lista di alberi

## Classi e componenti
- `CommentTreeResponse` — DTO ricorsivo: dati del commento più la lista delle sue risposte (`comment/dto`)
- `CommentRepository` — nuovo metodo derivato che carica i commenti di un post ordinati per data (`comment/repository`)
- `CommentMapper` — nuovo metodo che costruisce un nodo dato il commento e le risposte già costruite (`comment/dto/mapper`)
- `CommentService` — metodo pubblico di lettura dell'albero e metodo privato ricorsivo (`comment/service`)
- `CommentController` — nuovo endpoint GET (`comment/controller`)

## Note dello sviluppatore
> Spazio tuo: scrivi qui ciò che ti eri dimenticato di dire o che cambi in corsa.
> Il file viene riletto prima di scrivere codice e queste note hanno la precedenza.
