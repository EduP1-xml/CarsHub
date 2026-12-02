import { useState, type FormEvent } from 'react'
import { Alerta } from '../../components/Alerta'
import { Botao } from '../../components/Botao'
import { CampoTexto } from '../../components/FormField'
import { atualizarLocalizacao, type Ator } from '../../api/perfis'
import { useToast } from '../../context/ToastContext'
import { obterPosicaoGps } from '../../hooks/useGeolocalizacao'
import { useLocalizacaoPerfil } from '../../hooks/useLocalizacaoPerfil'
import { formatarCoordenada, lerCoordenada, propsCampoCoordenada, validarParCoordenadas } from '../../utils/coordenadas'
import { mensagemDoErro } from '../../utils/erros'

/**
 * F8/F35 — localização do perfil.
 * Entusiasta: PUT aceita UM dos dois campos (204 sem corpo).
 * Prestadores: exige latitude E longitude juntos (400 "Informe latitude e longitude para atualizar a localização.").
 * O organizador NÃO tem esta rota (aba oculta).
 * O placeholder mostra a coordenada REAL salva no perfil (GET /perfil).
 */
export function AbaLocalizacao({ ator }: { ator: Ator }) {
  const { toast } = useToast()
  const perfil = useLocalizacaoPerfil(ator)
  const [latitude, setLatitude] = useState('')
  const [longitude, setLongitude] = useState('')
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)
  const [buscandoGps, setBuscandoGps] = useState(false)

  const ehPrestador = ator === 'mecanicos' || ator === 'guinchos'
  const semLocalizacao = 'Nenhuma localização salva'

  /** PUT da localização + toast + recarrega o placeholder. Devolve false se a API recusar. */
  async function gravar(lat: string, long: string) {
    try {
      await atualizarLocalizacao(ator, {
        latitude: lerCoordenada(lat),
        longitude: lerCoordenada(long),
      })
      toast('sucesso', 'Localização atualizada com sucesso.') // 204 sem corpo — confirmação local
      perfil.recarregar() // placeholder passa a mostrar a coordenada recém-salva
      return true
    } catch (erro) {
      setMensagem(mensagemDoErro(erro))
      return false
    }
  }

  /**
   * "Usar meu GPS": pega a posição e JÁ salva no perfil. Os campos ficam
   * preenchidos com o que foi salvo, então "Salvar localização" vira opcional.
   */
  async function usarGps() {
    setMensagem(null)
    setBuscandoGps(true)
    try {
      let posicao
      try {
        posicao = await obterPosicaoGps()
      } catch (erro) {
        setMensagem(erro instanceof Error ? erro.message : mensagemDoErro(erro))
        return
      }
      const lat = String(posicao.latitude)
      const long = String(posicao.longitude)
      setLatitude(lat)
      setLongitude(long)
      await gravar(lat, long)
    } finally {
      setBuscandoGps(false)
    }
  }

  async function aoSalvar(evento: FormEvent) {
    evento.preventDefault()
    setMensagem(null)

    const temLat = latitude.trim() !== ''
    const temLong = longitude.trim() !== ''

    if (ehPrestador && (!temLat || !temLong)) {
      setMensagem('Informe latitude e longitude para atualizar a localização.')
      return
    }
    if (!ehPrestador && !temLat && !temLong) {
      setMensagem('Informe ao menos latitude ou longitude.')
      return
    }
    const erroCoordenada = validarParCoordenadas(latitude, longitude)
    if (erroCoordenada) {
      setMensagem(erroCoordenada)
      return
    }

    setEnviando(true)
    try {
      if (await gravar(latitude, longitude)) {
        setLatitude('')
        setLongitude('')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="form-secao">
      <div className="help-bloco">
        Sua localização é usada como <strong>último recurso</strong> ao solicitar serviços (GPS &gt; endereço digitado
        &gt; perfil) e como centro padrão do painel de chamados dos prestadores. Ela também é atualizada
        automaticamente sempre que você usa o GPS ou um endereço nessas telas.
        <br />
        <strong>Usar meu GPS</strong> já salva a localização no perfil. Para coordenadas digitadas à mão, clique em{' '}
        <strong>Salvar localização</strong>.
      </div>
      {mensagem && <Alerta tipo="erro">{mensagem}</Alerta>}
      <form className="form-grid" onSubmit={aoSalvar}>
        <CampoTexto
          id="latitude"
          rotulo="Latitude"
          {...propsCampoCoordenada('latitude')}
          placeholder={formatarCoordenada(perfil.latitude) ?? semLocalizacao}
          value={latitude}
          onChange={(e) => setLatitude(e.target.value)}
        />
        <CampoTexto
          id="longitude"
          rotulo="Longitude"
          {...propsCampoCoordenada('longitude')}
          placeholder={formatarCoordenada(perfil.longitude) ?? semLocalizacao}
          value={longitude}
          onChange={(e) => setLongitude(e.target.value)}
        />
        <div className="campo-largo form-acoes">
          <Botao variante="secundario" carregando={buscandoGps} disabled={enviando} onClick={usarGps}>
            Usar meu GPS
          </Botao>
          <Botao type="submit" carregando={enviando} disabled={buscandoGps}>
            Salvar localização
          </Botao>
        </div>
      </form>
    </div>
  )
}
