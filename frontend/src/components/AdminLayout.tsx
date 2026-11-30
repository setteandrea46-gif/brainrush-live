import type { ReactNode } from 'react'
import { BarChart3,Database,Gamepad2,Settings,Trophy,Radio,FlaskConical } from 'lucide-react'
import { Logo } from './Logo'
const links=[['/admin','Control room',Gamepad2],['/content','Content manager',Database],['/leaderboard','Leaderboard',Trophy],['/analytics','Analytics',BarChart3],['/settings','Settings',Settings],['/demo','Demo lab',FlaskConical],['/live','Live overlay',Radio]] as const
export function AdminLayout({title,subtitle,children}: {title:string;subtitle:string;children:ReactNode}){
  return <div className="app-shell"><aside className="sidebar"><Logo/><nav>{links.map(([href,label,Icon])=><a className={location.pathname===href?'active':''} href={href} key={href}><Icon size={18}/>{label}</a>)}</nav><div className="sidebar-foot"><span className="signal-dot"/>Local service</div></aside><main className="admin-main"><header className="page-head"><div><p className="eyebrow">BRAINRUSH STUDIO</p><h1>{title}</h1><p>{subtitle}</p></div><a className="button ghost" href="/live" target="_blank"><Radio size={17}/>Open overlay</a></header>{children}</main></div>
}
