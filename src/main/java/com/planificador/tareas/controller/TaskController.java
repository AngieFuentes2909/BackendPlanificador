package com.planificador.tareas.controller;

import com.planificador.tareas.model.Task;
import com.planificador.tareas.repository.TaskRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controlador REST del Planificador: expone /api/tasks
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository repo;

    public TaskController(TaskRepository repo) {
        this.repo = repo;
    }

    // Listar todas las tareas ordenadas por id
    @GetMapping
    public List<Task> listarTareas() {
        return repo.findAll(org.springframework.data.domain.Sort.by("id"));
    }

    // Crear una tarea nueva (el body se valida con @Valid)
    @PostMapping
    public ResponseEntity<Task> crearTarea(@Valid @RequestBody Task nueva) {
        nueva.setId(null);
        Task guardada = repo.save(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    // Actualizar datos o estado de una tarea por id
    @PutMapping("/{id}")
    public ResponseEntity<Task> actualizarTarea(@PathVariable Long id, @Valid @RequestBody Task cambios) {
        return repo.findById(id)
                .map(actual -> {
                    actual.setName(cambios.getName());
                    actual.setDescription(cambios.getDescription());
                    actual.setDueDate(cambios.getDueDate());
                    actual.setStatus(cambios.getStatus());
                    if (cambios.getPriority() != null) {
                        actual.setPriority(cambios.getPriority());
                    }
                    return ResponseEntity.ok(repo.save(actual));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar una tarea por id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTarea(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
