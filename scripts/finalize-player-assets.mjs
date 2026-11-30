import { createHash } from 'node:crypto'
import { readFile,readdir,writeFile } from 'node:fs/promises'
import { resolve } from 'node:path'

const directory=resolve('assets/football/players')
const files=await readdir(directory)
const metadata=JSON.parse(await readFile('data/import/openfootballbase/player-assets-verified-metadata.json','utf8'))
const rows=[]
for(const row of metadata){const file=files.find(name=>name.startsWith(`${row.externalId}.`));if(!file)continue;const bytes=await readFile(resolve(directory,file));rows.push({assetKey:`player:${row.externalId}`,externalId:row.externalId,displayName:row.displayName,localPath:`/assets/football/players/${file}`,originalUrl:row.originalUrl,author:row.author,license:row.license,attribution:row.attribution,format:file.split('.').pop().toUpperCase(),sha256:createHash('sha256').update(bytes).digest('hex'),available:true})}
rows.sort((a,b)=>a.externalId.localeCompare(b.externalId))
await writeFile('backend/src/main/resources/data/player-assets.json',JSON.stringify(rows,null,2)+'\n')
console.log(`Finalized ${rows.length} licensed player photo records from local files.`)
