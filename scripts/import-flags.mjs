import { mkdir, writeFile } from 'node:fs/promises';
import { createHash } from 'node:crypto';
import path from 'node:path';

const root=path.resolve(import.meta.dirname,'..');
const dataUrl='https://raw.githubusercontent.com/mledoze/countries/master/countries.json';
const flagsBase='https://raw.githubusercontent.com/lipis/flag-icons/main/flags/4x3';
const response=await fetch(dataUrl,{headers:{'User-Agent':'BrainRush-Live/1.0 data-import'}});
if(!response.ok)throw new Error(`Country dataset download failed: ${response.status}`);
const source=await response.json();
const countries=source.filter(country=>country.unMember||['PS','VA'].includes(country.cca2));
if(countries.length!==195)throw new Error(`Expected 195 sovereign states, received ${countries.length}`);

const flagDir=path.join(root,'assets','flags');
const reportDir=path.join(root,'data','reports');
const resourceDir=path.join(root,'backend','src','main','resources','data');
await Promise.all([mkdir(flagDir,{recursive:true}),mkdir(reportDir,{recursive:true}),mkdir(resourceDir,{recursive:true})]);
const easy=new Set(['US','GB','IT','FR','DE','ES','BR','AR','CA','MX','JP','CN','IN','AU','RU','ZA','KR','CH','SE','NO','NL','PT','GR','TR']);
function difficulty(country){if(easy.has(country.cca2))return 'EASY';if(country.population>30_000_000)return 'MEDIUM';if(country.population>3_000_000)return 'HARD';return 'EXPERT';}
function continent(country){return country.region==='Americas'?(country.subregion?.includes('South')?'South America':'North America'):country.region;}
function aliases(country){const values=new Set([...(country.altSpellings??[]),country.name?.official,country.translations?.ita?.official]);if(country.cca2==='PS')values.add('Palestina');if(country.cca2==='VA'){values.add('Vatican');values.add('Holy See');values.add('Santa Sede');}return [...values].filter(Boolean);}

const output=[];const failures=[];
for(const [index,country] of countries.sort((a,b)=>a.name.common.localeCompare(b.name.common)).entries()){
  const iso=country.cca2.toLowerCase();const flagResponse=await fetch(`${flagsBase}/${iso}.svg`,{headers:{'User-Agent':'BrainRush-Live/1.0 asset-import'}});
  if(!flagResponse.ok){failures.push({iso2:country.cca2,status:flagResponse.status});continue;}
  const bytes=Buffer.from(await flagResponse.arrayBuffer());await writeFile(path.join(flagDir,`${iso}.svg`),bytes);
  output.push({iso2:country.cca2,iso3:country.cca3,nameEn:country.name.common,nameIt:country.translations?.ita?.common??country.name.common,alternatives:aliases(country),continent:continent(country),capital:country.capital?.[0]??'—',difficulty:difficulty(country),verifiedAt:'2026-11-30T00:00:00Z',sha256:createHash('sha256').update(bytes).digest('hex')});
  if((index+1)%25===0)process.stdout.write(`Imported ${index+1}/195 flags\n`);
}
if(failures.length)throw new Error(`Missing flags: ${JSON.stringify(failures)}`);
await writeFile(path.join(resourceDir,'countries-195.json'),JSON.stringify(output,null,2)+'\n');
await writeFile(path.join(reportDir,'flags-report.json'),JSON.stringify({generatedAt:new Date().toISOString(),countries:output.length,flags:output.length,source:dataUrl,assetSource:'https://github.com/lipis/flag-icons',failures},null,2)+'\n');
console.log(`Completed: ${output.length} countries and ${output.length} local SVG flags.`);
