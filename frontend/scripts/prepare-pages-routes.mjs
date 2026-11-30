import { copyFileSync, mkdirSync } from 'node:fs'
import { resolve } from 'node:path'

const output=resolve(process.argv[2]??'../docs')
for(const route of ['live','admin']){
  const directory=resolve(output,route)
  mkdirSync(directory,{recursive:true})
  copyFileSync(resolve(output,'index.html'),resolve(directory,'index.html'))
}
