import { createHash } from 'node:crypto'
import { mkdir, readFile, readdir, writeFile } from 'node:fs/promises'
import { resolve } from 'node:path'

const candidates=JSON.parse(await readFile('data/import/openfootballbase/player-assets-source.json','utf8'))
const outputDir=resolve('assets/football/players');await mkdir(outputDir,{recursive:true})
const delay=ms=>new Promise(done=>setTimeout(done,ms))
async function fetchWithBackoff(url){for(let attempt=0;attempt<6;attempt++){try{const response=await fetch(url,{headers:{'User-Agent':'BrainRush-Live/1.0 (licensed MediaWiki asset verifier; contact: local application)'},signal:AbortSignal.timeout(20000)});if(response.status!==429&&response.status<500)return response;const retryAfter=Number(response.headers.get('retry-after'));await delay((Number.isFinite(retryAfter)&&retryAfter>0?retryAfter*1000:1500*(2**attempt))+Math.floor(Math.random()*400))}catch(error){if(attempt===5)throw error;await delay(1000*(attempt+1))}}throw new Error('MediaWiki retry limit reached')}
const normalized=value=>decodeURIComponent(value).replaceAll('_',' ').trim().toLowerCase()
const stripHtml=value=>(value||'').replace(/<[^>]*>/g,' ').replace(/&nbsp;/g,' ').replace(/&amp;/g,'&').replace(/\s+/g,' ').trim()
const compatible=value=>{const license=(value||'').toLowerCase();return license.startsWith('cc ')||license.startsWith('cc-')||license.includes('creative commons')||license.includes('public domain')||license==='pd'||license.includes('cc0')||license.includes('gfdl')}
const groups=new Map()
for(const row of candidates){const page=new URL(row.photoPage);const title=decodeURIComponent(page.pathname.replace(/^\/wiki\//,''));const key=page.origin;if(!groups.has(key))groups.set(key,[]);groups.get(key).push({...row,title})}
const metadata=[]
for(const [origin,rows] of groups){
  for(let offset=0;offset<rows.length;offset+=20){
    const batch=rows.slice(offset,offset+20),byTitle=new Map(batch.map(row=>[normalized(row.title),row]))
    const params=new URLSearchParams({action:'query',format:'json',formatversion:'2',origin:'*',redirects:'1',prop:'imageinfo',iiprop:'url|size|mime|extmetadata',iiurlwidth:'300',titles:batch.map(row=>row.title).join('|')})
    const response=await fetchWithBackoff(`${origin}/w/api.php?${params}`)
    if(!response.ok)throw new Error(`MediaWiki metadata HTTP ${response.status}`)
    const result=await response.json()
    for(const redirect of result.query?.redirects||[]){const row=byTitle.get(normalized(redirect.from));if(row)byTitle.set(normalized(redirect.to),row)}
    for(const page of result.query?.pages||[]){const row=byTitle.get(normalized(page.title)),info=page.imageinfo?.[0];if(!row||!info)continue;const ext=info.extmetadata||{},license=ext.LicenseShortName?.value||ext.UsageTerms?.value||'';if(!compatible(license)||!info.thumburl?.includes('/thumb/'))continue;metadata.push({...row,downloadUrl:info.thumburl,fullUrl:info.url,originalUrl:info.descriptionurl||info.url,width:info.width,height:info.height,license,author:stripHtml(ext.Artist?.value),attribution:stripHtml(ext.Credit?.value),mime:info.thumbmime||info.mime})}
    process.stdout.write(`Verified metadata ${Math.min(offset+20,rows.length)}/${rows.length}\r`)
    await delay(180)
  }
}
process.stdout.write('\n')
await writeFile('data/import/openfootballbase/player-assets-verified-metadata.json',JSON.stringify(metadata,null,2)+'\n')
if(process.env.PLAYER_ASSET_METADATA_ONLY==='true'){console.log(`Saved ${metadata.length} compatible photo metadata records.`);process.exit(0)}
const existingFiles=await readdir(outputDir),results=[],pending=[]
const record=(row,file,bytes)=>({assetKey:`player:${row.externalId}`,externalId:row.externalId,displayName:row.displayName,localPath:`/assets/football/players/${file}`,originalUrl:row.originalUrl,author:row.author,license:row.license,attribution:row.attribution,format:file.split('.').pop().toUpperCase(),sha256:createHash('sha256').update(bytes).digest('hex'),available:true})
for(const row of metadata){const file=existingFiles.find(name=>name.startsWith(`${row.externalId}.`));if(file){const bytes=await readFile(resolve(outputDir,file));results.push(record(row,file,bytes))}else pending.push(row)}
let cursor=0
async function worker(){while(cursor<pending.length){const row=pending[cursor++];try{const response=await fetchWithBackoff(row.downloadUrl);if(!response.ok)throw new Error(`HTTP ${response.status}`);const bytes=Buffer.from(await response.arrayBuffer());if(bytes.length<500)throw new Error('Empty image');const mime=response.headers.get('content-type')||row.mime||'image/jpeg';const extension=mime.includes('png')?'png':mime.includes('webp')?'webp':'jpg';const file=`${row.externalId}.${extension}`;await writeFile(resolve(outputDir,file),bytes);results.push(record(row,file,bytes));if(results.length%25===0)process.stdout.write(`Downloaded ${results.length}/${metadata.length}\r`);await delay(150)}catch(error){process.stderr.write(`Skipped player ${row.externalId}: ${error.message}\n`)}}}
await worker();results.sort((a,b)=>a.externalId.localeCompare(b.externalId))
await writeFile('backend/src/main/resources/data/player-assets.json',JSON.stringify(results,null,2)+'\n')
console.log(`Verified metadata for ${metadata.length}; downloaded ${results.length} licensed player photos.`)
