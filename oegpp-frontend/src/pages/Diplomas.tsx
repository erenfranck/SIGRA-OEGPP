
import { useEffect, useState, type FormEvent } from 'react'
import { diplomasApi, type Diploma } from '../api/diplomas'
import { notasApi, type MatriculaNota } from '../api/notas'
import { librosApi, type LibroResponse } from '../api/libros'
import { useAuth } from '../auth/AuthContext'
import Modal from '../components/Modal'

export default function Diplomas() {
  const { puede } = useAuth()

  const [matriculas, setMatriculas] = useState<MatriculaNota[]>([])
  const [libros, setLibros] = useState<LibroResponse[]>([])
  const [diplomas, setDiplomas] = useState<Diploma[]>([])

  const [buscar, setBuscar] = useState('')
  const [idMatricula, setIdMatricula] = useState('')
  const [idLibro, setIdLibro] = useState('')
  const [folio, setFolio] = useState('')
  const [numeroRegistro, setNumeroRegistro] = useState('')

  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [emitirAbierto, setEmitirAbierto] = useState(false)

  const puedeEmitir = puede('DIPLOMAS_EMITIR')
  const puedeAnular = puede('DIPLOMAS_ANULAR')

  async function cargarDatos() {
    setCargando(true)
    setError('')

    try {
      const [listaMatriculas, listaLibros, listaDiplomas] =
        await Promise.all([
          notasApi.listarMatriculas(),
          librosApi.listar('DIPLOMA'),
          diplomasApi.listar()
        ])

      setMatriculas(listaMatriculas)
      setLibros(listaLibros)
      setDiplomas(listaDiplomas)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'No se pudieron cargar los datos'
      )
    } finally {
      setCargando(false)
    }
  }

  useEffect(() => {
    void cargarDatos()
  }, [])

  const matriculasFiltradas = matriculas.filter(m => {
    const texto =
      `${m.cliente} ${m.curso} ${m.codigoMatricula}`.toLowerCase()

    return (
      m.estado === 'CULMINADO' &&
      texto.includes(buscar.toLowerCase())
    )
  })

  const matriculaSeleccionada = matriculas.find(
    m => m.idMatricula === Number(idMatricula)
  )

  const diplomaExistente = diplomas.find(
    d =>
      d.idMatricula === Number(idMatricula) &&
      d.estado === 'EMITIDO'
  )

  async function emitir(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setError('')
    setMensaje('')

    if (!idMatricula || !idLibro) {
      setError('Selecciona una matrícula y un libro de diplomas')
      return
    }

    if (matriculaSeleccionada?.estado !== 'CULMINADO') {
      setError('La matrícula debe estar culminada')
      return
    }

    if (diplomaExistente) {
      setError('Esta matrícula ya tiene un diploma emitido')
      return
    }

    if (
      folio &&
      (!Number.isInteger(Number(folio)) || Number(folio) <= 0)
    ) {
      setError('El folio debe ser un número entero mayor a cero')
      return
    }

    setGuardando(true)

    try {
      const nuevo = await diplomasApi.emitir(
        Number(idMatricula),
        {
          idLibro: Number(idLibro),
          folio: folio ? Number(folio) : null,
          numeroRegistro: numeroRegistro.trim() || null
        }
      )

      setMensaje(
        `Diploma ${nuevo.codigoDiploma} emitido correctamente`
      )

      setDiplomas(await diplomasApi.listar())
      setIdMatricula('')
      setFolio('')
      setNumeroRegistro('')
      setEmitirAbierto(false)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'No se pudo emitir el diploma'
      )
    } finally {
      setGuardando(false)
    }
  }

  async function anular(diploma: Diploma) {
    const motivo = window.prompt(
      `Motivo de anulación del diploma ${diploma.codigoDiploma}:`
    )

    if (!motivo?.trim()) return

    setError('')
    setMensaje('')

    try {
      await diplomasApi.anular(diploma.idDiploma, motivo.trim())

      setMensaje('Diploma anulado correctamente')
      setDiplomas(await diplomasApi.listar())
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'No se pudo anular el diploma'
      )
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-800">
          Diplomas
        </h1>
        <p className="text-sm text-slate-500">
          Emisión y consulta de diplomas académicos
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
            + Emitir diploma
          </button>
        </div>
      )}

      {puedeEmitir && emitirAbierto && (
        <Modal
          titulo="Emitir diploma"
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
              Matrícula culminada
            </label>
            <select
              className="w-full rounded-lg border p-2"
              value={idMatricula}
              onChange={e => setIdMatricula(e.target.value)}
              required
            >
              <option value="">Seleccionar matrícula</option>
              {matriculasFiltradas.map(m => (
                <option
                  key={m.idMatricula}
                  value={m.idMatricula}
                >
                  {m.codigoMatricula} — {m.cliente} — {m.curso}
                </option>
              ))}
            </select>
          </div>

          {diplomaExistente && (
            <p className="text-sm text-amber-700">
              Esta matrícula ya tiene un diploma emitido:
              {' '}{diplomaExistente.codigoDiploma}
            </p>
          )}

          <div className="grid gap-4 md:grid-cols-3">
            <div>
              <label className="mb-1 block text-sm font-medium">
                Libro de diplomas
              </label>
              <select
                className="w-full rounded-lg border p-2"
                value={idLibro}
                onChange={e => setIdLibro(e.target.value)}
                required
              >
                <option value="">Seleccionar libro</option>
                {libros
                  .filter(l => l.estado === 'ACTIVO')
                  .map(l => (
                    <option
                      key={l.idLibro}
                      value={l.idLibro}
                    >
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
                placeholder="Ej. 20"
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
                placeholder="Ej. DIP-REG-2026-001"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={
              guardando ||
              !!diplomaExistente ||
              !idMatricula ||
              !idLibro
            }
            className="rounded-lg bg-blue-700 px-5 py-2 text-white disabled:opacity-50"
          >
            {guardando ? 'Emitiendo...' : 'Emitir diploma'}
          </button>
        </form>
        </Modal>
      )}

      <div className="rounded-xl border bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-semibold">
            Diplomas registrados
          </h2>

          <button
            type="button"
            onClick={() => void cargarDatos()}
            className="rounded-lg border px-3 py-2 text-sm"
          >
            Actualizar
          </button>
        </div>

        {cargando ? (
          <p>Cargando diplomas...</p>
        ) : diplomas.length === 0 ? (
          <p className="text-slate-500">
            No hay diplomas registrados.
          </p>
        ) : (
          <div className="overflow-x-auto oegpp-tabla-scroll">
            <table className="w-full text-left text-sm">
              <thead className="border-b bg-slate-50">
                <tr>
                  <th className="p-3">Código</th>
                  <th className="p-3">Verificación</th>
                  <th className="p-3">Estudiante</th>
                  <th className="p-3">Curso</th>
                  <th className="p-3">Libro / Folio</th>
                  <th className="p-3">Registro</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>

              <tbody>
                {diplomas.map(d => (
                  <tr
                    key={d.idDiploma}
                    className="border-b"
                  >
                    <td className="p-3 font-medium">
                      {d.codigoDiploma}
                    </td>
                    <td className="p-3">
                      {d.codigoVerificacion}
                    </td>
                    <td className="p-3">{d.cliente}</td>
                    <td className="p-3">{d.curso}</td>
                    <td className="p-3">
                      {d.libro || '—'} / {d.folio ?? '—'}
                    </td>
                    <td className="p-3">
                      {d.numeroRegistro || '—'}
                    </td>
                    <td className="p-3">{d.estado}</td>
                    <td className="p-3">
                      {puedeAnular && d.estado === 'EMITIDO' ? (
                        <button
                          type="button"
                          onClick={() => void anular(d)}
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
