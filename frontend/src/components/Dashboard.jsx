import { formatarMoeda, formatarNumero, formatarPercentual } from '../formatadores.js'

// Mostra os indicadores vindos de GET /dashboard em cartões
export default function Dashboard({ dados }) {
  if (!dados) return null

  const indicadores = [
    { titulo: 'Total de Licenças', valor: formatarNumero(dados.totalLicencas) },
    { titulo: 'Total Contratado', valor: formatarNumero(dados.totalContratado) },
    { titulo: 'Total Utilizado', valor: formatarNumero(dados.totalUtilizado) },
    { titulo: 'Ocupação', valor: formatarPercentual(dados.percentualOcupacao) },
    { titulo: 'Custo Mensal', valor: formatarMoeda(dados.custoMensalTotal) },
  ]

  return (
    <section>
      <h2>Dashboard</h2>
      <div className="cards">
        {indicadores.map((item) => (
          <div className="card" key={item.titulo}>
            <span className="card-titulo">{item.titulo}</span>
            <strong className="card-valor">{item.valor}</strong>
          </div>
        ))}
      </div>
    </section>
  )
}
