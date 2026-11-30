import { cpSync, existsSync, mkdirSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const source = resolve(here, '../../assets')
const target = resolve(here, '../dist/assets')

if (!existsSync(source)) throw new Error(`Shared assets directory is missing: ${source}`)
mkdirSync(target, { recursive: true })
cpSync(source, target, { recursive: true, force: true })
console.log(`Copied shared broadcast assets to ${target}`)
