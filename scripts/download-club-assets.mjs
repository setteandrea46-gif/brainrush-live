import { createHash } from 'node:crypto'
import { existsSync } from 'node:fs'
import { mkdir, readFile, writeFile } from 'node:fs/promises'
import { resolve } from 'node:path'

const source=JSON.parse(await readFile('data/import/openfootballbase/club-assets-source.json','utf8'))
const outputDir=resolve('assets/football/clubs')
await mkdir(outputDir,{recursive:true})
let existing=[]
try{existing=JSON.parse(await readFile('backend/src/main/resources/data/club-assets.json','utf8'))}catch{}
const successful=existing.filter(row=>existsSync(resolve(`.${row.localPath}`)))
const completed=new Set(successful.map(row=>row.externalId))
let cursor=0

const delay=ms=>new Promise(resolveDelay=>setTimeout(resolveDelay,ms))
async function fetchWithBackoff(url){
  for(let attempt=0;attempt<5;attempt++){
    const response=await fetch(url,{headers:{'User-Agent':'BrainRush-Live/1.0 (local educational live-game asset importer)'}})
    if(response.status!==429&&response.status<500)return response
    const retryAfter=Number(response.headers.get('retry-after'))
    await delay((Number.isFinite(retryAfter)&&retryAfter>0?retryAfter*1000:1000*(2**attempt))+Math.floor(Math.random()*350))
  }
  throw new Error('Retry limit reached')
}

async function worker(){
  while(cursor<source.length&&successful.length<320){
    const row=source[cursor++];if(completed.has(row.externalId))continue
    try{
      const response=await fetchWithBackoff(row.originalUrl)
      if(!response.ok)throw new Error(`HTTP ${response.status}`)
      const type=response.headers.get('content-type')||''
      if(!type.startsWith('image/'))throw new Error(`Unexpected content type ${type}`)
      const bytes=Buffer.from(await response.arrayBuffer())
      if(bytes.length<100)throw new Error('Empty image')
      const file=`${row.externalId}.png`
      await writeFile(resolve(outputDir,file),bytes)
      successful.push({assetKey:`club:${row.externalId}`,externalId:row.externalId,clubName:row.clubName,country:row.country,league:row.league,sourceUrl:row.sourceUrl,localPath:`/assets/football/clubs/${file}`,originalUrl:row.originalUrl,attributionUrl:row.attributionUrl,license:row.license,format:'PNG',sha256:createHash('sha256').update(bytes).digest('hex'),available:true})
      completed.add(row.externalId)
    }catch(error){process.stderr.write(`Skipped ${row.externalId}: ${error.message}\n`)}
  }
}
await Promise.all(Array.from({length:3},worker))
successful.sort((a,b)=>a.externalId.localeCompare(b.externalId))
await writeFile('backend/src/main/resources/data/club-assets.json',JSON.stringify(successful,null,2)+'\n')
console.log(`Downloaded and verified ${successful.length} licensed club crests.`)
