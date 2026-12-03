import { textoTiempo } from './formato'

const PORCENTAJE = '(\\d{1,3}(?:\\.\\d)?)(?![\\d.])'
const POR = '(?:x|×|\\*|@|al(?![a-z])|a(?![a-z]))'
// Lo que no puede venir después de un rango: si aparece, ese número es el escalón siguiente.
const OTRO_ESCALON = `(?!\\s*(?:${POR}|[rsmk:'"]))`
const CARGA = `(?:\\s*${POR}\\s*${PORCENTAJE}\\s*%?(\\s*(-|y|a|/|,)\\s*${PORCENTAJE}\\s*%?${OTRO_ESCALON})?)?`
const FIN_UNIDAD = '(?![a-wyz])'
const SEPARADOR = /[\s,;/y+|-]*/y

// Cada modalidad define cómo se escribe un valor, cómo se lee y cómo se muestra.
const MODALIDADES = {
  REPETICIONES: {
    valor: `(\\d{1,3}(?!\\d)(?:\\s*(?:repeticiones|reps?)\\.?${FIN_UNIDAD})?)`,
    leer: (texto) => ({ valor: parseInt(texto, 10), unidad: '' }),
    maximo: 999,
    mostrar: ({ valor }) => `${valor}`,
    mostrarSinCarga: ({ valor }) => `${valor} repeticiones`,
    ejemplo: '8x50 6x60 4x70-75',
  },
  TIEMPO: {
    valor: `(\\d{1,4}:[0-5]\\d(?!\\d)|\\d{1,4}min\\d{1,2}(?:seg|s)?${FIN_UNIDAD}|\\d{1,4}\\s*(?:minutos?|min|m|')${FIN_UNIDAD}|\\d{1,5}\\s*(?:segundos?|segs?|s|")${FIN_UNIDAD}|\\d{1,5}(?!\\d))`,
    leer: leerTiempo,
    maximo: 86400,
    mostrar: ({ valor }) => textoTiempo(valor),
    ejemplo: '60x50 45x60 1:30',
  },
  DISTANCIA: {
    valor: `(\\d{1,4}(?:\\.\\d{1,2})?(?![\\d.])(?:\\s*(?:kil[oó]metros?|kms?|metros?|mts?|m)${FIN_UNIDAD})?)`,
    leer: leerDistancia,
    maximo: 9999.99,
    mostrar: ({ valor, unidad }) => `${valor} ${unidad}`,
    ejemplo: '400x50 200x60 1km',
  },
}

function leerTiempo(texto) {
  const partes = texto.match(/^(\d+)(?:\s*(:|m|'))?[a-z]*(\d+)?/)
  const segundos = partes[2] ? Number(partes[1]) * 60 + Number(partes[3] || 0) : Number(partes[1])
  return { valor: segundos, unidad: 's' }
}

function leerDistancia(texto, unidadDistancia) {
  const letra = texto.match(/[km]/)?.[0]
  const porDefecto = unidadDistancia === 'METROS' ? 'm' : 'km'
  return { valor: parseFloat(texto), unidad: letra ? { k: 'km', m: 'm' }[letra] : porDefecto }
}

function normalizar(texto, modalidad) {
  let limpio = String(texto || '').toLowerCase().replace(/[–—]/g, '-')
  // Coma decimal en los porcentajes ("x72,5"); dos pasadas por si el rango lleva dos.
  const decimal = new RegExp(`(${POR}\\s*(?:\\d{1,3}(?:\\.\\d)?\\s*%?\\s*[-ya/]\\s*)?\\d{1,3}),5(?!\\d|\\s*${POR})`, 'g')
  limpio = limpio.replace(decimal, '$1.5').replace(decimal, '$1.5')
  if (modalidad === 'DISTANCIA') {
    limpio = limpio.replace(/(\d),(\d{1,2})(?=\s*k)/g, '$1.$2')
  }
  return limpio.trim()
}

// Devuelve los escalones, [] si no hay texto o null si no se entiende.
// Acepta, por ejemplo: "8x50 6x60 4x70-75" y "8 al 50% - 6 al 60% - 4 al 70 y 75%".
export function leerEscalera(texto, modalidad, unidadDistancia) {
  const tipo = MODALIDADES[modalidad]
  const limpio = normalizar(texto, modalidad)
  const patron = new RegExp(tipo.valor + CARGA, 'y')
  const escalones = []
  let posicion = 0
  while (posicion < limpio.length) {
    patron.lastIndex = posicion
    const match = patron.exec(limpio)
    if (!match) return null
    let fin = patron.lastIndex
    let desde = match[2] === undefined ? null : Number(match[2])
    let hasta = match[5] === undefined ? null : Number(match[5])
    // "8x50, 6, 4": tras coma o guion, un número menor o mayor a 100 es otro escalón, no un rango.
    if (hasta !== null && /[-,]/.test(match[4]) && (hasta <= desde || hasta > 100)) {
      fin -= match[3].length
      hasta = null
    }
    if (hasta !== null && hasta < desde) [desde, hasta] = [hasta, desde]
    if (hasta === desde) hasta = null
    if ([desde, hasta].some((valor) => valor !== null && (valor < 1 || valor > 100))) return null
    const { valor, unidad } = tipo.leer(match[1], unidadDistancia)
    if (valor <= 0 || valor > tipo.maximo) return null
    escalones.push({ valor, unidad, desde, hasta })

    SEPARADOR.lastIndex = fin
    SEPARADOR.exec(limpio)
    const separado = SEPARADOR.lastIndex > fin || /[\s%]/.test(limpio[fin - 1])
    if (!separado && fin < limpio.length) return null
    posicion = SEPARADOR.lastIndex
  }
  return escalones.length > 20 || escaleraParaApi(escalones).length > 300 ? null : escalones
}

export function escaleraParaApi(escalones) {
  return escalones.map(({ valor, unidad, desde, hasta }) => (
    `${valor}${unidad}${desde === null ? '' : `x${desde}`}${hasta === null ? '' : `-${hasta}`}`
  )).join(' ')
}

export function ejemploEscalera(modalidad) {
  return MODALIDADES[modalidad].ejemplo
}

function rango(desde, hasta) {
  return hasta === null ? `${desde}` : `${desde} a ${hasta}`
}

export function textoEscalon(escalon, modalidad, rm) {
  const tipo = MODALIDADES[modalidad]
  const { desde, hasta } = escalon
  if (desde === null) return (tipo.mostrarSinCarga || tipo.mostrar)(escalon)
  const texto = `${tipo.mostrar(escalon)} al ${rango(desde, hasta)}%`
  if (!rm) return texto
  const peso = (porcentaje) => Math.round(Number((rm * porcentaje).toFixed(4))) / 100
  return `${texto} · ${rango(peso(desde), hasta === null ? null : peso(hasta))} kg`
}
