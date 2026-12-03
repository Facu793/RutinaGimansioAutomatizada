package com.gestionrutina.rutina.entity;

import com.gestionrutina.ejercicio.entity.Ejercicio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "ejercicio_rutina")
public class EjercicioRutina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modulo_id", nullable = false)
    private ModuloRutina modulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ejercicio_id", nullable = false)
    private Ejercicio ejercicio;

    @Column(nullable = false)
    private int orden;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModalidadTrabajo modalidad;

    private Integer repeticiones;

    @Column(name = "duracion_segundos")
    private Integer duracionSegundos;

    @Column(precision = 8, scale = 2)
    private BigDecimal distancia;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidad_distancia", length = 20)
    private UnidadDistancia unidadDistancia;

    @Column(name = "porcentaje_rm", precision = 4, scale = 1)
    private BigDecimal porcentajeRm;

    @Column(name = "peso_calculado", precision = 6, scale = 2)
    private BigDecimal pesoCalculado;

    @Column(length = 300)
    private String escalera;

    @Column(name = "rm_escalera", precision = 6, scale = 2)
    private BigDecimal rmEscalera;

    @Column(length = 300)
    private String observaciones;

    public EjercicioRutina() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ModuloRutina getModulo() {
        return modulo;
    }

    public void setModulo(ModuloRutina modulo) {
        this.modulo = modulo;
    }

    public Ejercicio getEjercicio() {
        return ejercicio;
    }

    public void setEjercicio(Ejercicio ejercicio) {
        this.ejercicio = ejercicio;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }

    public ModalidadTrabajo getModalidad() {
        return modalidad;
    }

    public void setModalidad(ModalidadTrabajo modalidad) {
        this.modalidad = modalidad;
    }

    public Integer getRepeticiones() {
        return repeticiones;
    }

    public void setRepeticiones(Integer repeticiones) {
        this.repeticiones = repeticiones;
    }

    public Integer getDuracionSegundos() {
        return duracionSegundos;
    }

    public void setDuracionSegundos(Integer duracionSegundos) {
        this.duracionSegundos = duracionSegundos;
    }

    public BigDecimal getDistancia() {
        return distancia;
    }

    public void setDistancia(BigDecimal distancia) {
        this.distancia = distancia;
    }

    public UnidadDistancia getUnidadDistancia() {
        return unidadDistancia;
    }

    public void setUnidadDistancia(UnidadDistancia unidadDistancia) {
        this.unidadDistancia = unidadDistancia;
    }

    public BigDecimal getPorcentajeRm() {
        return porcentajeRm;
    }

    public void setPorcentajeRm(BigDecimal porcentajeRm) {
        this.porcentajeRm = porcentajeRm;
    }

    public BigDecimal getPesoCalculado() {
        return pesoCalculado;
    }

    public void setPesoCalculado(BigDecimal pesoCalculado) {
        this.pesoCalculado = pesoCalculado;
    }

    public String getEscalera() {
        return escalera;
    }

    public void setEscalera(String escalera) {
        this.escalera = escalera;
    }

    public BigDecimal getRmEscalera() {
        return rmEscalera;
    }

    public void setRmEscalera(BigDecimal rmEscalera) {
        this.rmEscalera = rmEscalera;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
