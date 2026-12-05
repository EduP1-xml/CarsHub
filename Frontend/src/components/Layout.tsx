import { Outlet } from 'react-router-dom'
import { BotaoVoltar } from './BotaoVoltar'
import { NavBar } from './NavBar'
import { useRegistrarNavegacao } from '../hooks/useNavegacao'

export function Layout() {
  useRegistrarNavegacao()
  return (
    <div className="app">
      <NavBar />
      <main className="conteudo">
        <BotaoVoltar />
        <Outlet />
      </main>
      <footer className="rodape">CarsHub</footer>
    </div>
  )
}
