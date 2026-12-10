import ImportarHistoricoExcel from '../components/ImportarHistoricoExcel'
import { useEffect, useState, type FormEvent } from 'react'
import { useAuth } from '../auth/AuthContext'
import { clientesApi, type Cliente } from '../api/clientes'
import { cursosApi, type Curso } from '../api/cursos'
import { modulosApi, type Modulo } from '../api/modulos'
import { librosApi, type LibroResponse } from '../api/libros'
import {
  historicoApi,
  type CertificadoHistoricoRequest,
  type DiplomaHistoricoRequest,
} from '../api/historico'

type CertificadoFormulario = {
  idModulo: string
  idLibro: string
  folio: string
  numeroRegistro: string
  fechaEmision: string
  horasAcademicas: string
}

const certificadoVacio = (): CertificadoFormulario => ({
  idModulo: '',
  idLibro: '',
  folio: '',
  numeroRegistro: '',
  fechaEmision: '',
  horasAcademicas: '',
})

const textoError = (error: unknown) =>
  error instanceof Error ? error.message : 'Ocurrió un error inesperado'

const enteroOpcional = (valor: string) =>
  valor.trim() === '' ? null : Number(valor)

export default function RegistroHistorico() {
  const { puede } = useAuth()

  const [tipoCliente, setTipoCliente] = useState<'EXISTENTE' | 'NUEVO'>('EXISTENTE')
  const [documento, setDocumento] = useState('')
  const [clientes, setClientes] = useState<Cliente[]>([])
  const [idCliente, setIdCliente] = useState('')
  const [buscando, setBuscando] = useState(false)

  const [nombres, setNombres] = useState('')
  const [apellidoPaterno, setApellidoPaterno] = useState('')
  const [apellidoMaterno, setApellidoMaterno] = useState('')
  const [tipoDocumento, setTipoDocumento] = useState('DNI')
  const [numeroDocumento, setNumeroDocumento] = useState('')

  const [cursos, setCursos] = useState<Curso[]>([])
  const [idCurso, setIdCurso] = useState('')
  const [modulos, setModulos] = useState<Modulo[]>([])
  const [librosCurso, setLibrosCurso] = useState<LibroResponse[]>([])
  const [librosDiploma, setLibrosDiploma] = useState<LibroResponse[]>([])

  const [certificados, setCertificados] = useState<CertificadoFormulario[]>([])
  const [registrarDiploma, setRegistrarDiploma] = useState(false)
  const [diploma, setDiploma] = useState({
    idLibro: '',
    folio: '',
    numeroRegistro: '',
    fechaEmision: '',
    horasAcademicas: '',
  })

  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')

  const puedeCertificados = puede('CERTIFICADOS_EMITIR')
  const puedeDiplomas = puede('DIPLOMAS_EMITIR')
  const puedeCrearCliente = puede('CLIENTES_CREAR')

  useEffect(() => {
    async function cargarDatos() {
      try {
        setCargando(true)
        const [listaCursos, listaLibrosCurso, listaLibrosDiploma] =
          await Promise.all([
            cursosApi.listar(),
            librosApi.listar('CURSO'),
            librosApi.listar('DIPLOMA'),
          ])

        setCursos(listaCursos)
        setLibrosCurso(listaLibrosCurso)
        setLibrosDiploma(listaLibrosDiploma)
      } catch (e) {
        setError(textoError(e))
      } finally {
        setCargando(false)
      }
    }

    void cargarDatos()
  }, [])

  useEffect(() => {
    setModulos([])
    setCertificados([])

    if (!idCurso) return

    let vigente = true

    async function cargarModulos() {
      try {
        const datos = await modulosApi.listar(Number(idCurso))
        if (vigente) setModulos(datos)
      } catch (e) {
        if (vigente) setError(textoError(e))
      }
    }

    void cargarModulos()

    return () => {
      vigente = false
    }
  }, [idCurso])

  async function buscarCliente() {
    if (!documento.trim()) {
      setError('Ingresa el documento del cliente.')
      return
    }

    setBuscando(true)
    setError('')
    setClientes([])
    setIdCliente('')

    try {
      const datos = await clientesApi.porDocumento(documento.trim())
      setClientes(datos)

      if (datos.length === 0) {
        setError('No se encontraron clientes con ese documento.')
      }
    } catch (e) {
      setError(textoError(e))
    } finally {
      setBuscando(false)
    }
  }

  function actualizarCertificado(
    indice: number,
    campo: keyof CertificadoFormulario,
    valor: string
  ) {
    setCertificados(actuales =>
      actuales.map((item, i) =>
        i === indice ? { ...item, [campo]: valor } : item
      )
    )
  }

  
function seleccionarModulo(indice: number, idModulo: string) {
  const moduloSeleccionado = modulos.find(
    modulo => modulo.idModulo === Number(idModulo)
  )

  setCertificados(actuales =>
    actuales.map((certificado, i) =>
      i === indice
        ? {
            ...certificado,
            idModulo,
            horasAcademicas: moduloSeleccionado
              ? String(moduloSeleccionado.horasAcademicas ?? '')
              : '',
          }
        : certificado
    )
  )
}


  async function guardar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setError('')
    setExito('')

    if (!puedeCertificados) {
      setError('No tienes permiso para registrar información histórica.')
      return
    }

    if (!idCurso) {
      setError('Selecciona un curso.')
      return
    }

    if (tipoCliente === 'EXISTENTE' && !idCliente) {
      setError('Selecciona un cliente existente.')
      return
    }

    if (tipoCliente === 'NUEVO' && (!nombres.trim() || !apellidoPaterno.trim())) {
      setError('Los nombres y el apellido paterno son obligatorios.')
      return
    }

    if (tipoCliente === 'NUEVO' && !puedeCrearCliente) {
      setError('No tienes permiso para registrar clientes nuevos.')
      return
    }

    if (certificados.length === 0 && !registrarDiploma) {
      setError('Agrega al menos un certificado o un diploma.')
      return
    }

    if (registrarDiploma && !puedeDiplomas) {
      setError('No tienes permiso para registrar diplomas.')
      return
    }

    const modulosElegidos = certificados.map(c => c.idModulo)

    if (new Set(modulosElegidos).size !== modulosElegidos.length) {
      setError('No puedes registrar dos certificados del mismo módulo.')
      return
    }

    for (const certificado of certificados) {
      if (
        !certificado.idModulo ||
        !certificado.idLibro ||
        !certificado.fechaEmision
      ) {
        setError('Completa el módulo, libro y fecha de cada certificado.')
        return
      }
    }

    if (
      registrarDiploma &&
      (!diploma.idLibro || !diploma.fechaEmision)
    ) {
      setError('Completa el libro y la fecha del diploma.')
      return
    }

    const certificadosEnviar: CertificadoHistoricoRequest[] =
      certificados.map(c => ({
        idModulo: Number(c.idModulo),
        idLibro: Number(c.idLibro),
        folio: enteroOpcional(c.folio),
        numeroRegistro: c.numeroRegistro.trim() || null,
        fechaEmision: c.fechaEmision,
        horasAcademicas: enteroOpcional(c.horasAcademicas),
      }))

    const diplomaEnviar: DiplomaHistoricoRequest | null =
      registrarDiploma
        ? {
            idLibro: Number(diploma.idLibro),
            folio: enteroOpcional(diploma.folio),
            numeroRegistro: diploma.numeroRegistro.trim() || null,
            fechaEmision: diploma.fechaEmision,
            horasAcademicas: enteroOpcional(diploma.horasAcademicas),
          }
        : null

    setGuardando(true)

    try {
      await historicoApi.registrar({
        idCliente: tipoCliente === 'EXISTENTE' ? Number(idCliente) : null,
        cliente: tipoCliente === 'NUEVO'
          ? {
              tipoDocumento: tipoDocumento.trim() || null,
              numeroDocumento: numeroDocumento.trim() || null,
              nombres: nombres.trim(),
              apellidoPaterno: apellidoPaterno.trim(),
              apellidoMaterno: apellidoMaterno.trim() || null,
            }
          : null,
        idCurso: Number(idCurso),
        certificados: certificadosEnviar,
        diploma: diplomaEnviar,
      })

      setExito('Registro histórico guardado correctamente.')
      setCertificados([])
      setRegistrarDiploma(false)
      setDiploma({
        idLibro: '',
        folio: '',
        numeroRegistro: '',
        fechaEmision: '',
        horasAcademicas: '',
      })
    } catch (e) {
      setError(textoError(e))
    } finally {
      setGuardando(false)
    }
  }

  if (!puedeCertificados) {
    return <p>No tienes permiso para registrar información histórica.</p>
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">
          Registro Histórico
        </h1>
        <p className="mt-1 text-sm text-slate-600">
          Digitalización de certificados y diplomas de los libros físicos de OEGPP.
        </p>
      </div>
      <ImportarHistoricoExcel />

      {error && (
        <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      {exito && (
        <div role="status" className="rounded-lg bg-green-50 p-4 text-green-700">
          {exito}
        </div>
      )}

      {cargando ? (
        <p>Cargando cursos y libros...</p>
      ) : (
        <form onSubmit={guardar} className="space-y-6">
          <section className="rounded-xl border bg-white p-5 shadow-sm">
            <h2 className="mb-4 text-lg font-semibold">1. Datos del cliente</h2>

            <div className="mb-4 flex flex-wrap gap-5">
              <label className="flex items-center gap-2">
                <input
                  type="radio"
                  checked={tipoCliente === 'EXISTENTE'}
                  onChange={() => setTipoCliente('EXISTENTE')}
                />
                Cliente existente
              </label>

              <label className="flex items-center gap-2">
                <input
                  type="radio"
                  checked={tipoCliente === 'NUEVO'}
                  disabled={!puedeCrearCliente}
                  onChange={() => setTipoCliente('NUEVO')}
                />
                Cliente antiguo (nuevo registro)
              </label>
            </div>

            {tipoCliente === 'EXISTENTE' ? (
              <div className="space-y-3">
                <div className="flex flex-wrap gap-2">
                  <input
                    value={documento}
                    onChange={e => setDocumento(e.target.value)}
                    placeholder="DNI o número de documento"
                    className="min-w-64 flex-1 rounded-lg border px-3 py-2"
                  />
                  <button
                    type="button"
                    onClick={buscarCliente}
                    disabled={buscando}
                    className="rounded-lg bg-slate-800 px-4 py-2 text-white"
                  >
                    {buscando ? 'Buscando...' : 'Buscar cliente'}
                  </button>
                </div>

                {clientes.length > 0 && (
                  <select
                    value={idCliente}
                    onChange={e => setIdCliente(e.target.value)}
                    className="w-full rounded-lg border px-3 py-2"
                    required
                  >
                    <option value="">Selecciona el cliente</option>
                    {clientes.map(c => (
                      <option key={c.idCliente} value={c.idCliente}>
                        {c.nombreCompleto} - {c.numeroDocumento}
                      </option>
                    ))}
                  </select>
                )}
              </div>
            ) : (
              <div className="grid gap-3 md:grid-cols-2">
                <input
                  value={nombres}
                  onChange={e => setNombres(e.target.value)}
                  placeholder="Nombres *"
                  maxLength={100}
                  required
                  className="rounded-lg border px-3 py-2"
                />
                <input
                  value={apellidoPaterno}
                  onChange={e => setApellidoPaterno(e.target.value)}
                  placeholder="Apellido paterno *"
                  maxLength={100}
                  required
                  className="rounded-lg border px-3 py-2"
                />
                <input
                  value={apellidoMaterno}
                  onChange={e => setApellidoMaterno(e.target.value)}
                  placeholder="Apellido materno"
                  maxLength={100}
                  className="rounded-lg border px-3 py-2"
                />
                <select
                  value={tipoDocumento}
                  onChange={e => setTipoDocumento(e.target.value)}
                  className="rounded-lg border px-3 py-2"
                >
                  <option value="DNI">DNI</option>
                  <option value="CE">Carné de extranjería</option>
                  <option value="PASAPORTE">Pasaporte</option>
                </select>
                <input
                  value={numeroDocumento}
                  onChange={e => setNumeroDocumento(e.target.value)}
                  placeholder="Número de documento (opcional)"
                  maxLength={20}
                  className="rounded-lg border px-3 py-2 md:col-span-2"
                />
              </div>
            )}
          </section>

          <section className="rounded-xl border bg-white p-5 shadow-sm">
            <h2 className="mb-4 text-lg font-semibold">2. Curso académico</h2>
            <select
              value={idCurso}
              onChange={e => setIdCurso(e.target.value)}
              required
              className="w-full rounded-lg border px-3 py-2"
            >
              <option value="">Selecciona un curso</option>
              {cursos.map(c => (
                <option key={c.idCurso} value={c.idCurso}>
                  {c.codigo} - {c.nombre}
                </option>
              ))}
            </select>
          </section>

          <section className="rounded-xl border bg-white p-5 shadow-sm">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
              <h2 className="text-lg font-semibold">3. Certificados de módulos</h2>
              <button
                type="button"
                disabled={!idCurso || modulos.length === 0}
                onClick={() =>
                  setCertificados(actuales => [...actuales, certificadoVacio()])
                }
                className="rounded-lg bg-emerald-600 px-4 py-2 text-sm text-white disabled:opacity-50"
              >
                + Agregar certificado
              </button>
            </div>

            {certificados.length === 0 && (
              <p className="text-sm text-slate-500">
                No se han agregado certificados.
              </p>
            )}

            {certificados.map((certificado, indice) => (
              <div
                key={indice}
                className="mb-4 rounded-lg border border-slate-200 p-4"
              >
                <div className="mb-3 flex items-center justify-between">
                  <h3 className="font-medium">
                    Certificado {indice + 1}
                  </h3>
                  <button
                    type="button"
                    onClick={() =>
                      setCertificados(actuales =>
                        actuales.filter((_, i) => i !== indice)
                      )
                    }
                    className="text-sm text-red-600"
                  >
                    Quitar
                  </button>
                </div>

                <div className="grid gap-3 md:grid-cols-2">
                  <label className="space-y-1 text-sm">
                    <span>Módulo *</span>
                    
<select
  value={certificado.idModulo}
  onChange={e =>
    seleccionarModulo(indice, e.target.value)
  }
  required
  className="w-full rounded-lg border px-3 py-2"
>

                      <option value="">Selecciona un módulo</option>
                      {modulos.map(m => (
                        <option key={m.idModulo} value={m.idModulo}>
                          {m.codigo} - {m.nombre}
                        </option>
                      ))}
                    </select>
                  </label>

                  <label className="space-y-1 text-sm">
                    <span>Libro de curso *</span>
                    <select
                      value={certificado.idLibro}
                      onChange={e =>
                        actualizarCertificado(indice, 'idLibro', e.target.value)
                      }
                      required
                      className="w-full rounded-lg border px-3 py-2"
                    >
                      <option value="">Selecciona un libro</option>
                      {librosCurso.map(l => (
                        <option key={l.idLibro} value={l.idLibro}>
                          {l.nombre} - N.º {l.numero}
                        </option>
                      ))}
                    </select>
                  </label>

                  <label className="space-y-1 text-sm">
                    <span>Folio</span>
                    <input
                      type="number"
                      min="1"
                      step="1"
                      value={certificado.folio}
                      onChange={e =>
                        actualizarCertificado(indice, 'folio', e.target.value)
                      }
                      className="w-full rounded-lg border px-3 py-2"
                    />
                  </label>

                  <label className="space-y-1 text-sm">
                    <span>Número de registro</span>
                    <input
                      maxLength={50}
                      value={certificado.numeroRegistro}
                      onChange={e =>
                        actualizarCertificado(indice, 'numeroRegistro', e.target.value)
                      }
                      className="w-full rounded-lg border px-3 py-2"
                    />
                  </label>

                  <label className="space-y-1 text-sm">
                    <span>Fecha de emisión *</span>
                    <input
                      type="date"
                      required
                      max={new Date().toLocaleDateString('en-CA')}
                      value={certificado.fechaEmision}
                      onChange={e =>
                        actualizarCertificado(indice, 'fechaEmision', e.target.value)
                      }
                      className="w-full rounded-lg border px-3 py-2"
                    />
                  </label>

                  <label className="space-y-1 text-sm">
                    <span>Horas académicas</span>
                    <input
                      type="number"
                      min="1"
                      step="1"
                      value={certificado.horasAcademicas}
                      onChange={e =>
                        actualizarCertificado(indice, 'horasAcademicas', e.target.value)
                      }
                      className="w-full rounded-lg border px-3 py-2"
                    />
                  </label>
                </div>
              </div>
            ))}
          </section>

          <section className="rounded-xl border bg-white p-5 shadow-sm">
            <h2 className="mb-4 text-lg font-semibold">4. Diploma</h2>

            <label className="mb-4 flex items-center gap-2">
              <input
                type="checkbox"
                checked={registrarDiploma}
                disabled={!puedeDiplomas}
                onChange={e => setRegistrarDiploma(e.target.checked)}
              />
              Registrar diploma del curso
            </label>

            {registrarDiploma && (
              <div className="grid gap-3 md:grid-cols-2">
                <label className="space-y-1 text-sm">
                  <span>Libro de diplomas *</span>
                  <select
                    value={diploma.idLibro}
                    onChange={e =>
                      setDiploma(actual => ({
                        ...actual,
                        idLibro: e.target.value,
                      }))
                    }
                    required
                    className="w-full rounded-lg border px-3 py-2"
                  >
                    <option value="">Selecciona un libro</option>
                    {librosDiploma.map(l => (
                      <option key={l.idLibro} value={l.idLibro}>
                        {l.nombre} - N.º {l.numero}
                      </option>
                    ))}
                  </select>
                </label>

                <label className="space-y-1 text-sm">
                  <span>Folio</span>
                  <input
                    type="number"
                    min="1"
                    step="1"
                    value={diploma.folio}
                    onChange={e =>
                      setDiploma(actual => ({
                        ...actual,
                        folio: e.target.value,
                      }))
                    }
                    className="w-full rounded-lg border px-3 py-2"
                  />
                </label>

                <label className="space-y-1 text-sm">
                  <span>Número de registro</span>
                  <input
                    maxLength={50}
                    value={diploma.numeroRegistro}
                    onChange={e =>
                      setDiploma(actual => ({
                        ...actual,
                        numeroRegistro: e.target.value,
                      }))
                    }
                    className="w-full rounded-lg border px-3 py-2"
                  />
                </label>

                <label className="space-y-1 text-sm">
                  <span>Fecha de emisión *</span>
                  <input
                    type="date"
                    required
                    max={new Date().toLocaleDateString('en-CA')}
                    value={diploma.fechaEmision}
                    onChange={e =>
                      setDiploma(actual => ({
                        ...actual,
                        fechaEmision: e.target.value,
                      }))
                    }
                    className="w-full rounded-lg border px-3 py-2"
                  />
                </label>

                <label className="space-y-1 text-sm">
                  <span>Horas académicas</span>
                  <input
                    type="number"
                    min="1"
                    step="1"
                    value={diploma.horasAcademicas}
                    onChange={e =>
                      setDiploma(actual => ({
                        ...actual,
                        horasAcademicas: e.target.value,
                      }))
                    }
                    className="w-full rounded-lg border px-3 py-2"
                  />
                </label>
              </div>
            )}
          </section>

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={guardando}
              className="rounded-lg bg-emerald-700 px-6 py-3 font-semibold text-white disabled:opacity-50"
            >
              {guardando ? 'Guardando...' : 'Guardar registro histórico'}
            </button>
          </div>
        </form>
      )}
    </div>
  )
}
