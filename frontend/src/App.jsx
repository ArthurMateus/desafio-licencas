import { useEffect, useState } from 'react'
import { buscarDashboard, listarLicencas, excluirLicenca } from './api.js'
import Dashboard from './components/Dashboard.jsx'
import ListaLicencas from './components/ListaLicencas.jsx'
import FormularioLicenca from './components/FormularioLicenca.jsx'

// Componente principal: guarda os dados (estado) e os repassa aos filhos por "props".
// Cada componente React é só uma função que devolve o HTML (JSX) da tela.
export default function App() {
  // useState: uma variável que, ao mudar, faz o React redesenhar a tela.
  // [valor, funçãoQueAltera] = useState(valorInicial)
  const [dashboard, setDashboard] = useState(null)
  const [licencas, setLicencas] = useState([])
  const [licencaEmEdicao, setLicencaEmEdicao] = useState(null)
  const [busca, setBusca] = useState('')
  const [erro, setErro] = useState('')

  // Busca dashboard e lista ao mesmo tempo (Promise.all ≈ asyncio.gather).
  // Chamada ao abrir a página, ao buscar e depois de cada alteração.
  async function carregarDados(nome = busca) {
    try {
      const [dadosDashboard, dadosLicencas] = await Promise.all([
        buscarDashboard(),
        listarLicencas(nome.trim()),
      ])
      setDashboard(dadosDashboard)
      setLicencas(dadosLicencas)
      setErro('')
    } catch (e) {
      setErro(e.message)
    }
  }

  // useEffect com [] roda uma única vez, quando o componente aparece na tela
  useEffect(() => {
    carregarDados()
  }, [])

  async function handleExcluir(licenca) {
    if (!window.confirm(`Excluir a licença "${licenca.nomeSoftware}"?`)) return
    try {
      await excluirLicenca(licenca.id)
      // Se a licença excluída estava aberta no formulário, fecha a edição
      if (licencaEmEdicao?.id === licenca.id) setLicencaEmEdicao(null)
      await carregarDados()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function handleSalvo() {
    setLicencaEmEdicao(null)
    await carregarDados()
  }

  function handleBuscar(evento) {
    evento.preventDefault() // impede o navegador de recarregar a página
    carregarDados(busca)
  }

  function handleLimparBusca() {
    setBusca('')
    carregarDados('')
  }

  return (
    <main className="container">
      <h1>Controle de Licenças de Software</h1>

      {/* "condição && <elemento>": só mostra o alerta se houver erro */}
      {erro && <div className="alerta">{erro}</div>}

      <Dashboard dados={dashboard} />

      <FormularioLicenca
        licencaEmEdicao={licencaEmEdicao}
        onSalvo={handleSalvo}
        onCancelar={() => setLicencaEmEdicao(null)}
      />

      <ListaLicencas
        licencas={licencas}
        busca={busca}
        onBuscaChange={setBusca}
        onBuscar={handleBuscar}
        onLimparBusca={handleLimparBusca}
        onEditar={setLicencaEmEdicao}
        onExcluir={handleExcluir}
      />
    </main>
  )
}
