import { useEffect, useState } from 'react'
import { criarLicenca, atualizarLicenca } from '../api.js'

const FORMULARIO_VAZIO = {
  nomeSoftware: '',
  quantidadeContratada: '',
  quantidadeUtilizada: '',
  valorMensal: '',
}

// Formulário de cadastro (POST). Quando recebe uma licença para editar, vira edição (PUT).
// É um "formulário controlado": o valor de cada input vem do estado "form",
// e cada tecla digitada atualiza esse estado.
export default function FormularioLicenca({ licencaEmEdicao, onSalvo, onCancelar }) {
  const [form, setForm] = useState(FORMULARIO_VAZIO)
  const [erro, setErro] = useState('')

  // Sempre que a licença em edição mudar, preenche (ou limpa) os campos
  useEffect(() => {
    setForm(licencaEmEdicao
      // Copia só os 4 campos editáveis (sem id e percentualOcupacao)
      ? {
          nomeSoftware: licencaEmEdicao.nomeSoftware,
          quantidadeContratada: licencaEmEdicao.quantidadeContratada,
          quantidadeUtilizada: licencaEmEdicao.quantidadeUtilizada,
          valorMensal: licencaEmEdicao.valorMensal,
        }
      : FORMULARIO_VAZIO)
    setErro('')
  }, [licencaEmEdicao])

  // Atualiza só o campo que foi digitado, usando o atributo "name" do input
  function handleChange(evento) {
    const { name, value } = evento.target
    setForm({ ...form, [name]: value })
  }

  async function handleSubmit(evento) {
    evento.preventDefault() // impede o navegador de recarregar a página

    // Os inputs guardam texto; convertemos para número antes de enviar.
    // O formato é o do LicencaRequest do backend.
    const licenca = {
      nomeSoftware: form.nomeSoftware,
      quantidadeContratada: Number(form.quantidadeContratada),
      quantidadeUtilizada: Number(form.quantidadeUtilizada),
      valorMensal: Number(form.valorMensal),
    }

    try {
      if (licencaEmEdicao) {
        await atualizarLicenca(licencaEmEdicao.id, licenca)
      } else {
        await criarLicenca(licenca)
      }
      setForm(FORMULARIO_VAZIO)
      setErro('')
      onSalvo()
    } catch (e) {
      setErro(e.message) // mostra a mensagem do GlobalExceptionHandler (400/404)
    }
  }

  return (
    <section>
      <h2>{licencaEmEdicao ? 'Editar Licença' : 'Nova Licença'}</h2>
      <form className="formulario" onSubmit={handleSubmit}>
        <label>
          Software
          <input name="nomeSoftware" value={form.nomeSoftware} onChange={handleChange} required />
        </label>
        <label>
          Qtd. Contratada
          <input name="quantidadeContratada" type="number" min="0"
                 value={form.quantidadeContratada} onChange={handleChange} required />
        </label>
        <label>
          Qtd. Utilizada
          <input name="quantidadeUtilizada" type="number" min="0"
                 value={form.quantidadeUtilizada} onChange={handleChange} required />
        </label>
        <label>
          Valor Mensal (R$)
          <input name="valorMensal" type="number" min="0" step="0.01"
                 value={form.valorMensal} onChange={handleChange} required />
        </label>
        <div className="botoes">
          <button type="submit" className="primario">{licencaEmEdicao ? 'Salvar' : 'Cadastrar'}</button>
          {licencaEmEdicao && <button type="button" onClick={onCancelar}>Cancelar</button>}
        </div>
      </form>
      {erro && <div className="alerta">{erro}</div>}
    </section>
  )
}
