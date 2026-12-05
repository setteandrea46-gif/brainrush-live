# BrainRush Live

## TikTok, YouTube e controllo manuale

BrainRush non cambia più gioco automaticamente. Apri `http://localhost:8080/admin`, scegli una sola modalità e premi **PLAY**. Il backend continua a generare domande esclusivamente per quella modalità finché non premi **PAUSA**, **STOP** oppure selezioni un altro gioco e premi nuovamente **PLAY**. STOP arresta il gioco ma non OBS e non la diretta YouTube.

La dashboard italiana include anteprima verticale, soluzione riservata all'amministratore, controlli del round, piattaforma TikTok/YouTube/Demo, feed delle risposte e classifica. Ogni round usa sempre **40 secondi di risposta + 5 secondi di soluzione**, senza schermate o ritardi intermedi. I punteggi predefiniti sono 7/5/3/1; un errore vale zero e lo stesso spettatore può riprovare.

La modalità LIVE supporta due provider locali: TikFinity (`ws://127.0.0.1:21213/`) per gli eventi TikTok `chat`, e Streamer.bot (`ws://127.0.0.1:8081/`) per `YouTube.Message`. Entrambi usano la stessa pipeline transazionale di risposte, punteggi, profili, animazioni e classifica. Non servono Google Cloud né OAuth in BrainRush.

BrainRush Live è una piattaforma multigioco verticale 9:16 per YouTube Live e OBS. Include `MATH_CHALLENGE`, `GUESS_THE_FLAG`, `GUESS_THE_CAREER`, `GUESS_THE_PLAYER` e `GUESS_THE_CLUB`, tutte governate dallo stesso motore server-authoritative. React visualizza snapshot versionati ricevuti via WebSocket; la modalità DEMO resta separata dai dati reali.

## Avvio rapido su Windows 11

Prerequisiti: Java 21 LTS, Node.js 20+ (testato con 24), npm 10+ e connessione Internet al primo setup.

```bat
setup.bat
start-demo.bat
rem oppure: start-tiktok.bat / start-youtube.bat
```

Si apre `http://localhost:8080/live`. Il pannello è su `http://localhost:8080/admin`; credenziali predefinite locali: `admin` / `change-me-before-exposing`. Modificarle in `.env` prima di qualsiasi esposizione di rete. Arresto: `stop.bat`.

### Prova audio prima della diretta

Dal pannello apri **Prova audio**, oppure visita `http://localhost:8080/live?audio=setup`. Premi **Attiva e prova l’audio** per sbloccare la riproduzione nel browser e sentire due note di test. Questa scheda riproduce gli stessi eventi della partita e offre un sottofondo sintetico facoltativo. L’URL della sorgente video rimane `/live?output=tiktok`.

In LIVE Studio tieni silenziati microfono e audio generale del PC. Se la sorgente Link porta già l’audio nel mixer, chiudi la scheda di prova. Se non lo porta, puoi usare la scheda di prova con una cattura audio dedicata all’applicazione, se disponibile nella tua configurazione. In quel caso usa un browser riservato al gioco e verifica nel mixer che il livello si muova durante le due note, prima di trasmettere.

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

### TikFinity e TikTok LIVE Studio

1. Installa e avvia l'app desktop TikFinity, configura il tuo `@handle` TikTok e collegala alla diretta già avviata.
2. Lascia attiva l'Event API locale sulla porta predefinita `21213`.
3. Esegui `start-tiktok.bat`, apri `/admin`, seleziona **TikTok** e premi **Connetti TikFinity**.
4. La dashboard distingue **WebSocket connesso** da **chat verificata**: il secondo indicatore diventa attivo soltanto dopo un vero commento `chat`.
5. Seleziona un gioco e premi PLAY.
6. Nella dashboard premi **Copia link TikTok LIVE Studio**. BrainRush avvia un Quick Tunnel gratuito, verifica l'URL HTTPS e lo copia negli appunti.
7. In TikTok LIVE Studio aggiungi una sorgente **Link**, imposta la risoluzione personalizzata **1080×1920** e incolla l'URL `https://…trycloudflare.com/live?output=tiktok` copiato. Ripristina dimensioni e trasformazione della sorgente, senza ingrandimenti manuali: il renderer dedicato produce già un canvas nativo 1080×1920. Non usare l'indirizzo GitHub Pages: quello è soltanto l'anteprima statica.

Il parametro `output=tiktok` attiva un renderer dedicato a TikTok LIVE Studio: tutte le misure sono riferite a un canvas logico fisso 1080×1920 e l'intero canvas viene ridimensionato uniformemente quando la sorgente ha dimensioni diverse. La normale pagina `/live` mantiene invece il layout adattivo destinato a browser e telefono. Per una verifica temporanea del browser integrato si può aggiungere `&debug=layout` al link: appariranno viewport effettiva, device pixel ratio, canvas, fattore di scala e dimensioni della domanda. Rimuovere `debug=layout` prima della diretta.

TikTok LIVE Studio 1.40.2 rifiuta l'origine HTTP locale nel campo Link. BrainRush mantiene quindi due origini separate: `127.0.0.1:8080` per dashboard e controlli locali, `127.0.0.1:8090` per il gateway pubblico filtrato. Cloudflare espone esclusivamente la seconda porta tramite HTTPS. Il gateway accetta soltanto `GET/HEAD` per `/live`, asset statici, `/api/public/snapshot`, `/api/public/leaderboard` e handshake WebSocket `/ws`; ogni dashboard, endpoint amministrativo, comando o soluzione non ancora rivelata restituisce 404.

Il socket è configurabile con `TIKFINITY_WS_URL`. BrainRush legge soltanto gli eventi `chat`: regali, like, follow e subscribe non sono risposte. Il payload documentato da TikFinity è `{ "event": "chat", "data": {...} }`; ID, username, nickname, foto, commento, message ID e timestamp vengono usati quando forniti. Le classifiche TikTok, YouTube e Demo restano separate per piattaforma e ID stabile.

TikFinity deve essere in esecuzione sullo stesso PC. Un WebSocket aperto non prova da solo che TikFinity sia collegato a una LIVE: verifica l'indicatore dei commenti con un messaggio reale. Il [Quick Tunnel di Cloudflare](https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/) non richiede account o dominio, [supporta WebSocket](https://developers.cloudflare.com/cloudflare-one/faq/cloudflare-tunnels-faq/), ha un massimo documentato di 200 richieste contemporanee e non offre SLA; l'indirizzo cambia quando il tunnel viene riavviato. BrainRush non estrae chiavi streaming e non avvia automaticamente una trasmissione pubblica.

### Matematica e timer

Math Challenge genera espressioni di calcolo mentale con precedenze, operatori combinati, divisioni esatte, parentesi, parentesi annidate semplici, percentuali, potenze, radici esatte, equazioni, numeri mancanti, sequenze e scorciatoie di calcolo. MEDIUM è il livello predefinito. Il risultato viene costruito insieme all'espressione tramite dati strutturati, senza `eval`.

Copiare `.env.example` in `.env`. Spring importa realmente `../.env` quando il processo parte dalla cartella `backend`, come fanno gli script. Le variabili principali sono `APP_PORT`, `DATABASE_PATH`, `GAME_MODE`, credenziali admin e `STREAMERBOT_WS_URL`. `APP_HOST` resta `127.0.0.1` per impostazione predefinita.

Per generare una chiave AES-256 per i token OAuth:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Inserire il risultato in `TOKEN_ENCRYPTION_KEY`. Senza chiave il token rimane solo in memoria e va ripetuta l'autorizzazione dopo il riavvio.

## Streamer.bot e chat YouTube

1. Collegare il canale YouTube in Streamer.bot.
2. Avviare il server WebSocket di Streamer.bot su `ws://127.0.0.1:8081/`; l'autenticazione può restare disabilitata perché il servizio ascolta soltanto in locale.
3. Avviare BrainRush con `start.bat`: lo script imposta `GAME_MODE=LIVE` e l'indirizzo WebSocket.
4. Aprire `/admin` e verificare lo stato **CONNESSO · YOUTUBE.MESSAGE**. I pulsanti consentono connessione, riconnessione e disconnessione; gli ultimi messaggi ricevuti sono visibili nello stesso riquadro.

BrainRush invia la richiesta WebSocket `Subscribe` per la categoria `YouTube` e l'evento `Message`, effettua riconnessione automatica con backoff e conserva al massimo 30 messaggi nella memoria della dashboard. La deduplicazione persistente continua a usare l'`eventId` originale.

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
- **Streamer.bot disconnesso:** verificare che Streamer.bot sia aperto e che il server WebSocket ascolti su `127.0.0.1:8081`.
- **Nessun messaggio:** verificare che la diretta sia monitorata da Streamer.bot e che la chat YouTube sia abilitata.

## Limitazioni note della release

- I preset personalizzati, la votazione della modalità, l’Overlay Designer completo e le operazioni CRUD del Content Manager non sono ancora completi; `/content` espone oggi la dashboard sanitaria reale.
- Classifiche separate mensili/per-modalità, badge persistenti, esportazione CSV e cancellazione privacy non hanno ancora tutti gli endpoint operativi.
- Le varianti Career (progressiva, reverse, missing club, logos only), le trasformazioni fotografiche e gli eventi World Tour/Football Marathon non sono ancora implementati.
- Sono disponibili 72 fotografie locali verificate, non le 600 richieste: MediaWiki ha confermato 624 metadati compatibili ma ha limitato il download massivo con HTTP 429. Lo script riprende senza duplicare e rispetta il backoff.
- Lo storico analytics temporale non viene inventato: il grafico resta a zero finché non viene aggiunta l'aggregazione time-series.
- Non sono stati eseguiti test Playwright automatici; è stata eseguita una verifica browser equivalente a 1080×1920. Mancano test automatici completi di reconnessione WebSocket e una prova contro una live YouTube reale (richiede credenziali/canale).
- Il recupero startup chiude in sicurezza una sessione incompleta e ne crea una nuova in DEMO; non riprende a metà countdown.

## Riferimenti ufficiali

- [Streamer.bot WebSocket Subscribe](https://docs.streamer.bot/api/websocket/requests/subscribe)
- [Evento YouTube.Message](https://docs.streamer.bot/api/websocket/events/youtube/message)
