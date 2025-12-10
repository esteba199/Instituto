package com.instituto.colegio.service;

import com.instituto.colegio.model.Curso;
import com.instituto.colegio.repository.CursoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CursoService {
    
    private final CursoRepository cursoRepository;
    
    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }
    
    public List<Curso> findAll() {
        return cursoRepository.findAll();
    }
    
    public Page<Curso> findAll(Pageable pageable) {
        return cursoRepository.findAll(pageable);
    }
    
    public Optional<Curso> findById(Long id) {
        return cursoRepository.findById(id);
    }
    
    public Curso save(Curso curso) {
        return cursoRepository.save(curso);
    }
    
    public void deleteById(Long id) {
        cursoRepository.deleteById(id);
    }
    
    public void deleteLogically(Long id) {
        Optional<Curso> curso = findById(id);
        curso.ifPresent(c -> {
            c.setActivo(false);
            save(c);
        });
    }
    
    public List<Curso> findByNombreContaining(String nombre) {
        return cursoRepository.findByNombreContainingIgnoreCase(nombre);
    }
    
    public List<Curso> findActiveCursos() {
        return cursoRepository.findByActivoTrueAndNombreContainingIgnoreCase("");
    }
    
    public List<Curso> findAllOrderedByName() {
        return cursoRepository.findByOrderByNombreAsc();
    }
    
    public long countActiveCursos() {
        return cursoRepository.countByActivoTrue();
    }
    
    public List<Curso> findLatest5Cursos() {
        return cursoRepository.findTop5ByOrderByIdDesc();
    }
    
    public Optional<Curso> findByCodigo(String codigo) {
        return cursoRepository.buscarPorCodigoActivo(codigo);
    }
    
    public List<Curso> findByAula(String aula) {
        return cursoRepository.buscarPorAula(aula);
    }
    
    public boolean existsByCodigo(String codigo) {
        return cursoRepository.buscarPorCodigoActivo(codigo).isPresent();
    }
    
    public Page<Curso> search(String nombre, Pageable pageable) {
        if (nombre != null && !nombre.trim().isEmpty()) {
            return cursoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
        }
        return cursoRepository.findAll(pageable);
    }
}