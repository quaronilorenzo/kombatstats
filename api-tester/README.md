# KombatStats API Lab

Un piccolo frontend per provare a mano gli endpoint di KombatStats senza passare da Bruno. Non fa parte dell'applicazione: vive in questa cartella, non ha dipendenze e non serve nessun build.

## Come si avvia

Serve solo Python 3. Con il backend Spring già acceso su `localhost:8080`:

```
cd api-tester
python server.py
```

Poi si apre `http://localhost:5173`.

Se il backend gira su un'altra porta o un altro host basta passare la variabile `BACKEND_URL`, e con `PORT` si cambia la porta del tester:

```
$env:BACKEND_URL = "http://localhost:9090"; python server.py
```

## Perché c'è un server Python

Il backend non ha CORS configurato, quindi una pagina aperta su un'altra origine verrebbe bloccata dal browser. Invece di toccare `SecurityConfig` per una cosa che serve solo in sviluppo, `server.py` fa due lavori: serve i file statici di `public/` e inoltra tutto quello che arriva su `/api/...` al backend, togliendo il prefisso. Per il browser è tutto sulla stessa origine e il problema sparisce.

Il proxy passa solo gli header `Content-Type`, `Authorization` e `Accept`, e restituisce status, header e body del backend così come sono. Se il backend è spento risponde 502 con un messaggio leggibile.

## Cosa si può fare

- Ogni endpoint ha il suo form, con valori di esempio già pronti. Si vede in tempo reale l'URL con i query param e il JSON che verrà inviato.
- Il JSON si può modificare a mano prima di inviarlo, ad esempio per mandare apposta un payload sbagliato e vedere come risponde `GlobalExceptionHandler`. "Rigenera dal form" lo riallinea ai campi.
- Il login salva il token. Da lì in avanti viene messo come `Authorization: Bearer` sugli endpoint protetti. Nella barra laterale si vedono id utente, ruolo e minuti alla scadenza, letti dal payload del JWT.
- Sugli endpoint protetti c'è un interruttore per non inviare il token, comodo per verificare il 401.
- Le risposte si leggono come JSON colorato, come tabella quando sono liste o pagine, oppure si guardano gli header. I ProblemDetail vengono messi in evidenza con titolo, dettaglio e type.
- Sulla paginazione a cursore c'è il pulsante "Pagina successiva", che prende il `nextCursor` dall'ultima risposta e lo usa per la chiamata dopo.
- "Copia cURL" genera il comando equivalente puntato direttamente al backend.
- Le ultime 40 richieste restano in cronologia e si riaprono con un clic. Valori dei form, token e cronologia stanno nel localStorage del browser.

`Ctrl + Invio` invia la richiesta da qualunque punto della pagina.

## Struttura

```
api-tester/
  server.py          server statico + proxy verso Spring
  public/
    index.html
    styles.css
    app.js           definizione degli endpoint e tutta la logica della pagina
```

Gli endpoint sono descritti in un array `ENDPOINTS` all'inizio di `app.js`: metodo, path, se serve il token e la lista dei campi, ognuno con nome, tipo e se va in query o nel body. Quando nel backend nasce un endpoint nuovo basta aggiungere un oggetto lì e compare nel menu con il suo form.
