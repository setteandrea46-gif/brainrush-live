import type { ReactNode } from 'react'
import { BarChart3,Database,Gamepad2,Settings,Trophy,Radio,FlaskConical,Users,Palette,ScrollText,Youtube } from 'lucide-react'
import { Logo } from './Logo'
const links=[['/admin','Dashboard',Gamepad2],['/admin#modalita','Modalità di gioco',FlaskConical],['/admin#youtube','YouTube',Youtube],['/leaderboard','Giocatori',Users],['/leaderboard','Classifiche',Trophy],['/content','Database contenuti',Database],['/settings','Personalizzazione grafica',Palette],['/settings','Impostazioni',Settings],['/analytics','Statistiche',BarChart3],['/admin#log','Log',ScrollText],['/live','Overlay live',Radio]] as const
export function AdminLayout({title,subtitle,children}: {title:string;subtitle:string;children:ReactNode}){
  return <div className="app-shell"><aside className="sidebar"><Logo/><nav>{links.map(([href,label,Icon],i)=><a className={location.pathname===href&&i===0?'active':''} href={href} key={`${href}-${label}`}><Icon size={18}/>{label}</a>)}</nav><div className="sidebar-foot"><span className="signal-dot"/>Servizio locale</div></aside><main className="admin-main"><header className="page-head"><div><p className="eyebrow">BRAINRUSH STUDIO</p><h1>{title}</h1><p>{subtitle}</p></div><a className="button ghost" href="/live" target="_blank"><Radio size={17}/>Apri overlay</a></header>{children}</main></div>
}
