package com.dam.jobtrack.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "OFERTA")
public class Oferta implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "fechaPostulacion", nullable = false)
    private LocalDate fechaPostulacion;

    @Column(name = "enlace")
    private String enlace;

    @Column(name = "salario")
    private BigDecimal salario;

    @OneToMany(mappedBy = "ofertaObj", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Entrevista> entrevistas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Nota> listaNotas = new ArrayList<>();

    // Campos transitorios de compatibilidad con la capa UI actual
    @Transient
    private Integer idEmpresa;

    @Transient
    private String nombreEmpresa;

    @Transient
    private String notas;

    public Oferta() {
    }

    public Oferta(Integer id, Integer idEmpresa, String titulo, String descripcion,
                  String estado, LocalDate fechaPostulacion, String enlace,
                  BigDecimal salario, String notas) {
        this.id = id;
        this.idEmpresa = idEmpresa;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaPostulacion = fechaPostulacion;
        this.enlace = enlace;
        this.salario = salario;
        this.notas = notas;
    }

    // Métodos helper de bidireccionalidad (Tema 5)
    public void addEntrevista(Entrevista entrevista) {
        entrevista.setOfertaObj(this);
        this.entrevistas.add(entrevista);
    }

    public void addNota(Nota nota) {
        nota.setOferta(this);
        this.listaNotas.add(nota);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
        if (empresa != null) {
            this.idEmpresa = empresa.getId();
            this.nombreEmpresa = empresa.getNombre();
        }
    }

    public Integer getIdEmpresa() {
        if (empresa != null && empresa.getId() != null) {
            return empresa.getId();
        }
        return idEmpresa;
    }

    public void setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public String getNombreEmpresa() {
        if (empresa != null && empresa.getNombre() != null) {
            return empresa.getNombre();
        }
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaPostulacion() {
        return fechaPostulacion;
    }

    public void setFechaPostulacion(LocalDate fechaPostulacion) {
        this.fechaPostulacion = fechaPostulacion;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public List<Entrevista> getEntrevistas() {
        return entrevistas;
    }

    public void setEntrevistas(List<Entrevista> entrevistas) {
        this.entrevistas = entrevistas;
    }

    public List<Nota> getListaNotas() {
        return listaNotas;
    }

    public void setListaNotas(List<Nota> listaNotas) {
        this.listaNotas = listaNotas;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    @Override
    public String toString() {
        return "Oferta{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}
