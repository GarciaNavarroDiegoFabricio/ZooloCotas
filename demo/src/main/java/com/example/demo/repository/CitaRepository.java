package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Cita;
import com.example.demo.model.Mascota;
import com.example.demo.model.Medico;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    
    List<Cita> findAllByMascota(Mascota mascota);
    List<Cita> findAllByMedico(Medico medico);

    @Query("SELECT c FROM Cita c WHERE c.estado = 'PENDIENTE' AND c.mascota IN :mascotas")
    List<Cita> findCitasPendientesPorMascotas(List<Mascota> mascotas);
    
    @Query("SELECT c FROM Cita c WHERE c.estado = 'FINALIZADA' AND c.mascota = :mascota ORDER BY c.fechaHora DESC")
    List<Cita> findCitasCompletadasPorMascota(@Param("mascota") Mascota mascota);

    @Query(value = "SELECT * FROM citas WHERE medico_id = :#{#medico.id} AND DATE(fecha_hora) = :fecha AND estado != 'CANCELADA'", nativeQuery = true)
    List<Cita> findByMedicoAndFecha(@Param("medico") Medico medico, @Param("fecha") LocalDate fecha);

    @Query("SELECT c FROM Cita c WHERE c.mascota.id = :idMascota AND c.estado = 'FINALIZADA' ORDER BY c.fechaHora DESC")
    List<Cita> findHistorialPorMascota(Long idMascota);
}