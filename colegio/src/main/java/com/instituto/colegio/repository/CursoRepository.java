package com.instituto.colegio.repository;

import com.instituto.colegio.model.Curso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {
    
    // 1. Métodos con nomenclatura Spring Data
    List<Curso> findByNombreContainingIgnoreCase(String nombre);
    
    // CORRECCIÓN: Cambiar este método - ELIMINA el duplicado de abajo
    List<Curso> findByActivoTrueAndNombreContainingIgnoreCase(String nombre);
    
    // 2. Método con ordenación
    List<Curso> findByOrderByNombreAsc();
    
    // 3. Método de conteo
    Long countByActivoTrue();
    
    // 4. Método con agregación (top)
    List<Curso> findTop5ByOrderByIdDesc();
    
    // 5. Consulta personalizada con JPQL
    @Query("SELECT c FROM Curso c WHERE c.codigo = :codigo AND c.activo = true")
    Optional<Curso> buscarPorCodigoActivo(@Param("codigo") String codigo);
    
    // Métodos adicionales para paginación
    Page<Curso> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    
    // Estadísticas
    @Query("SELECT COUNT(c) FROM Curso c WHERE c.activo = :activo")
    Long contarPorEstado(@Param("activo") boolean activo);
    
    @Query("SELECT c FROM Curso c WHERE c.aulaAsignada = :aula")
    List<Curso> buscarPorAula(@Param("aula") String aula);
    
    // NUEVO: Método para obtener todos los cursos activos
    List<Curso> findByActivoTrue();
}