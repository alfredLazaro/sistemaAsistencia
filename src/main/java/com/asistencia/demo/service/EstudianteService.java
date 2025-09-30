package com.asistencia.service;

import com.asistencia.model.Estudiante;
import com.asistencia.repository.EstudianteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class Estudiante{

    @Autowired
    private EstudianteRepository estudianteRepository;

    //obtener todos los estudiantes
    public List<Estudiante> obtenerTodos(){
        return estudianteRepository.findAll();
    }

    public Estudiante obtenerPorId(Long id){
        Optional<Estudiante> estudiante = estudianteRepository.findById(id);
        return estudiante.orElse(null);
    }

    public Estudiante crear(Estudiante estudiante){
        return estudianteRepository.save(estudiante);
    }

    public Estudiante actualizar(Long id, Estudiante estudianteActualizado){
        Optional<Estudiante> estudianteExistente = estudianteRepository.findById(id);
        if(estudianteExistente.isPresent()){
            Estudiante estudiante = estudianteExistente.get();
            estudiante.setNombre(estudianteActualizado.getNombre());
            estudiante.setEdad(estudianteActualizado.)
        }
    }
}