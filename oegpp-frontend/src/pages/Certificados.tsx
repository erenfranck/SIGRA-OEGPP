
import { useEffect, useState, type FormEvent } from 'react'
import { certificadosApi, type Certificado } from '../api/certificados'
import { notasApi, type MatriculaNota, type ModuloNota } from '../api/notas'
import { librosApi, type LibroResponse } from '../api/libros'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'

export default function Certificados() {
  const { puede } = useAuth()

  const [matriculas, setMatriculas] = useState<MatriculaNota[]>([])
  const [libros, setLibros] = useState<LibroResponse[]>([])
  const [certificados, setCertificados] = useState<Certificado[]>([])
  const [modulos, setModulos] = useState<ModuloNota[]>([])

  const [buscar, setBuscar] = useState('')
  const [idMatricula, setIdMatricula] = useState('')
  const [idModulo, setIdModulo] = useState('')
  const [idLibro, setIdLibro] = useState('')
  const [folio, setFolio] = useState('')
  const [numeroRegistro, setNumeroRegistro] = useState('')

  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [emitirAbierto, setEmitirAbierto] = useState(false)

  const puedeEmitir = puede('CERTIFICADOS_EMITIR')
  const puedeAnular = puede('CERTIFICADOS_ANULAR')

  async function cargarDatos() {
    setCargando(true)
    setError('')

    try {
      const [listaMatriculas, listaLibros, listaCertificados] =
        await Promise.all([
          notasApi.listarMatriculas(),
          librosApi.listar('CURSO'),
          certificadosApi.listar()
        ])

      setMatriculas(listaMatriculas)
      setLibros(listaLibros)
      setCertificados(listaCertificados)
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'No se pudieron cargar los datos'
      )
    } finally {
      setCargando(false)
    }
  }

  useEffect(() => {
    void cargarDatos()
  }, [])

  async function seleccionarMatricula(valor: string) {
    setIdMatricula(valor)
    setIdModulo('')
    setModulos([])
    setError('')
    setMensaje('')

    if (!valor) return

    try {
      const detalle = await notasApi.obtenerMatricula(Number(valor))
      setModulos(detalle.modulos)
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'No se pudieron cargar los módulos'
      )
    }
  }

  const matriculasFiltradas = matriculas.filter(m => {
    const texto = `${m.cliente} ${m.curso} ${m.codigoMatricula}`.toLowerCase()
    return texto.includes(buscar.toLowerCase())
      && !['ANULADO', 'CANCELADO'].includes(m.estado)
  })

  const modulosCulminados = modulos.filter(
    m => m.estado === 'CULMINADO'
  )

  const certificadoExistente = certificados.find(
    c =>
      c.idMatricula === Number(idMatricula) &&
      c.idModulo === Number(idModulo) &&
      c.estado === 'EMITIDO'
  )

  async function emitir(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setError('')
    setMensaje('')

    if (!idMatricula || !idModulo || !idLibro) {
      setError('Selecciona matrícula, módulo y libro')
      return
    }

    if (certificadoExistente) {
      setError('Este módulo ya tiene un certificado emitido')
      return
    }

    if (folio && (!Number.isInteger(Number(folio)) || Number(folio) <= 0)) {
      setError('El folio debe ser un número entero mayor a cero')
      return
    }

    setGuardando(true)

    try {
      const nuevo = await certificadosApi.emitir(
        Number(idMatricula),
        Number(idModulo),
        {
          idLibro: Number(idLibro),
          folio: folio ? Number(folio) : null,
          numeroRegistro: numeroRegistro.trim() || null
        }
      )

      setMensaje(`Certificado ${nuevo.codigoCertificado} emitido correctamente`)
      setCertificados(await certificadosApi.listar())
      setIdModulo('')
      setFolio('')
      setNumeroRegistro('')
      setEmitirAbierto(false)
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'No se pudo emitir el certificado'
      )
    } finally {
      setGuardando(false)
    }
  }

  async function anular(certificado: Certificado) {
    const motivo = window.prompt(
      `Motivo de anulación del certificado ${certificado.codigoCertificado}:`
    )

    if (!motivo?.trim()) return

    setError('')
    setMensaje('')

    try {
      await certificadosApi.anular(certificado.idCertificado, motivo.trim())
      setMensaje('Certificado anulado correctamente')
      setCertificados(await certificadosApi.listar())
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'No se pudo anular el certificado'
      )
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-800">
          Certificados
        </h1>
        <p className="text-sm text-slate-500">
          Emisión y consulta de certificados académicos
        </p>
      </div>

      {error && (
        <div className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      {mensaje && (
        <div className="rounded-lg bg-green-50 p-4 text-green-700">
          {mensaje}
        </div>
      )}

      {puedeEmitir && (
        <div className="flex justify-end">
          <button
            type="button"
            onClick={() => {
              setError('')
              setMensaje('')
              setEmitirAbierto(true)
            }}
            className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-700"
          >
            + Emitir certificado
          </button>
        </div>
      )}

      {puedeEmitir && emitirAbierto && (
        <Modal
          titulo="Emitir certificado"
          onCerrar={() => setEmitirAbierto(false)}
          bloqueado={guardando}
          error={error}
        >
        <form
          onSubmit={emitir}
          className="space-y-4"
        >

          <div>
            <label className="mb-1 block text-sm font-medium">
              Buscar matrícula
            </label>
            <input
              className="w-full rounded-lg border p-2"
              placeholder="Estudiante, curso o código de matrícula"
              value={buscar}
              onChange={e => setBuscar(e.target.value)}
            />
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium">
              Matrícula
            </label>
            <select
              className="w-full rounded-lg border p-2"
              value={idMatricula}
              onChange={e => void seleccionarMatricula(e.target.value)}
              required
            >
              <option value="">Seleccionar matrícula</option>
              {matriculasFiltradas.map(m => (
                <option key={m.idMatricula} value={m.idMatricula}>
                  {m.codigoMatricula} — {m.cliente} — {m.curso}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium">
              Módulo culminado
            </label>
            <select
              className="w-full rounded-lg border p-2"
              value={idModulo}
              onChange={e => setIdModulo(e.target.value)}
              required
              disabled={!idMatricula}
            >
              <option value="">Seleccionar módulo</option>
              {modulosCulminados.map(m => (
                <option key={m.idModulo} value={m.idModulo}>
                  {m.modulo}
                  {m.nota !== null ? ` — Nota: ${m.nota}` : ' — Sin nota'}
                </option>
              ))}
            </select>
          </div>

          {certificadoExistente && (
            <p className="text-sm text-amber-700">
              Este módulo ya tiene un certificado emitido:
              {' '}{certificadoExistente.codigoCertificado}
            </p>
          )}

          <div className="grid gap-4 md:grid-cols-3">
            <div>
              <label className="mb-1 block text-sm font-medium">
                Libro de cursos
              </label>
              <select
                className="w-full rounded-lg border p-2"
                value={idLibro}
                onChange={e => setIdLibro(e.target.value)}
                required
              >
                <option value="">Seleccionar libro</option>
                {libros.filter(l => l.estado === 'ACTIVO').map(l => (
                  <option key={l.idLibro} value={l.idLibro}>
                    {l.nombre}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium">
                Folio
              </label>
              <input
                type="number"
                min="1"
                step="1"
                className="w-full rounded-lg border p-2"
                value={folio}
                onChange={e => setFolio(e.target.value)}
                placeholder="Ej. 15"
              />
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium">
                Número de registro
              </label>
              <input
                maxLength={50}
                className="w-full rounded-lg border p-2"
                value={numeroRegistro}
                onChange={e => setNumeroRegistro(e.target.value)}
                placeholder="Ej. REG-2026-001"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={guardando || !!certificadoExistente || !idModulo}
            className="rounded-lg bg-blue-700 px-5 py-2 text-white disabled:opacity-50"
          >
            {guardando ? 'Emitiendo...' : 'Emitir certificado'}
          </button>
        </form>
        </Modal>
      )}

      <div className="rounded-xl border bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-semibold">Certificados registrados</h2>
          <button
            type="button"
            onClick={() => void cargarDatos()}
            className="rounded-lg border px-3 py-2 text-sm"
          >
            Actualizar
          </button>
        </div>

        {cargando ? (
          <p>Cargando certificados...</p>
        ) : certificados.length === 0 ? (
          <p className="text-slate-500">No hay certificados registrados.</p>
        ) : (
          <div className="overflow-x-auto oegpp-tabla-scroll">
            <table className="w-full text-left text-sm">
              <thead className="border-b bg-slate-50">
                <tr>
                  <th className="p-3">Código</th>
                  <th className="p-3">Código de verificación</th>
                  <th className="p-3">Estudiante</th>
                  <th className="p-3">Módulo</th>
                  <th className="p-3">Libro / Folio</th>
                  <th className="p-3">Registro</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody>
                {certificados.map(c => (
                  <tr key={c.idCertificado} className="border-b">
                    <td className="p-3 font-medium">
                      {c.codigoCertificado}
                    </td>
                    <td className="p-3">{c.codigoVerificacion}</td>
                    <td className="p-3">{c.cliente}</td>
                    <td className="p-3">{c.modulo}</td>
                    <td className="p-3">
                      {c.libro || '—'} / {c.folio ?? '—'}
                    </td>
                    <td className="p-3">
                      {c.numeroRegistro || '—'}
                    </td>
                    <td className="p-3">{c.estado}</td>
                    <td className="p-3">
                      {puedeAnular && c.estado === 'EMITIDO' ? (
                        <button
                          type="button"
                          onClick={() => void anular(c)}
                          className="text-red-600 hover:underline"
                        >
                          Anular
                        </button>
                      ) : (
                        '—'
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
