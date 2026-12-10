import { useState, type ChangeEvent } from 'react'
import {
  historicoExcelApi,
  type RevisionExcel,
  type ImportacionExcel,
} from '../api/historicoExcel'

export default function ImportarHistoricoExcel() {
  const [archivo, setArchivo] = useState<File | null>(null)
  const [revision, setRevision] = useState<RevisionExcel | null>(null)
  const [resultado, setResultado] = useState<ImportacionExcel | null>(null)
  const [procesando, setProcesando] = useState(false)
  const [error, setError] = useState('')
  const [confirmar, setConfirmar] = useState(false)

  function seleccionarArchivo(e: ChangeEvent<HTMLInputElement>) {
    const seleccionado = e.target.files?.[0] ?? null
    setArchivo(null)
    setRevision(null)
    setResultado(null)
    setConfirmar(false)
    setError('')
    if (!seleccionado) return
    if (!seleccionado.name.toLowerCase().endsWith('.xlsx')) {
      setError('Selecciona un archivo Excel válido (.xlsx).')
      e.target.value = ''
      return
    }
    setArchivo(seleccionado)
  }

  async function revisar() {
    if (!archivo || procesando) return
    setProcesando(true)
    setRevision(null)
    setResultado(null)
    setConfirmar(false)
    setError('')
    try {
      const datos = await historicoExcelApi.revision(archivo)
      setRevision(datos)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se pudo validar el Excel.')
    } finally {
      setProcesando(false)
    }
  }

  async function importar() {
    if (!archivo || !revision?.puedeImportar || procesando || !confirmar || resultado) return
    setProcesando(true)
    setError('')
    try {
      const datos = await historicoExcelApi.importar(archivo)
      setResultado(datos)
      setRevision(null)
      setConfirmar(false)
    } catch (e) {
      setRevision(null) // obliga a revisar de nuevo tras un fallo
      setConfirmar(false)
      setError(e instanceof Error ? e.message : 'No se pudo completar la importación. Comprueba los registros antes de reintentar.')
    } finally {
      setProcesando(false)
    }
  }

  return (
    <section className="overflow-hidden rounded-2xl border border-white/10 bg-[#111e23] p-6 text-slate-100 shadow-xl">
      <h2 className="text-xl font-semibold text-emerald-300">Importación de diplomas históricos</h2>
      <p className="mt-2 text-sm text-slate-400">
        Selecciona un Excel, revisa los registros y confirma antes de guardarlos en OEGPP.
      </p>

      <div className="mt-5 rounded-xl border border-dashed border-emerald-500/40 bg-[#0b171b] p-5">
        <label htmlFor="archivo-historico" className="block text-sm font-medium">Archivo Excel (.xlsx)</label>
        <input
          id="archivo-historico"
          type="file"
          accept=".xlsx"
          disabled={procesando || !!resultado}
          onChange={seleccionarArchivo}
          className="mt-3 block w-full text-sm text-slate-300 file:mr-4 file:rounded-lg file:border-0 file:bg-emerald-700 file:px-4 file:py-2 file:text-white"
        />
        {archivo && <p className="mt-3 break-all text-xs text-slate-400">{archivo.name}</p>}
      </div>

      <div className="mt-4 flex flex-wrap gap-3">
        <button type="button" onClick={revisar} disabled={!archivo || procesando || !!resultado}
          className="rounded-lg bg-emerald-700 px-5 py-2.5 font-semibold text-white hover:bg-emerald-600 disabled:cursor-not-allowed disabled:opacity-40">
          {procesando ? 'Procesando...' : 'Validar Excel'}
        </button>
        {resultado && <button type="button" onClick={() => { setArchivo(null); setRevision(null); setResultado(null); setError(''); setConfirmar(false); const input = document.getElementById('archivo-historico') as HTMLInputElement | null; if (input) input.value = '' }}
          className="rounded-lg border border-white/20 px-4 py-2 text-sm">Cargar otro archivo</button>}
      </div>

      {error && <div role="alert" className="mt-4 rounded-lg border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-200">{error}</div>}

      {revision && (
        <div className="mt-6 space-y-4">
          <div className="grid grid-cols-3 gap-3 text-center">
            <div className="rounded-lg bg-white/5 p-3"><strong className="block text-2xl">{revision.total}</strong><span className="text-xs text-slate-400">Total</span></div>
            <div className="rounded-lg bg-emerald-500/10 p-3"><strong className="block text-2xl text-emerald-300">{revision.aptos}</strong><span className="text-xs text-slate-400">Aptos</span></div>
            <div className="rounded-lg bg-red-500/10 p-3"><strong className="block text-2xl text-red-300">{revision.observados}</strong><span className="text-xs text-slate-400">Observados</span></div>
          </div>
          <div className="max-h-80 overflow-auto rounded-lg border border-white/10">
            <table className="w-full min-w-[720px] text-left text-sm">
              <thead className="bg-[#192a30] text-slate-300"><tr>
                <th className="px-3 py-3">Fila</th><th className="px-3 py-3">Código</th>
                <th className="px-3 py-3">DNI</th><th className="px-3 py-3">Curso</th>
                <th className="px-3 py-3">Estado</th><th className="px-3 py-3">Observaciones</th>
              </tr></thead>
              <tbody>{revision.registros.map((r, i) => (
                <tr key={`${r.hoja}-${r.fila}-${i}`} className="border-t border-white/10 align-top">
                  <td className="px-3 py-3">{r.fila}</td><td className="px-3 py-3">{r.codigo}</td>
                  <td className="px-3 py-3">{r.dni}</td><td className="px-3 py-3">{r.curso}</td>
                  <td className={`px-3 py-3 ${r.estado === 'VALIDO' ? 'text-emerald-300' : 'text-red-300'}`}>{r.estado}</td>
                  <td className="px-3 py-3 text-slate-300">{r.observaciones.length ? r.observaciones.join('; ') : 'Sin observaciones'}</td>
                </tr>
              ))}</tbody>
            </table>
          </div>
          {revision.puedeImportar && revision.total > 0 ? (
            <div className="rounded-lg border border-emerald-500/30 p-4">
              <label className="flex items-start gap-3 text-sm">
                <input type="checkbox" checked={confirmar} onChange={e => setConfirmar(e.target.checked)} className="mt-1" />
                <span>Confirmo que revisé el archivo y deseo guardar estos {revision.total} registros en la base de datos.</span>
              </label>
              <button type="button" onClick={importar} disabled={!confirmar || procesando}
                className="mt-4 rounded-lg bg-emerald-600 px-5 py-2.5 font-semibold text-white disabled:opacity-40">
                {procesando ? 'Importando...' : 'Importar Excel'}
              </button>
            </div>
          ) : <p className="text-sm text-amber-300">No se puede importar. Corrige las observaciones y vuelve a validar el archivo.</p>}
        </div>
      )}

      {resultado && <div role="status" className="mt-5 rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-4">
        <p className="font-semibold text-emerald-300">{resultado.mensaje}</p>
        <p className="mt-2 text-sm">Registros importados: {resultado.totalImportados}</p>
        <p className="mt-1 text-sm">IDs de diplomas: {resultado.idsDiplomas.join(', ') || 'No informados'}</p>
      </div>}
    </section>
  )
}
