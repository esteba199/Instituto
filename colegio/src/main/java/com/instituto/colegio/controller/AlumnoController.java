package com.instituto.colegio.controller;

import com.instituto.colegio.model.Alumno;
import com.instituto.colegio.model.Curso;
import com.instituto.colegio.repository.AlumnoRepository;
import com.instituto.colegio.repository.CursoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import javax.validation.Valid;  // CAMBIADO: javax en lugar de jakarta
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/alumnos")
public class AlumnoController {
    
    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;
    
    public AlumnoController(AlumnoRepository alumnoRepository, CursoRepository cursoRepository) {
        this.alumnoRepository = alumnoRepository;
        this.cursoRepository = cursoRepository;
    }
    
    // GET /alumnos - Listado paginado
    @GetMapping
    public String listarAlumnos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String buscar,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Alumno> alumnosPage;
        
        if (buscar != null && !buscar.isEmpty()) {
            List<Alumno> alumnos = alumnoRepository
                .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(buscar, buscar);
            alumnosPage = new PageImpl<>(
                alumnos.subList(
                    Math.min(page * size, alumnos.size()),
                    Math.min((page + 1) * size, alumnos.size())
                ),
                pageable,
                alumnos.size()
            );
            model.addAttribute("buscar", buscar);
        } else {
            alumnosPage = alumnoRepository.findAll(pageable);
        }
        
        model.addAttribute("alumnos", alumnosPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", alumnosPage.getTotalPages());
        model.addAttribute("totalItems", alumnosPage.getTotalElements());
        model.addAttribute("pageSize", size);
        
        return "alumnos/lista";
    }
    
    // GET /alumnos/nuevo - Formulario creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("alumno", new Alumno());
        // CAMBIO: Usar findByActivoTrue() en lugar de findByActivoTrueAndNombreContaining("")
        model.addAttribute("cursos", cursoRepository.findByActivoTrue());
        return "alumnos/nuevo";
    }
    
    @PostMapping("/crear")
    public String crearAlumno(@Valid @ModelAttribute Alumno alumno,
                            BindingResult result,
                            @RequestParam("cursoId") Long cursoId,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        
        System.out.println("=== DEBUG: Iniciando creación de alumno ===");
        System.out.println("Nombre: " + alumno.getNombre());
        System.out.println("Apellido: " + alumno.getApellido());
        System.out.println("DNI: " + alumno.getDni());
        System.out.println("Curso ID: " + cursoId);
        
        if (result.hasErrors()) {
            System.out.println("=== DEBUG: Errores de validación ===");
            result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
            model.addAttribute("cursos", cursoRepository.findByActivoTrue());
            return "alumnos/nuevo";
        }
        
        // Verificar si ya existe un alumno con el mismo DNI
        Optional<Alumno> alumnoExistente = alumnoRepository.buscarPorDni(alumno.getDni());
        if (alumnoExistente.isPresent()) {
            System.out.println("=== DEBUG: DNI ya existe ===");
            result.rejectValue("dni", "error.alumno", "Ya existe un alumno con este DNI");
            model.addAttribute("cursos", cursoRepository.findByActivoTrue());
            return "alumnos/nuevo";
        }
        
        // Asignar curso
        Optional<Curso> curso = cursoRepository.findById(cursoId);
        if (curso.isEmpty()) {
            System.out.println("=== DEBUG: Curso no encontrado ===");
            result.rejectValue("curso", "error.alumno", "Curso no válido");
            model.addAttribute("cursos", cursoRepository.findByActivoTrue());
            return "alumnos/nuevo";
        }
        
        alumno.setCurso(curso.get());
        alumno.setActivo(true);
        
        System.out.println("=== DEBUG: Intentando guardar alumno ===");
        System.out.println("Alumno a guardar: " + alumno);
        
        try {
            alumnoRepository.save(alumno);
            System.out.println("=== DEBUG: Alumno guardado exitosamente ===");
        } catch (Exception e) {
            System.out.println("=== DEBUG: Error al guardar ===");
            e.printStackTrace();
        }
        
        redirectAttributes.addFlashAttribute("mensaje", "Alumno creado exitosamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        
        return "redirect:/alumnos";
    }
    
    // GET /alumnos/editar/{id} - Formulario edición
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Optional<Alumno> alumno = alumnoRepository.findById(id);
        if (alumno.isEmpty()) {
            return "redirect:/alumnos";
        }
        
        model.addAttribute("alumno", alumno.get());
        // CAMBIO: Usar findByActivoTrue()
        model.addAttribute("cursos", cursoRepository.findByActivoTrue());
        
        return "alumnos/editar";
    }
    
    // POST /alumnos/modificar - Procesar modificación
    @PostMapping("/modificar")
    public String modificarAlumno(@Valid @ModelAttribute Alumno alumno,
                                BindingResult result,
                                @RequestParam("cursoId") Long cursoId,  // Agregar nombre explícito
                                RedirectAttributes redirectAttributes,
                                Model model) {
        
        if (result.hasErrors()) {
            // CAMBIO: Usar findByActivoTrue()
            model.addAttribute("cursos", cursoRepository.findByActivoTrue());
            return "alumnos/editar";
        }
        
        // Asignar curso
        Optional<Curso> curso = cursoRepository.findById(cursoId);
        if (curso.isEmpty()) {
            result.rejectValue("curso", "error.alumno", "Curso no válido");
            // CAMBIO: Usar findByActivoTrue()
            model.addAttribute("cursos", cursoRepository.findByActivoTrue());
            return "alumnos/editar";
        }
        
        alumno.setCurso(curso.get());
        alumnoRepository.save(alumno);
        
        // Log de modificación
        System.out.println("Alumno modificado: " + alumno.getId() + " - " + alumno.getNombreCompleto());
        
        redirectAttributes.addFlashAttribute("mensaje", "Alumno modificado exitosamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        
        return "redirect:/alumnos";
    }
    
   @GetMapping("/eliminar/{id}")
    public String eliminarAlumno(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        System.out.println("=== DEBUG ELIMINAR ===");
        System.out.println("ID recibido: " + id);
        
        Optional<Alumno> alumno = alumnoRepository.findById(id);
        
        if (alumno.isPresent()) {
            Alumno a = alumno.get();
            System.out.println("Alumno encontrado: " + a.getId() + " - " + a.getNombreCompleto());
            System.out.println("Estado actual: " + a.isActivo());
            
            a.setActivo(false); // Eliminación lógica
            
            try {
                alumnoRepository.save(a);
                System.out.println("Alumno marcado como inactivo");
                System.out.println("Nuevo estado: " + a.isActivo());
                
                // Verifica que se guardó
                Optional<Alumno> verificar = alumnoRepository.findById(id);
                if (verificar.isPresent()) {
                    System.out.println("Verificación - Estado en BD: " + verificar.get().isActivo());
                }
                
                redirectAttributes.addFlashAttribute("mensaje", "Alumno eliminado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
                
            } catch (Exception e) {
                System.out.println("Error al guardar: " + e.getMessage());
                e.printStackTrace();
                redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar alumno");
                redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            }
        } else {
            System.out.println("Alumno no encontrado con ID: " + id);
            redirectAttributes.addFlashAttribute("mensaje", "Alumno no encontrado");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/alumnos";
    }
    
    // Método para asociar alumno a curso
    @PostMapping("/asociar-curso")
    public String asociarCurso(@RequestParam Long alumnoId,
                             @RequestParam Long cursoId,
                             RedirectAttributes redirectAttributes) {
        
        Optional<Alumno> alumnoOpt = alumnoRepository.findById(alumnoId);
        Optional<Curso> cursoOpt = cursoRepository.findById(cursoId);
        
        if (alumnoOpt.isPresent() && cursoOpt.isPresent()) {
            Alumno alumno = alumnoOpt.get();
            alumno.setCurso(cursoOpt.get());
            alumnoRepository.save(alumno);
            
            redirectAttributes.addFlashAttribute("mensaje", "Alumno asociado al curso exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "Error al asociar alumno al curso");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/alumnos";
    }
    
    // Búsqueda avanzada por fecha de nacimiento
    @GetMapping("/busqueda-fecha")
    public String busquedaPorFecha(@RequestParam(required = false) String inicio,
                                 @RequestParam(required = false) String fin,
                                 Model model) {
        
        if (inicio != null && fin != null && !inicio.isEmpty() && !fin.isEmpty()) {
            LocalDate fechaInicio = LocalDate.parse(inicio);
            LocalDate fechaFin = LocalDate.parse(fin);
            List<Alumno> alumnos = alumnoRepository.findByFechaNacimientoBetween(fechaInicio, fechaFin);
            model.addAttribute("alumnos", alumnos);
        }
        
        return "alumnos/busqueda-fecha";
    }
}