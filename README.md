# BrainRush Live

## Controllo manuale definitivo

BrainRush non cambia più gioco automaticamente. Apri `http://localhost:8080/admin`, scegli una sola modalità e premi **PLAY**. Il backend continua a generare domande esclusivamente per quella modalità finché non premi **PAUSA**, **STOP** oppure selezioni un altro gioco e premi nuovamente **PLAY**. STOP arresta il gioco ma non OBS e non la diretta YouTube.

La dashboard italiana include anteprima verticale, soluzione riservata all'amministratore, controlli del round, configurazione persistente di countdown/tolleranza/punteggi, feed delle risposte, classifica e stato OAuth YouTube. I punteggi predefiniti sono 7/5/3/1; un errore vale zero e lo stesso spettatore può riprovare.

La modalità LIVE usa `authorDetails.channelId`, `displayName` e `profileImageUrl` dell'API ufficiale. Il fallback `liveChatMessages.list` rispetta `pollingIntervalMillis`; OAuth e selezione della live non vengono riavviati quando cambia il gioco. L'integrazione reale deve essere verificata con credenziali e una live non in elenco del proprietario del canale.

BrainRush Live è una piattaforma multigioco verticale 9:16 per YouTube Live e OBS. Include `MATH_CHALLENGE`, `GUESS_THE_FLAG`, `GUESS_THE_CAREER`, `GUESS_THE_PLAYER` e `GUESS_THE_CLUB`, tutte governate dallo stesso motore server-authoritative. React visualizza snapshot versionati ricevuti via WebSocket; la modalità DEMO funziona senza credenziali Google e usa la stessa pipeline delle risposte reali.

## Avvio rapido su Windows 11

Prerequisiti: Java 21 LTS, Node.js 20+ (testato con 24), npm 10+ e connessione Internet al primo setup.

```bat
setup.bat
start-demo.bat
```

Si apre `http://localhost:8080/live`. Il pannello è su `http://localhost:8080/admin`; credenziali predefinite locali: `admin` / `change-me-before-exposing`. Modificarle in `.env` prima di qualsiasi esposizione di rete. Arresto: `stop.bat`.

## Struttura

- `backend/`: Java 21, Spring Boot 3.5, JPA, Security, STOMP WebSocket, Flyway, SQLite.
- `frontend/`: React 19, TypeScript, Vite, Tailwind CSS, Framer Motion, Lucide, Web Audio e Recharts.
- `docs/`: architettura e configurazione OBS.
- `scripts/`: sviluppo locale.
- `data/`, `logs/`, `backups/`: dati runtime ignorati da Git.

Pagine: `/live`, `/admin`, `/content`, `/leaderboard`, `/settings`, `/analytics`, `/demo`.

## Game Manager e rotazione

Nel pannello `/admin` la sezione Game Manager consente di selezionare una o più modalità, applicare la modifica al round successivo oppure immediatamente e scegliere rotazione sequenziale, casuale, a blocchi, pesata o pianificata. Il backend salva modalità, pesi, dimensione dei blocchi, timezone, schedule e intervallo anti-ripetizione in SQLite; non è necessario riavviare OBS o cambiare URL.

La configurazione predefinita dello scheduler usa `Europe/Rome` ed è compatibile con ora legale/solare tramite `ZoneId`. Lo schedule JSON accetta elementi come:

```json
[{"days":["MONDAY","TUESDAY"],"start":"08:00","end":"12:00","mode":"MATH_CHALLENGE"}]
```

La pagina `/content` mostra i conteggi effettivi di giocatori, carriere, foto, club, stemmi e bandiere. I contenuti privi di asset valido vengono esclusi automaticamente dalle modalità visive.

## Dataset e importazione

Il repository contiene attualmente:

- 195 Stati sovrani con SVG locale e risposte inglesi/italiane/alternative;
- 655 calciatori reali verificati;
- 5.358 periodi di carriera senior, inclusi prestiti e ritorni allo stesso club;
- 1.538 club nel database locale, di cui 322 con stemma locale riutilizzabile;
- 72 fotografie locali con licenza verificata. L’obiettivo di 600 foto non è ancora raggiunto.

Per rigenerare i dati:

```bat
import-flags.bat
import-football-data.bat
```

L’importatore calcistico scarica la release pubblica OpenFootballBase-Data, usa DuckDB CLI, deduplica per QID, conserva revisioni Wikipedia e produce un report in `data/reports/football-import-report.json`. Gli asset Wikimedia sono accettati soltanto con licenza esplicita compatibile; retry, backoff, hash SHA-256 e ripresa dai file già scaricati sono integrati. Vedere [docs/DATASETS.md](docs/DATASETS.md).

## Comandi manuali

```powershell
cd frontend
npm ci
npm test
npm run build

cd ..\backend
.\mvnw.cmd -Dmaven.repo.local=.m2-cache test package
java -jar target\brainrush-live-1.0.0-SNAPSHOT.jar
```

Per sviluppo simultaneo: `powershell -ExecutionPolicy Bypass -File scripts\dev.ps1`.

## Configurazione

Copiare `.env.example` in `.env`. Spring importa realmente `../.env` quando il processo parte dalla cartella `backend`, come fanno gli script. Le variabili principali sono `APP_PORT`, `DATABASE_PATH`, `GAME_MODE`, credenziali admin e variabili Google. `APP_HOST` resta `127.0.0.1` per impostazione predefinita.

Per generare una chiave AES-256 per i token OAuth:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Inserire il risultato in `TOKEN_ENCRYPTION_KEY`. Senza chiave il token rimane solo in memoria e va ripetuta l'autorizzazione dopo il riavvio.

## Google Cloud e YouTube

1. Creare un progetto in Google Cloud Console e abilitare **YouTube Data API v3**.
2. Configurare la schermata consenso OAuth e creare credenziali **Web application**.
3. Aggiungere `http://localhost:8080/api/youtube/oauth/callback` agli URI di reindirizzamento autorizzati.
4. Impostare `YOUTUBE_CLIENT_ID`, `YOUTUBE_CLIENT_SECRET`, `YOUTUBE_REDIRECT_URI` e `GAME_MODE=LIVE` in `.env`.
5. Avviare con `start.bat`, aprire l'URL restituito da `GET /api/youtube/oauth/url` come amministratore, autorizzare il canale e selezionare una live attiva tramite `GET /api/youtube/broadcasts` e `POST /api/youtube/select`.

Lo scope predefinito è `youtube.readonly`. I messaggi bot restano disabilitati. Il provider implementato usa esclusivamente `liveChatMessages.list`, rispetta `pollingIntervalMillis`, conserva `nextPageToken`, deduplica per message ID e usa backoff esponenziale con jitter per 401/403/429 e guasti temporanei. Google raccomanda `streamList`; il relativo client gRPC Java non è ancora incluso in questa release, quindi è dichiarato esplicitamente tra le limitazioni.

Ogni chiamata `liveChatMessages.list` costa 5 unità; il default Google è normalmente 10.000 unità/giorno. Non ridurre l'intervallo indicato dall'API. Le quote si azzerano a mezzanotte Pacific Time e sono visibili nella Cloud Console.

## Prima live non in elenco

Creare una live non in elenco in YouTube Studio, abilitare la chat, scegliere latenza ultra-bassa quando appropriato, collegare BrainRush, quindi configurare OBS seguendo [docs/OBS.md](docs/OBS.md). Verificare per almeno 20 round: audio, risposta durante grace period, reconnessione e corretto occultamento della soluzione.

## Motore di gioco

Stati: `WAITING → QUESTION → COUNTDOWN → GRACE_PERIOD → REVEAL → WINNER → LEADERBOARD → NEXT_ROUND`; `PAUSED` conserva la sessione. Le categorie procedurali includono addizione, sottrazione, moltiplicazione, divisione esatta, precedenza, parentesi, equazioni, numero mancante, sequenze, percentuali e logica numerica. Le domande usano una struttura AST descrittiva e non `eval()`.

Punteggio base: EASY 100, MEDIUM 150, HARD 200, EXPERT 300 XP; bonus 50/30/15 ai primi tre, streak 3/5/10, Golden ×2 e Boss ×3. I vincoli database impediscono premi doppi. Dopo una risposta errata è consentito riprovare entro la finestra e nel rispetto dell’antispam; dopo la prima risposta corretta non vengono assegnati altri punti allo stesso giocatore nel round.

## Backup e conservazione

Eseguire preferibilmente `stop.bat`, poi `backup.bat`. Il backup copia database e file WAL correlati in una cartella timestampata. Non conservare backup indefinitamente. I dati memorizzati sono channel ID, display name, risposte e metriche necessarie al gioco; non vengono memorizzati avatar o profili completi. La pulizia automatica dei messaggi elaborati è pianificata ma non ancora attiva.

## Test verificati

```text
Backend JUnit: 10 test superati
Frontend Vitest: 2 test superati
Build Vite production: superata
Verifica runtime cinque modalità: superata
Verifica visuale 1080×1920: superata
```

Coprono generazione matematica, formati numerici equivalenti, normalizzazione Unicode, accenti, comando `!answer`, errori Damerau-Levenshtein controllati, punteggi/rank/streak/moltiplicatori, rotazione a blocchi, sequenziale e schedulata e rendering degli operatori. La prova runtime ha validato tutte le cinque modalità, occultamento soluzione, asset HTTP 200, risposte corrette e rotazione completa. Il layout è stato ispezionato a 1080×1920 senza scrollbar, inclusa una carriera con 12 club.

## Risoluzione problemi

- **Porta 8080 occupata:** impostare `APP_PORT`; aggiornare URL OBS e redirect OAuth.
- **Overlay senza dati:** controllare `logs/brainrush.log` e `/actuator/health` (richiede credenziali admin).
- **Audio assente in OBS:** abilitare “Control audio via OBS” e interagire una volta con la sorgente.
- **403 YouTube:** verificare canale autorizzato, chat attiva, scope e stato della live.
- **429/quota:** attendere il backoff; non riavviare ripetutamente il polling.
- **Token non persiste:** configurare una chiave Base64 di esattamente 32 byte.

## Limitazioni note della release

- `streamList` gRPC non è ancora implementato: è attivo il fallback ufficiale `list` conforme al polling interval.
- L'interfaccia OAuth è esposta via API e documentata, ma il pulsante completo “Connect YouTube” nella UI Settings è ancora da collegare.
- I preset personalizzati, la votazione della modalità, l’Overlay Designer completo e le operazioni CRUD del Content Manager non sono ancora completi; `/content` espone oggi la dashboard sanitaria reale.
- Classifiche separate mensili/per-modalità, badge persistenti, esportazione CSV e cancellazione privacy non hanno ancora tutti gli endpoint operativi.
- Le varianti Career (progressiva, reverse, missing club, logos only), le trasformazioni fotografiche e gli eventi World Tour/Football Marathon non sono ancora implementati.
- Sono disponibili 72 fotografie locali verificate, non le 600 richieste: MediaWiki ha confermato 624 metadati compatibili ma ha limitato il download massivo con HTTP 429. Lo script riprende senza duplicare e rispetta il backoff.
- Lo storico analytics temporale non viene inventato: il grafico resta a zero finché non viene aggiunta l'aggregazione time-series.
- Non sono stati eseguiti test Playwright automatici; è stata eseguita una verifica browser equivalente a 1080×1920. Mancano test automatici completi di reconnessione WebSocket e una prova contro una live YouTube reale (richiede credenziali/canale).
- Il recupero startup chiude in sicurezza una sessione incompleta e ne crea una nuova in DEMO; non riprende a metà countdown.

## Riferimenti ufficiali

- [YouTube Live Chat list](https://developers.google.com/youtube/data/live/reference/rest/v3/liveChatMessages/list)
- [YouTube Live Chat streamList](https://developers.google.com/youtube/data/live/reference/rest/v3/liveChatMessages/streamList)
- [OAuth 2.0 per web server](https://developers.google.com/identity/protocols/oauth2/web-server)
- [Calcolo quota YouTube](https://developers.google.com/youtube/v3/determine_quota_cost)
