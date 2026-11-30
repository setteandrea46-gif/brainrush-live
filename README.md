# BrainRush Live

BrainRush Live è un gioco matematico verticale 9:16 per YouTube Live e OBS. Il backend Java è l'unica autorità per round, finestre temporali, soluzioni e punteggi; React visualizza snapshot versionati ricevuti via WebSocket. La modalità DEMO funziona senza credenziali Google e usa la stessa pipeline delle risposte reali.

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

Pagine: `/live`, `/admin`, `/leaderboard`, `/settings`, `/analytics`, `/demo`.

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

Punteggio: 100 XP corretti, bonus 50/30/15 ai primi tre, streak 3/5/10, Golden ×2, Boss ×3 e bonus Expert. I vincoli database impediscono premi doppi anche con consegne concorrenti.

## Backup e conservazione

Eseguire preferibilmente `stop.bat`, poi `backup.bat`. Il backup copia database e file WAL correlati in una cartella timestampata. Non conservare backup indefinitamente. I dati memorizzati sono channel ID, display name, risposte e metriche necessarie al gioco; non vengono memorizzati avatar o profili completi. La pulizia automatica dei messaggi elaborati è pianificata ma non ancora attiva.

## Test verificati

```text
Backend JUnit: 6 test superati
Frontend Vitest: 2 test superati
Build Vite production: superata
```

Coprono generazione per tutte le categorie, non ripetizione immediata, formati numerici equivalenti, rifiuto del testo conversazionale, comando `!answer`, punteggi/rank/streak/moltiplicatori e rendering degli operatori. Vedere la sezione limitazioni per i test ancora mancanti.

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
- Classifiche giornaliera/settimanale, badge persistenti, esportazione CSV, restore configurazioni e cancellazione privacy sono presenti nel modello/UI ma non hanno ancora tutti gli endpoint operativi.
- Lo storico analytics temporale non viene inventato: il grafico resta a zero finché non viene aggiunta l'aggregazione time-series.
- Non sono stati ancora eseguiti Playwright, test di reconnessione WebSocket, recovery da crash o test contro una live YouTube reale (richiedono credenziali/canale).
- Il recupero startup chiude in sicurezza una sessione incompleta e ne crea una nuova in DEMO; non riprende a metà countdown.

## Riferimenti ufficiali

- [YouTube Live Chat list](https://developers.google.com/youtube/data/live/reference/rest/v3/liveChatMessages/list)
- [YouTube Live Chat streamList](https://developers.google.com/youtube/data/live/reference/rest/v3/liveChatMessages/streamList)
- [OAuth 2.0 per web server](https://developers.google.com/identity/protocols/oauth2/web-server)
- [Calcolo quota YouTube](https://developers.google.com/youtube/v3/determine_quota_cost)
