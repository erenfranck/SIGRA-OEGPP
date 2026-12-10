
import { useState, type FormEvent } from 'react'
import { clientesApi, type Cliente } from '../api/clientes'
import {
  historialApi,
  type HistorialResponse,
  type ResponsableHistorial,
} from '../api/historial'
import { useAuth } from '../auth/AuthContext'

function textoResponsable(
  historial: HistorialResponse,
  tipo: ResponsableHistorial['tipo'],
  id: number | null | undefined
) {
  const r = historial.responsables?.find(
    x => x.tipo === tipo && x.idRegistro === id
  )
  if (!r) return 'Sin registro de auditoría'
  const fecha = r.fechaHora
    ? new Date(r.fechaHora).toLocaleString('es-PE')
    : null
  return `${r.nombre || r.usuario} (${r.usuario})${fecha ? ` · ${fecha}` : ''}`
}

export default function Historial() {
  const { puede } = useAuth()

  const [texto, setTexto] = useState('')
  const [clientes, setClientes] = useState<Cliente[]>([])
  const [historial, setHistorial] = useState<HistorialResponse | null>(null)
  const [buscando, setBuscando] = useState(false)
  const [cargando, setCargando] = useState(false)
  const [consultado, setConsultado] = useState(false)
  const [error, setError] = useState('')

  async function buscarClientes(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()

    if (!texto.trim()) {
      setError('Ingresa un nombre, apellido o DNI.')
      return
    }

    setBuscando(true)
    setError('')
    setClientes([])
    setHistorial(null)
    setConsultado(false)

    try {
      const respuesta = await clientesApi.listar(texto.trim())
      setClientes(respuesta)
      setConsultado(true)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'No se pudo realizar la búsqueda'
      )
    } finally {
      setBuscando(false)
    }
  }

  async function verHistorial(idCliente: number) {
    setCargando(true)
    setError('')
    setHistorial(null)

    try {
      const respuesta = await historialApi.porCliente(idCliente)
      setHistorial(respuesta)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'No se pudo consultar el historial'
      )
    } finally {
      setCargando(false)
    }
  }

  if (!puede('CLIENTES_VER')) {
    return <p>No tienes permiso para consultar historiales.</p>
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">
          Historial Académico
        </h1>
        <p className="mt-1 text-sm text-slate-600">
          Busca participantes por nombres, apellidos o DNI
          y consulta sus certificados, diplomas y matrículas.
        </p>
      </div>

      <form
        onSubmit={buscarClientes}
        className="flex flex-wrap gap-3 rounded-xl border bg-white p-5 shadow-sm"
      >
        <input
          type="search"
          placeholder="Ingrese nombres, apellidos o DNI"
          value={texto}
          onChange={e => setTexto(e.target.value)}
          className="min-w-64 flex-1 rounded-lg border border-slate-300 px-3 py-2"
        />

        <button
          type="submit"
          disabled={buscando || cargando}
          className="rounded-lg bg-emerald-600 px-5 py-2 font-medium text-white disabled:opacity-50"
        >
          {buscando ? 'Buscando...' : 'Buscar'}
        </button>
      </form>

      {error && (
        <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      {consultado && clientes.length === 0 && (
        <p className="rounded-lg bg-slate-100 p-4 text-slate-600">
          No se encontraron participantes con ese nombre o documento.
        </p>
      )}

      {clientes.length > 0 && (
        <section className="rounded-xl border bg-white p-5 shadow-sm">
          <h2 className="mb-4 text-lg font-bold text-slate-900">
            Participantes encontrados ({clientes.length})
          </h2>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-100">
                <tr>
                  <th className="p-3">Participante</th>
                  <th className="p-3">Documento</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acción</th>
                </tr>
              </thead>

              <tbody>
                {clientes.map(cliente => (
                  <tr
                    key={cliente.idCliente}
                    className="border-b border-slate-100"
                  >
                    <td className="p-3">
                      <p className="font-medium">
                        {cliente.nombreCompleto}
                      </p>
                      <p className="text-xs text-slate-500">
                        ID: {cliente.idCliente}
                      </p>
                    </td>

                    <td className="p-3">
                      {cliente.numeroDocumento?.startsWith('SD-') ||
                       cliente.tipoDocumento === 'SD'
                        ? 'Sin DNI registrado'
                        : `${cliente.tipoDocumento}: ${cliente.numeroDocumento}`}
                    </td>

                    <td className="p-3">{cliente.estado}</td>

                    <td className="p-3">
                      <button
                        type="button"
                        disabled={cargando}
                        onClick={() => verHistorial(cliente.idCliente)}
                        className="rounded-lg bg-emerald-600 px-3 py-2 text-white disabled:opacity-50"
                      >
                        Ver historial
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {cargando && (
        <p className="text-slate-600">
          Cargando historial académico...
        </p>
      )}

      {historial && (
        <div className="space-y-5">
          <section className="rounded-xl border bg-white p-6 shadow-sm">
            <h2 className="mb-4 text-lg font-bold">
              Información del participante
            </h2>

            <div className="grid gap-3 text-sm md:grid-cols-2">
              <p>
                <strong>Nombre:</strong>{' '}
                {historial.cliente.nombreCompleto}
              </p>
              <p>
                <strong>Documento:</strong>{' '}
                {historial.cliente.tipoDocumento === 'SD' ||
                 historial.cliente.numeroDocumento?.startsWith('SD-')
                  ? 'Sin DNI registrado'
                  : historial.cliente.numeroDocumento}
              </p>
              <p>
                <strong>Tipo:</strong>{' '}
                {historial.cliente.tipoDocumento === 'SD'
                  ? 'Sin documento'
                  : historial.cliente.tipoDocumento}
              </p>
              <p>
                <strong>Correo:</strong>{' '}
                {historial.cliente.correo ?? 'No registrado'}
              </p>
              <p>
                <strong>Teléfono:</strong>{' '}
                {historial.cliente.telefono ?? 'No registrado'}
              </p>
              <p>
                <strong>Estado:</strong>{' '}
                {historial.cliente.estado}
              </p>
              <p className="md:col-span-2">
                <strong>Registrado por:</strong>{' '}
                {textoResponsable(historial, 'CLIENTE', historial.cliente.idCliente)}
              </p>
            </div>
          </section>

          {historial.matriculas.length === 0 && (
            <p className="rounded-lg bg-slate-100 p-4 text-slate-600">
              Este participante no tiene matrículas registradas.
            </p>
          )}

          {historial.matriculas.map(matricula => {
            const certificados = matricula.modulos.filter(
              modulo => modulo.certificado?.estado === 'EMITIDO'
            )

            const tieneDiploma = matricula.diploma?.estado === 'EMITIDO'

            return (
              <section
                key={matricula.idMatricula}
                className="rounded-xl border bg-white p-6 shadow-sm"
              >
                <div className="mb-4">
                  <h3 className="text-lg font-bold text-slate-900">
                    {matricula.curso}
                  </h3>
                  <p className="text-sm text-slate-500">
                    {matricula.codigoMatricula}
                  </p>
                  <p className="text-sm text-slate-500">
                    Matriculado por:{' '}
                    {textoResponsable(historial, 'MATRICULA', matricula.idMatricula)}
                  </p>
                </div>

                <div className="mb-4 flex flex-wrap gap-2">
                  <span className="rounded-full bg-emerald-100 px-3 py-1 text-xs font-semibold text-emerald-800">
                    Certificados emitidos: {certificados.length}
                  </span>

                  <span className="rounded-full bg-blue-100 px-3 py-1 text-xs font-semibold text-blue-800">
                    Diploma: {tieneDiploma ? 'Sí' : 'No'}
                  </span>
                </div>

                <div className="mb-5 grid gap-3 text-sm md:grid-cols-3">
                  <p><strong>Estado:</strong> {matricula.estado}</p>
                  <p><strong>Fecha:</strong> {matricula.fechaMatricula}</p>
                  <p>
                    <strong>Nota final:</strong>{' '}
                    {matricula.notaFinal ?? 'Sin nota'}
                  </p>
                </div>

                <h4 className="mb-3 font-semibold">
                  Módulos y certificados
                </h4>

                <div className="overflow-x-auto">
                  <table className="w-full text-left text-sm">
                    <thead className="bg-slate-100">
                      <tr>
                        <th className="p-3">Módulo</th>
                        <th className="p-3">Estado</th>
                        <th className="p-3">Nota</th>
                        <th className="p-3">Certificado</th>
                        <th className="p-3">Libro / Folio / Registro</th>
                      </tr>
                    </thead>

                    <tbody>
                      {[...matricula.modulos]
                        .sort((a, b) => a.orden - b.orden)
                        .map(modulo => (
                          <tr
                            key={modulo.idModulo}
                            className="border-b border-slate-100"
                          >
                            <td className="p-3">{modulo.modulo}</td>
                            <td className="p-3">{modulo.estado}</td>
                            <td className="p-3">
                              {modulo.nota ?? 'Sin nota'}
                            </td>

                            <td className="p-3">
                              {modulo.certificado ? (
                                <div>
                                  <p>
                                    {modulo.certificado.codigoCertificado}
                                  </p>
                                  <p className="text-xs text-slate-500">
                                    {modulo.certificado.estado}
                                  </p>
                                </div>
                              ) : (
                                'No registrado'
                              )}
                            </td>

                            <td className="p-3">
                              {modulo.certificado ? (
                                <>
                                  <p>
                                    Libro: {modulo.certificado.libro ?? '—'}
                                  </p>
                                  <p>
                                    Folio: {modulo.certificado.folio ?? '—'}
                                  </p>
                                  <p>
                                    Registro: {modulo.certificado.numeroRegistro ?? '—'}
                                  </p>
                                  <p className="text-xs text-slate-500">
                                    Emitido por:{' '}
                                    {textoResponsable(historial, 'CERTIFICADO', modulo.certificado.idCertificado)}
                                  </p>
                                </>
                              ) : (
                                '—'
                              )}
                            </td>
                          </tr>
                        ))}
                    </tbody>
                  </table>
                </div>

                <div className="mt-5 rounded-lg bg-slate-50 p-4">
                  <h4 className="mb-2 font-semibold">
                    Diploma del curso
                  </h4>

                  {matricula.diploma ? (
                    <div className="grid gap-2 text-sm md:grid-cols-2">
                      <p>
                        <strong>Código:</strong>{' '}
                        {matricula.diploma.codigoDiploma}
                      </p>
                      <p>
                        <strong>Estado:</strong>{' '}
                        {matricula.diploma.estado}
                      </p>
                      <p>
                        <strong>Fecha de emisión:</strong>{' '}
                        {matricula.diploma.fechaEmision ?? '—'}
                      </p>
                      <p>
                        <strong>Libro:</strong>{' '}
                        {matricula.diploma.libro ?? '—'}
                      </p>
                      <p>
                        <strong>Folio:</strong>{' '}
                        {matricula.diploma.folio ?? '—'}
                      </p>
                      <p>
                        <strong>N.º de registro:</strong>{' '}
                        {matricula.diploma.numeroRegistro ?? '—'}
                      </p>
                      <p className="md:col-span-2">
                        <strong>Emitido por:</strong>{' '}
                        {textoResponsable(historial, 'DIPLOMA', matricula.diploma.idDiploma)}
                      </p>
                    </div>
                  ) : (
                    <p className="text-sm text-slate-500">
                      No existe un diploma registrado para esta matrícula.
                    </p>
                  )}
                </div>
              </section>
            )
          })}
        </div>
      )}
    </div>
  )
}
