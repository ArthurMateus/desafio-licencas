// Todas as chamadas à API REST ficam neste arquivo: os componentes não sabem
// de URLs nem de fetch, só chamam funções como listarLicencas().
//
// Os caminhos são relativos ("/licencas"): o proxy do Vite (vite.config.js)
// os repassa para o Spring em http://localhost:8080.

// Função genérica: faz a requisição, trata erros e devolve o JSON da resposta.
// "async" + "await" funcionam como em Python: esperam a resposta sem travar a página.
async function requisicao(caminho, opcoes = {}) {
  let resposta
  try {
    resposta = await fetch(caminho, {
      headers: { 'Content-Type': 'application/json' },
      ...opcoes, // "...": copia o resto das opções (method, body), como **kwargs
    })
  } catch {
    throw new Error('Não foi possível conectar à API. O backend está rodando na porta 8080?')
  }

  // Lemos como texto primeiro porque o DELETE devolve 204, sem corpo
  const texto = await resposta.text()
  let corpo = null
  try {
    corpo = texto ? JSON.parse(texto) : null
  } catch {
    corpo = null
  }

  if (!resposta.ok) {
    throw new Error(mensagemDeErro(resposta.status, corpo))
  }
  return corpo
}

// Monta a frase de erro a partir do JSON do GlobalExceptionHandler:
// { "mensagem": "...", "campos": { "campo": "motivo" } }
function mensagemDeErro(status, corpo) {
  // Sem o Spring rodando, o proxy do Vite responde 500/502 sem JSON
  if (!corpo && status >= 500) {
    return 'Não foi possível conectar à API. O backend está rodando na porta 8080?'
  }
  if (corpo?.campos) return Object.values(corpo.campos).join(' ')
  if (corpo?.mensagem) return corpo.mensagem
  return `Erro ${status} ao chamar a API.`
}

export const buscarDashboard = () => requisicao('/dashboard')

// Sem texto, lista todas; com texto, usa GET /licencas?nome=...
export const listarLicencas = (nome = '') =>
  requisicao(nome ? `/licencas?nome=${encodeURIComponent(nome)}` : '/licencas')

export const criarLicenca = (licenca) =>
  requisicao('/licencas', { method: 'POST', body: JSON.stringify(licenca) })

export const atualizarLicenca = (id, licenca) =>
  requisicao(`/licencas/${id}`, { method: 'PUT', body: JSON.stringify(licenca) })

export const excluirLicenca = (id) =>
  requisicao(`/licencas/${id}`, { method: 'DELETE' })
