import { formatarMoeda, formatarNumero, formatarPercentual } from '../formatadores.js'

// Tabela com as licenças vindas de GET /licencas, com a busca por nome.
// Este componente não guarda estado: recebe tudo do App por props e avisa o App
// pelas funções on... quando o usuário clica em algo.
export default function ListaLicencas({
  licencas, busca, onBuscaChange, onBuscar, onLimparBusca, onEditar, onExcluir,
}) {
  return (
    <section>
      <h2>Licenças</h2>

      <form className="busca" onSubmit={onBuscar}>
        <input
          placeholder="Buscar por nome do software"
          value={busca}
          onChange={(e) => onBuscaChange(e.target.value)}
        />
        <button type="submit">Buscar</button>
        {busca && <button type="button" onClick={onLimparBusca}>Limpar</button>}
      </form>

      {licencas.length === 0 ? (
        <p>{busca ? 'Nenhuma licença encontrada.' : 'Nenhuma licença cadastrada.'}</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Software</th>
              <th>Contratadas</th>
              <th>Utilizadas</th>
              <th>Ocupação</th>
              <th>Valor Mensal</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {/* map transforma cada licença numa linha, como uma list comprehension.
                O "key" ajuda o React a saber qual linha mudou. */}
            {licencas.map((licenca) => (
              <tr key={licenca.id}>
                <td>{licenca.nomeSoftware}</td>
                <td>{formatarNumero(licenca.quantidadeContratada)}</td>
                <td>{formatarNumero(licenca.quantidadeUtilizada)}</td>
                <td>{formatarPercentual(licenca.percentualOcupacao)}</td>
                <td>{formatarMoeda(licenca.valorMensal)}</td>
                <td className="acoes">
                  <button onClick={() => onEditar(licenca)}>Editar</button>
                  <button className="perigo" onClick={() => onExcluir(licenca)}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
