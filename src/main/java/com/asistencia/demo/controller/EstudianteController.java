package com.asistencia.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.asistencia.model.Estudiante;

@RestController
@RequestMapping("/estudiantes");
public class UsuariosController{
    //metodos de mi controller
    @Autowired
    private EstudianteService estudianteService;

    @GetMapping
    public List<Estudiante> obtenerTodos(){
        return estudianteService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public Estudiante obtenerPorId(@PathVariable Long id){
        return estudianteService.obtenerPorId(id);
    }

    @PostMapping
    public Estudiante crear(@RequestBody Estudiante estudiante){
        return estudianteService.crear(estudiante);
    }

    @PutMapping("/{id}")
    public Estudiante actualizar(@PathVariable Long id, @RequestBody Estudiante estudiante){
        return estudianteService.actualizar(id, estudiante);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id){
        estudianteService.eliminar(id);
    }
}