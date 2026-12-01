# Dataset multigioco

## Inventario verificato

Il report generato è `data/reports/football-import-report.json`. Alla verifica del 30 novembre 2026 il seed contiene 655 calciatori, 5.358 periodi di carriera e 1.503 club collegati alle carriere. Il database aggiunge 35 club visivi, per un totale runtime di 1.538. Gli asset locali sono 322 stemmi, 72 fotografie e 195 bandiere.

Un record calcistico è considerato verificato soltanto quando possiede QID, nome, almeno due periodi di carriera e una revisione Wikipedia tracciata dalla fonte. Le carriere conservano ordine, anni, prestito, presenze e gol solo quando presenti nella fonte. Periodi ripetuti nello stesso club non vengono uniti.

## Fonti e licenze

- OpenFootballBase-Data 1.26.0: dati derivati da Wikipedia CC BY-SA 4.0 e Wikidata CC0; release e manifest vengono conservati nella cache locale ignorata da Git.
- `mledoze/countries`: metadati geografici ODbL 1.0.
- `lipis/flag-icons`: SVG con licenza MIT.
- Wikimedia/MediaWiki: ogni fotografia e stemma conserva URL, licenza, autore/attribuzione quando disponibili e SHA-256. `Fair use`, `unknown` e licenze non compatibili vengono escluse.

## Aggiornamento idempotente

`import-flags.bat` rigenera i 195 Stati e verifica che il conteggio sia esatto. `import-football-data.bat` scarica release e DuckDB solo se mancanti, rigenera i seed, scarica asset con backoff e riutilizza i file già presenti. L’avvio Spring inserisce i seed soltanto quando le tabelle sono vuote e collega gli asset per chiave univoca.

Per completare gradualmente le fotografie dopo un rate limit:

```powershell
node scripts/download-player-assets.mjs
node scripts/finalize-player-assets.mjs
```

Riavviare poi l’applicazione affinché i nuovi metadati vengano collegati. Non ridurre i ritardi o aggirare HTTP 429.
