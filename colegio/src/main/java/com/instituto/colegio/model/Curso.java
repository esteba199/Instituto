package com.instituto.colegio.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cursos")
public class Curso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curso")
    private Long id;
    
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;
    
    @Column(name = "codigo", unique = true, nullable = false, length = 20)
    private String codigo;
    
    @Column(name = "descripcion", length = 500)
    private String descripcion;
    
    @Column(name = "aula_asignada", length = 50)
    private String aulaAsignada;
    
    @Column(name = "horario", length = 100)
    private String horario;
    
    @Column(name = "activo", nullable = false)
    private boolean activo = true;
    
    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Alumno> alumnos = new ArrayList<>();
    
    // Constructores
    public Curso() {}
    
    public Curso(String nombre, String codigo, String descripcion, String aulaAsignada, String horario) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.aulaAsignada = aulaAsignada;
        this.horario = horario;
    }
    
    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public String getAulaAsignada() { return aulaAsignada; }
    public void setAulaAsignada(String aulaAsignada) { this.aulaAsignada = aulaAsignada; }
    
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    
    public List<Alumno> getAlumnos() { return alumnos; }
    public void setAlumnos(List<Alumno> alumnos) { this.alumnos = alumnos; }
}