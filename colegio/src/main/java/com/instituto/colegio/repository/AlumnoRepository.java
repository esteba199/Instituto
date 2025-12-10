package com.instituto.colegio.repository;

import com.instituto.colegio.model.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
    
    // 1. Métodos para borrar
    @Transactional
    @Modifying
    void deleteByActivoFalse();
    
    @Transactional
    @Modifying
    @Query("DELETE FROM Alumno a WHERE a.fechaNacimiento < :fecha")
    int eliminarPorFechaNacimientoAntesDe(@Param("fecha") LocalDate fecha);
    
    // 2. Método de búsqueda con filtros
    List<Alumno> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(String nombre, String apellido);
    
    // 3. Consulta personalizada
    @Query("SELECT a FROM Alumno a WHERE a.curso.id = :cursoId AND a.activo = true ORDER BY a.apellido, a.nombre")
    List<Alumno> buscarPorCursoActivo(@Param("cursoId") Long cursoId);
    
    // Métodos adicionales
    List<Alumno> findByCursoId(Long cursoId);
    
    Long countByCursoIdAndActivoTrue(Long cursoId);
    
    @Query("SELECT a FROM Alumno a WHERE a.dni = :dni")
    Optional<Alumno> buscarPorDni(@Param("dni") String dni);
    
    List<Alumno> findByFechaNacimientoBetween(LocalDate inicio, LocalDate fin);

}