package com.instituto.colegio.service;

import com.instituto.colegio.model.Alumno;
import com.instituto.colegio.repository.AlumnoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AlumnoService {
    
    private final AlumnoRepository alumnoRepository;
    
    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }
    
    public List<Alumno> findAll() {
        return alumnoRepository.findAll();
    }
    
    public Page<Alumno> findAll(Pageable pageable) {
        return alumnoRepository.findAll(pageable);
    }
    
    public Optional<Alumno> findById(Long id) {
        return alumnoRepository.findById(id);
    }
    
    public Alumno save(Alumno alumno) {
        return alumnoRepository.save(alumno);
    }
    
    public void deleteById(Long id) {
        alumnoRepository.deleteById(id);
    }
    
    public void deleteLogically(Long id) {
        Optional<Alumno> alumno = findById(id);
        alumno.ifPresent(a -> {
            a.setActivo(false);
            save(a);
        });
    }
    
    public List<Alumno> findByNombreOrApellido(String texto) {
        return alumnoRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(texto, texto);
    }
    
    public List<Alumno> findByCursoId(Long cursoId) {
        return alumnoRepository.buscarPorCursoActivo(cursoId);
    }
    
    public Optional<Alumno> findByDni(String dni) {
        return alumnoRepository.buscarPorDni(dni);
    }
    
    public List<Alumno> findByFechaNacimientoBetween(LocalDate inicio, LocalDate fin) {
        return alumnoRepository.findByFechaNacimientoBetween(inicio, fin);
    }
    
    public long countByCursoId(Long cursoId) {
        return alumnoRepository.countByCursoIdAndActivoTrue(cursoId);
    }
    
    public void deleteInactiveAlumnos() {
        alumnoRepository.deleteByActivoFalse();
    }
    
    public int deleteByFechaNacimientoBefore(LocalDate fecha) {
        return alumnoRepository.eliminarPorFechaNacimientoAntesDe(fecha);
    }
    
    public Page<Alumno> search(String texto, Pageable pageable) {
        if (texto != null && !texto.trim().isEmpty()) {
            List<Alumno> resultados = findByNombreOrApellido(texto);
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), resultados.size());
            return new PageImpl<>(
                resultados.subList(start, end),
                pageable,
                resultados.size()
            );
        }
        return alumnoRepository.findAll(pageable);
    }
    
    public boolean existsByDni(String dni) {
        return alumnoRepository.buscarPorDni(dni).isPresent();
    }
}