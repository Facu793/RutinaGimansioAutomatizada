import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { Aviso, Campo, Vacio } from '../components/ui'

const ejercicioVacio = { nombre: '', categoriaId: '' }

export default function DashboardPage() {
  const [nombre, setNombre] = useState('')
  const [alumnos, setAlumnos] = useState([])
  const [categorias, setCategorias] = useState([])
  const [ejercicio, setEjercicio] = useState(ejercicioVacio)
  const [errorLista, setErrorLista] = useState('')
  const [errorEjercicio, setErrorEjercicio] = useState('')
  const [aviso, setAviso] = useState('')
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)

  useEffect(() => {
    api('/api/categorias').then(setCategorias).catch((exception) => setErrorEjercicio(exception.message))
  }, [])

  useEffect(() => {
    const timer = setTimeout(async () => {
      setCargando(true)
      try {
        const consulta = nombre.trim() ? `?nombre=${encodeURIComponent(nombre.trim())}` : ''
        setAlumnos(await api(`/api/alumnos${consulta}`))
        setErrorLista('')
      } catch (exception) {
        setErrorLista(exception.message)
      } finally {
        setCargando(false)
      }
    }, 250)
    return () => clearTimeout(timer)
  }, [nombre])

  async function cargarEjercicio(event) {
    event.preventDefault()
    setGuardando(true)
    setErrorEjercicio('')
    setAviso('')
    try {
      await api('/api/ejercicios', {
        method: 'POST',
        body: JSON.stringify({ nombre: ejercicio.nombre, categoriaId: Number(ejercicio.categoriaId) }),
      })
      setEjercicio(ejercicioVacio)
      setAviso('Ejercicio cargado')
    } catch (exception) {
      setErrorEjercicio(exception.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <section className="inicio">
      <div className="inicio-acciones">
        <p className="eyebrow">Rutina</p>
        <Link className="acceso" to="/rutinas/nueva">
          <h2>Crear rutina</h2>
          <p>Elegí el alumno y armá los módulos.</p>
        </Link>
        <form className="card" onSubmit={cargarEjercicio}>
          <p className="eyebrow">Catálogo</p>
          <h2>Cargar ejercicio</h2>
          <Aviso>{aviso}</Aviso>
          <Aviso tipo="error">{errorEjercicio}</Aviso>
          <Campo label="Nombre">
            <input
              value={ejercicio.nombre}
              onChange={(event) => setEjercicio((actual) => ({ ...actual, nombre: event.target.value }))}
              maxLength={120}
              required
            />
          </Campo>
          <Campo label="Categoría">
            <select
              value={ejercicio.categoriaId}
              onChange={(event) => setEjercicio((actual) => ({ ...actual, categoriaId: event.target.value }))}
              required
            >
              <option value="">Elegí una categoría</option>
              {categorias.map((categoria) => <option key={categoria.id} value={categoria.id}>{categoria.nombre}</option>)}
            </select>
          </Campo>
          <div className="acciones">
            <button className="btn btn-primary" type="submit" disabled={guardando}>
              {guardando ? 'Guardando...' : 'Cargar ejercicio'}
            </button>
          </div>
        </form>
      </div>
      <div className="inicio-alumnos">
        <p className="eyebrow">Alumnos</p>
        <h2>Del gimnasio</h2>
        <input
          className="busqueda"
          value={nombre}
          onChange={(event) => setNombre(event.target.value)}
          placeholder="Buscar por nombre o apellido"
        />
        <Link className="btn btn-primary nuevo-alumno" to="/alumnos/nuevo">Nuevo alumno</Link>
        <Aviso tipo="error">{errorLista}</Aviso>
        {cargando ? <p>Cargando...</p> : null}
        {!cargando && alumnos.length === 0 ? <Vacio titulo="No hay alumnos" texto="Cargá el primero con el botón de arriba." /> : null}
        <Listado alumnos={alumnos} />
      </div>
    </section>
  )
}

function Listado({ alumnos }) {
  const caja = useRef(null)
  const [difumina, setDifumina] = useState(false)

  useEffect(() => {
    const elemento = caja.current
    if (!elemento) return undefined
    function medir() {
      setDifumina(elemento.scrollHeight - elemento.scrollTop - elemento.clientHeight > 8)
    }
    medir()
    const observer = new ResizeObserver(medir)
    observer.observe(elemento)
    elemento.addEventListener('scroll', medir, { passive: true })
    return () => {
      observer.disconnect()
      elemento.removeEventListener('scroll', medir)
    }
  }, [alumnos])

  if (alumnos.length === 0) return null

  return (
    <div className={difumina ? 'listado-scroll difumina' : 'listado-scroll'} ref={caja}>
      <div className="lista">
        {alumnos.map((alumno) => (
          <article key={alumno.id} className="item alumno-fila">
            <div>
              <strong>{alumno.apellido}, {alumno.nombre}</strong>
              <span>{alumno.edad} años · {alumno.telefono}</span>
            </div>
            <div className="acciones">
              <Link className="btn-icono" to={`/alumnos/${alumno.id}`} aria-label={`Ficha de ${alumno.nombre} ${alumno.apellido}`}>
                <Silueta />
              </Link>
              <Link className="btn btn-primary" to={`/rutinas/nueva?alumnoId=${alumno.id}`}>Crear rutina</Link>
            </div>
          </article>
        ))}
      </div>
    </div>
  )
}

function Silueta() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="12" cy="7.5" r="3.2" fill="currentColor" />
      <path fill="currentColor" d="M5.6 19.4c.7-3.5 3.1-5.3 6.4-5.3s5.7 1.8 6.4 5.3c.1.5-.3.9-.8.9H6.4c-.5 0-.9-.4-.8-.9z" />
    </svg>
  )
}
