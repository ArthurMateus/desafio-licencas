// Funções para exibir números no padrão brasileiro

export const formatarMoeda = (valor) =>
  Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

export const formatarNumero = (valor) => Number(valor).toLocaleString('pt-BR')

export const formatarPercentual = (valor) =>
  `${Number(valor).toLocaleString('pt-BR', { maximumFractionDigits: 2 })}%`
