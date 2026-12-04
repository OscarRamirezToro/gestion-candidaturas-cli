package com.dam.jobtrack.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "ENTREVISTA")
public class Entrevista implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_oferta", nullable = false)
    private Oferta ofertaObj;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    @Column(name = "resultado")
    private String resultado;

    @Transient
    private int idOferta;

    @Transient
    private String oferta;

    @Transient
    private String empresa;

    public Entrevista() {
    }

    public Entrevista(Integer id, int idOferta, LocalDate fecha, String tipo, String notas,
                      String resultado, String oferta, String empresa) {
        this.id = id;
        this.idOferta = idOferta;
        this.fecha = fecha;
        this.tipo = tipo;
        this.notas = notas;
        this.resultado = resultado;
        this.oferta = oferta;
        this.empresa = empresa;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Oferta getOfertaObj() {
        return ofertaObj;
    }

    public void setOfertaObj(Oferta ofertaObj) {
        this.ofertaObj = ofertaObj;
        if (ofertaObj != null) {
            if (ofertaObj.getId() != null) {
                this.idOferta = ofertaObj.getId();
            }
            this.oferta = ofertaObj.getTitulo();
            this.empresa = ofertaObj.getNombreEmpresa();
        }
    }

    public int getIdOferta() {
        if (ofertaObj != null && ofertaObj.getId() != null) {
            return ofertaObj.getId();
        }
        return idOferta;
    }

    public void setIdOferta(int idOferta) {
        this.idOferta = idOferta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    // Métodos puente de compatibilidad con el antiguo record Entrevista
    public Integer id() {
        return id;
    }

    public int idOferta() {
        return getIdOferta();
    }

    public LocalDate fecha() {
        return fecha;
    }

    public String tipo() {
        return tipo;
    }

    public String notas() {
        return notas;
    }

    public String resultado() {
        return resultado;
    }

    public String resultadoVisible() {
        return resultado == null || resultado.isBlank() ? "Pendiente" : resultado;
    }

    public String oferta() {
        return (ofertaObj != null && ofertaObj.getTitulo() != null) ? ofertaObj.getTitulo() : oferta;
    }

    public String empresa() {
        return (ofertaObj != null && ofertaObj.getNombreEmpresa() != null) ? ofertaObj.getNombreEmpresa() : empresa;
    }

    @Override
    public String toString() {
        return "Entrevista{" +
                "id=" + id +
                ", fecha=" + fecha +
                ", tipo='" + tipo + '\'' +
                ", resultado='" + resultado + '\'' +
                '}';
    }
}
