package com.example.demo.controller;

import com.example.demo.model.Cita;
import com.example.demo.model.Medico;
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired private CitaRepository citaRepo;
    @Autowired private MedicoRepository medicoRepo;

    @GetMapping("/horarios-disponibles")
    public List<String> obtenerHorarios(@RequestParam Integer medicoId, @RequestParam String fecha) {
        List<String> horariosDisponibles = new ArrayList<>();
        
        // 1. Validar datos
        if (medicoId == null || fecha == null || fecha.isEmpty()) return horariosDisponibles;
        
        Medico medico = medicoRepo.findById(medicoId).orElse(null);
        if (medico == null) return horariosDisponibles;

        LocalDate fechaCita = LocalDate.parse(fecha);


        // 2. Definimos que todos los médicos trabajan de 09:00 a 18:00
        LocalTime horaInicio = LocalTime.of(9, 0); 
        LocalTime horaFin = LocalTime.of(18, 0);   

        // 3. Buscar citas ocupadas en la BD para ese médico y fecha
        List<Cita> citasOcupadas = citaRepo.findByMedicoAndFecha(medico, fechaCita);
        
        // Crear lista de horas ocupadas
        List<LocalTime> horasOcupadas = new ArrayList<>();
        for (Cita c : citasOcupadas) {
            horasOcupadas.add(c.getFechaHora().toLocalTime());
        }

        // 4. Calcular huecos libres
        LocalTime actual = horaInicio;
        while (actual.isBefore(horaFin)) {
            
            // Si la hora NO está ocupada, la añadimos a la lista
            if (!horasOcupadas.contains(actual)) {
                horariosDisponibles.add(actual.toString());
            }
            
            // Avanzamos 1 hora
            actual = actual.plusHours(1); 
        }

        return horariosDisponibles;
    }
}