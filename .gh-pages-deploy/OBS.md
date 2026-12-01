# Configurazione OBS Studio

1. Avviare BrainRush con `start-demo.bat` oppure `start.bat`.
2. Creare una scena verticale con canvas base e output **1080 × 1920**, 30 FPS.
3. Aggiungere una **Browser Source** con URL `http://localhost:8080/live`, larghezza 1080 e altezza 1920.
4. Attivare **Control audio via OBS**. Se Chromium blocca l'audio, interagire una volta con la sorgente oppure usare la proprietà OBS che consente l'audio automatico.
5. Lasciare disattivato “Shutdown source when not visible” per evitare riconnessioni non necessarie. Attivare “Refresh browser when scene becomes active” solo per diagnosi: il backend conserva comunque lo stato.
6. Per Intel Core 7 150U scegliere, se disponibile, **Intel Quick Sync H.264 (QSV)**. Usare CBR, keyframe 2 s, profilo High e bitrate coerente con le [raccomandazioni YouTube](https://support.google.com/youtube/answer/2853702).
7. In OBS, Impostazioni → Avanzate → Rete, abilitare bitrate dinamico e riconnessione automatica (ritardo 2 s, almeno 20 tentativi).

Prima di una live pubblica eseguire una live **Non in elenco** e verificare safe area, audio, latenza e chat. La latenza ultra-bassa riduce il divario tra domanda e risposte; il periodo di tolleranza del backend compensa parte della latenza residua.
