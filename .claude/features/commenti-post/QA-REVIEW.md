# QA Review — Commenti sui post (POST /comments/addcomment)

**Branch / commit:** `35809aa` (prima dei commenti) → `463f2aa` + modifiche non committate su `main`   **Data:** 2026-12-12
**Verdetto:** pronta al rilascio (aggiornamento del 2026-12-12) — il padre non valido ora viene rifiutato con 404/400 e la suite è tutta verde. Restano solo note minori.

## In breve
La feature aggiunge la tabella `comments` con self-reference (`parent_comment_id`), l'entità `Comment`, DTO, mapper MapStruct e l'endpoint `POST /comments/addcomment`. L'ultima modifica aggiunge in `CommentService.addComment` il controllo che il commento padre appartenga allo stesso post. Il controllo fa il suo lavoro (il commento non viene più agganciato a un padre di un altro post), ma invece di rifiutare la richiesta la trasforma in un commento di primo livello. È il rischio principale.

## Cosa è stato verificato
Prove eseguite con un test di integrazione temporaneo (MockMvc + Testcontainers, token JWT reale), poi rimosso dal repository.

- Build e suite esistente: alla prima passata 1 failure + 1 error in `JwtServiceTest.shouldThrowIllegalArgument_whenRoleIsMissing` e `JwtAuthenticationIntegrationTests.getProtected`, già presenti sul commit `35809aa` (token senza claim `Role` → `NullPointerException` in `JwtService.extractAuthenticatedUser`, non intercettata dal filtro). Dopo la correzione in `JwtService`: 269 test della suite, 0 failure, 0 error, 3 skipped (*verificato*).
- Commento di primo livello → 201, `parentCommentId: null`, riga salvata (*verificato*)
- Risposta a un commento dello stesso post → 201, `parentCommentId` valorizzato (*verificato*)
- Risposta a una risposta (secondo livello) → 201, albero corretto (*verificato*)
- **Padre appartenente a un altro post** → 201, salvato con `parentCommentId: null` (*verificato*)
- **Padre inesistente (id 999999)** → 201, salvato con `parentCommentId: null` (*verificato*)
- Post inesistente → 404 `post-not-found`, nessuna riga salvata (*verificato*)
- `postId` mancante → 400 `postId is mandatory` (*verificato*)
- `body` composto solo da spazi → 400 (*verificato*)
- Senza token → 401 (*verificato*)
- `authorId` falso nel body → ignorato, l'autore è quello del token (*verificato*)
- Cancellazione del padre a livello DB → la risposta viene cancellata a cascata (*verificato*)

## Dove è stabile
- **Autore dal token**: non è falsificabile dal body, il campo extra viene ignorato. Basato sulla prova con `authorId` inventato.
- **Validazione dell'input**: `@RequestBody @Valid` funziona, i messaggi passano dal `GlobalExceptionHandler` esistente con `ProblemDetail` coerente con il resto dell'API.
- **Post inesistente**: `PostService.getPostById` lancia, la transazione si chiude, 404 pulito.
- **Integrità a livello DB**: le tre foreign key e il `CASCADE` fanno quello che promettono; un commento non può puntare a un padre inesistente nemmeno inserendo a mano.

## Dove potrebbe rompersi
- **[RISOLTO] Padre non valido accettato in silenzio** — prima: gravità media. Ora `CommentService.addComment` lancia `CommentNotFoundException` (404, `comment-not-found`) se il padre non esiste e `ParentCommentPostMismatchException` (400, `parent-comment-post-mismatch`) se appartiene a un altro post. Riverificato: padre inesistente → 404, padre su altro post → 400, in entrambi i casi nessuna riga salvata; risposta valida e commento di primo livello → 201 (*verificato*). Descrizione originale:
  - Dove: `CommentService.addComment`, blocco `if (commentRequest.parentCommentId() != null)`
  - Meccanismo: i due `if` annidati (`isPresent()` e `Objects.equals` sui post) non hanno un ramo `else`. Quando la condizione è falsa il codice prosegue, `parent` resta null e il commento viene salvato come radice.
  - Scenario: il client risponde al commento 2 del post B dicendo `postId` = A, oppure a un commento appena cancellato. Riceve 201, mostra la risposta all'utente come "risposta a…", ma nel database è un commento di primo livello. Il client non ha modo di accorgersene se non confrontando `parentCommentId` della risposta con quello mandato. Lo stesso vale per un id di padre sbagliato per errore.
  - Atteso più ragionevole: 404 per padre inesistente, 400 (o 409) per padre su un altro post, come già accade per il post inesistente.

- **Nessun limite di profondità** — gravità: bassa — solidità: dedotto dal codice
  - Dove: schema `comments` e `addComment`
  - Meccanismo: si può rispondere a qualsiasi livello. Non è un difetto oggi (non c'è ancora la lettura ad albero), ma quando arriverà la query ricorsiva o la ricostruzione in Java, catene molto profonde costeranno di più e saranno difficili da mostrare in UI. Decisione da prendere prima di scrivere la lettura.

- **Lazy loading su `parent.getPost()`** — gravità: bassa — solidità: dedotto dal codice
  - Dove: `Objects.equals(parentComment.get().getPost().getId(), ...)`
  - Meccanismo: funziona perché il metodo è `@Transactional` e Hibernate restituisce l'id dal proxy senza query aggiuntive. Se un giorno il controllo venisse spostato fuori dalla transazione o in un metodo non transazionale, `getPost()` resterebbe comunque sicuro solo per l'id; qualsiasi altro campo darebbe `LazyInitializationException`.

## Cose importanti da sapere
- La risposta 201 contiene `parentCommentId`: è l'unico segnale per il client che il padre è stato scartato. Finché il comportamento silenzioso resta, va documentato.
- Il percorso è `/comments/addcomment` (verbo nel path), coerente con `/posts/...` esistenti ma non REST-standard; meglio decidere ora se restare così, prima che ci siano client.
- `CommentService` ha campi non `final` e import inutilizzati (`PostRequest`, `ResponseEntity`, `AuthenticationPrincipal`, `Autowired`); `CommentRepository` importa `Optional` senza usarlo; `CommentController` usa ancora `@Autowired` sul campo. Non rompono niente ma il resto del progetto usa iniezione da costruttore con `final`.
- Cancellare un utente cancella a cascata tutti i suoi commenti **e tutte le risposte degli altri utenti sotto di essi**. È coerente con lo schema scelto, ma è una perdita di dati altrui da tenere presente.

## Test che mancano
Nessun test automatico copre i commenti. Varrebbe la pena aggiungere, come integrazione su `/comments/addcomment`:
- commento di primo livello e risposta allo stesso post (201, `parentCommentId` corretto);
- padre su un altro post e padre inesistente (oggi 201 con padre null: il test fisserebbe il comportamento scelto);
- post inesistente (404), `postId` mancante e body vuoto (400), nessun token (401);
- `authorId` nel body ignorato.
E come unit test di `CommentService`: che `commentRepository.save` non venga chiamato quando il post non esiste.

## Non verificato
- Concorrenza: un padre cancellato tra il `findById` e il `save`. Il DB rifiuterebbe con violazione di FK, probabilmente un 500; non provato.
- Prestazioni con molti commenti: non rilevante finché non esiste la lettura.

## Note dello sviluppatore
> Spazio tuo: risposte, contestazioni, cose che il QA non poteva sapere.
> Quando la recensione viene aggiornata, questa sezione resta com'è.
