import { useState, type InputHTMLAttributes, type ReactNode, type SelectHTMLAttributes, type TextareaHTMLAttributes } from 'react'

interface BaseProps {
  rotulo?: string
  erro?: string
  ajuda?: string
  obrigatorio?: boolean
  children?: ReactNode
}

function erroOuAjuda(erro?: string, ajuda?: string) {
  if (erro) return <span className="campo-erro">{erro}</span>
  if (ajuda) return <span className="campo-ajuda">{ajuda}</span>
  return null
}

interface InputProps extends BaseProps, Omit<InputHTMLAttributes<HTMLInputElement>, 'children'> {}

/** Ícones de traço fino (estilo Lucide/Feather), herdam a cor do botão via currentColor. */
function IconeOlho() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z" />
      <circle cx="12" cy="12" r="3" />
    </svg>
  )
}

function IconeOlhoRiscado() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
      <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c6.5 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" />
      <path d="M6.61 6.61A13.53 13.53 0 0 0 2 12s3.5 7 10 7a9.74 9.74 0 0 0 5.39-1.61" />
      <line x1="2" y1="2" x2="22" y2="22" />
    </svg>
  )
}

/** type="password" sempre ganha o botão de mostrar/ocultar a senha. */
export function CampoTexto({ rotulo, erro, ajuda, obrigatorio, id, type, ...resto }: InputProps) {
  const [senhaVisivel, setSenhaVisivel] = useState(false)
  const ehSenhaComOlho = type === 'password'
  const tipoEfetivo = ehSenhaComOlho && senhaVisivel ? 'text' : type

  return (
    <label className="campo" htmlFor={id}>
      {rotulo && (
        <span className="campo-rotulo">
          {rotulo}
          {obrigatorio && <span className="campo-obrigatorio"> *</span>}
        </span>
      )}
      <span className={`campo-senha${ehSenhaComOlho ? ' campo-senha-com-olho' : ''}`}>
        <input id={id} type={tipoEfetivo} className={`campo-input${erro ? ' campo-input-invalido' : ''}`} {...resto} />
        {ehSenhaComOlho && (
          <button
            type="button"
            className="campo-senha-olho"
            aria-label={senhaVisivel ? 'Ocultar senha' : 'Exibir senha'}
            title={senhaVisivel ? 'Ocultar senha' : 'Exibir senha'}
            aria-pressed={senhaVisivel}
            onClick={() => setSenhaVisivel((v) => !v)}
          >
            {senhaVisivel ? <IconeOlhoRiscado /> : <IconeOlho />}
          </button>
        )}
      </span>
      {erroOuAjuda(erro, ajuda)}
    </label>
  )
}

interface SelectProps extends BaseProps, Omit<SelectHTMLAttributes<HTMLSelectElement>, 'children'> {
  opcoes: { valor: string; rotulo: string }[]
  placeholder?: string
}

export function CampoSelect({
  rotulo,
  erro,
  ajuda,
  obrigatorio,
  id,
  opcoes,
  placeholder,
  value,
  ...resto
}: SelectProps) {
  return (
    <label className="campo" htmlFor={id}>
      {rotulo && (
        <span className="campo-rotulo">
          {rotulo}
          {obrigatorio && <span className="campo-obrigatorio"> *</span>}
        </span>
      )}
      <select
        id={id}
        className={`campo-input${erro ? ' campo-input-invalido' : ''}`}
        value={value ?? ''}
        {...resto}
      >
        {placeholder !== undefined && <option value="">{placeholder}</option>}
        {opcoes.map((opcao) => (
          <option key={opcao.valor} value={opcao.valor}>
            {opcao.rotulo}
          </option>
        ))}
      </select>
      {erroOuAjuda(erro, ajuda)}
    </label>
  )
}

interface AreaProps extends BaseProps, Omit<TextareaHTMLAttributes<HTMLTextAreaElement>, 'children'> {}

export function CampoArea({ rotulo, erro, ajuda, obrigatorio, id, ...resto }: AreaProps) {
  return (
    <label className="campo" htmlFor={id}>
      {rotulo && (
        <span className="campo-rotulo">
          {rotulo}
          {obrigatorio && <span className="campo-obrigatorio"> *</span>}
        </span>
      )}
      <textarea id={id} className={`campo-input${erro ? ' campo-input-invalido' : ''}`} {...resto} />
      {erroOuAjuda(erro, ajuda)}
    </label>
  )
}
