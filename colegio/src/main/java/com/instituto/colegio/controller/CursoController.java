package com.instituto.colegio.controller;

import com.instituto.colegio.model.Curso;
import com.instituto.colegio.model.Alumno;
import com.instituto.colegio.repository.CursoRepository;
import com.instituto.colegio.repository.AlumnoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cursos")
public class CursoController {
    
    private final CursoRepository cursoRepository;
    private final AlumnoRepository alumnoRepository;
    
    public CursoController(CursoRepository cursoRepository, AlumnoRepository alumnoRepository) {
        this.cursoRepository = cursoRepository;
        this.alumnoRepository = alumnoRepository;
    }
    
    // GET /cursos  Listado paginado
    @GetMapping
    public String listarCursos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nombre,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Curso> cursosPage;
        
        if (nombre != null && !nombre.isEmpty()) {
            cursosPage = cursoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
            model.addAttribute("nombre", nombre);
        } else {
            cursosPage = cursoRepository.findAll(pageable);
        }
        
        model.addAttribute("cursos", cursosPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", cursosPage.getTotalPages());
        model.addAttribute("totalItems", cursosPage.getTotalElements());
        model.addAttribute("pageSize", size);
        
        return "cursos/lista";
    }
    
    // GET /cursos/nuevo  Formulario creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("curso", new Curso());
        return "cursos/nuevo";
    }
    
    // POST /cursos/crear  Procesar creación
    @PostMapping("/crear")
    public String crearCurso(@Valid @ModelAttribute Curso curso,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "cursos/nuevo";
        }
        
        // Verificar si ya existe un curso con el mismo código
        Optional<Curso> cursoExistente = cursoRepository.buscarPorCodigoActivo(curso.getCodigo());
        if (cursoExistente.isPresent()) {
            result.rejectValue("codigo", "error.curso", "Ya existe un curso con este código");
            return "cursos/nuevo";
        }
        
        curso.setActivo(true);
        cursoRepository.save(curso);
        
        // Log de creación
        System.out.println("Curso creado: " + curso.getNombre() + " - " + curso.getCodigo());
        
        redirectAttributes.addFlashAttribute("mensaje", "Curso creado exitosamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        
        return "redirect:/cursos";
    }
    
    // GET /cursos/editar/id - Formulario edición
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Optional<Curso> curso = cursoRepository.findById(id);
        if (curso.isEmpty()) {
            return "redirect:/cursos";
        }
        model.addAttribute("curso", curso.get());
        return "cursos/editar";
    }
    
    // POST /cursos/modificar - Procesar modificación
    @PostMapping("/modificar")
    public String modificarCurso(@Valid @ModelAttribute Curso curso,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "cursos/editar";
        }
        
        // Log de modificación
        System.out.println("Curso modificado: " + curso.getId() + " - " + curso.getNombre());
        
        cursoRepository.save(curso);
        redirectAttributes.addFlashAttribute("mensaje", "Curso modificado exitosamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        
        return "redirect:/cursos";
    }
    
    // GET /cursos/eliminar/{id} - Eliminar con confirmación
    @GetMapping("/eliminar/{id}")
    public String eliminarCurso(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Curso> curso = cursoRepository.findById(id);
        if (curso.isPresent()) {
            Curso c = curso.get();
            c.setActivo(false); // Eliminación lógica
            cursoRepository.save(c);
            
            // Log de eliminación
            System.out.println("Curso eliminado (lógico): " + c.getId() + " - " + c.getNombre());
            
            redirectAttributes.addFlashAttribute("mensaje", "Curso eliminado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        }
        return "redirect:/cursos";
    }
    
    // GET /cursos/detalle/{id} - Vista detallada
    @GetMapping("/detalle/{id}")
    public String verDetalleCurso(@PathVariable Long id, Model model) {
        Optional<Curso> curso = cursoRepository.findById(id);
        if (curso.isEmpty()) {
            return "redirect:/cursos";
        }
        
        Curso c = curso.get();
        List<Alumno> alumnos = alumnoRepository.buscarPorCursoActivo(id);
        
        model.addAttribute("curso", c);
        model.addAttribute("alumnos", alumnos);
        model.addAttribute("totalAlumnos", alumnos.size());
        
        return "cursos/detalle";
    }
    
    // Búsqueda avanzada
    @GetMapping("/busqueda")
    public String busquedaAvanzada(Model model) {
        // Obtener estadísticas
        Long cursosActivos = cursoRepository.countByActivoTrue();
        List<Curso> ultimosCursos = cursoRepository.findTop5ByOrderByIdDesc();
        
        model.addAttribute("cursosActivos", cursosActivos);
        model.addAttribute("ultimosCursos", ultimosCursos);
        
        return "cursos/busqueda";
    }
    
    // Estadísticas
    @GetMapping("/estadisticas")
    public String mostrarEstadisticas(Model model) {
        Long totalCursos = cursoRepository.count();
        Long cursosActivos = cursoRepository.countByActivoTrue();
        Long cursosInactivos = cursoRepository.contarPorEstado(false);
        
        // Obtener cursos por aula
        List<Curso> todosCursos = cursoRepository.findAll();
        java.util.Map<String, Long> cursosPorAulaMap = new java.util.HashMap<>();
        
        for (Curso curso : todosCursos) {
            String aula = curso.getAulaAsignada() != null ? curso.getAulaAsignada() : "Sin aula";
            cursosPorAulaMap.put(aula, cursosPorAulaMap.getOrDefault(aula, 0L) + 1);
        }
        
        List<Object[]> cursosPorAula = cursosPorAulaMap.entrySet().stream()
            .map(e -> new Object[]{e.getKey(), e.getValue()})
            .collect(java.util.stream.Collectors.toList());
        
        model.addAttribute("totalCursos", totalCursos);
        model.addAttribute("cursosActivos", cursosActivos);
        model.addAttribute("cursosInactivos", cursosInactivos);
        model.addAttribute("cursosPorAula", cursosPorAula);
        
        return "cursos/estadisticas";
    }
    
    // Exportación a CSV - CORREGIDO
    @GetMapping("/exportar-csv")
    public void exportarCursosCSV(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"cursos.csv\"");
        
        List<Curso> cursos = cursoRepository.findAll();
        
        try (PrintWriter writer = response.getWriter()) {
            // Cabecera
            writer.println("ID,Nombre,Código,Aula,Horario,Activo,Descripción");
            
            // Datos
            for (Curso curso : cursos) {
                writer.println(String.format("%d,%s,%s,%s,%s,%s,%s",
                    curso.getId(),
                    curso.getNombre(),
                    curso.getCodigo(),
                    curso.getAulaAsignada() != null ? curso.getAulaAsignada() : "",
                    curso.getHorario() != null ? curso.getHorario() : "",
                    curso.isActivo() ? "Sí" : "No",
                    curso.getDescripcion() != null ? curso.getDescripcion() : ""
                ));
            }
        }
    }
    
    // Método para la página de inicio
    @GetMapping("/inicio")
    public String inicio(Model model) {
        Long totalCursos = cursoRepository.count();
        Long cursosActivos = cursoRepository.countByActivoTrue();
        List<Curso> ultimosCursos = cursoRepository.findTop5ByOrderByIdDesc();
        
        // Contar alumnos totales
        Long totalAlumnos = alumnoRepository.count();
        
        model.addAttribute("totalCursos", totalCursos);
        model.addAttribute("cursosActivos", cursosActivos);
        model.addAttribute("ultimosCursos", ultimosCursos);
        model.addAttribute("totalAlumnos", totalAlumnos);
        
        return "index";
    }
    
    // Redirección de la raíz
    @GetMapping("/")
    public String redireccionarInicio() {
        return "redirect:/cursos/inicio";
    }
}