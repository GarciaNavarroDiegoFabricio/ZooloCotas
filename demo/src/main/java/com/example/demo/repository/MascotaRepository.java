package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Mascota;
import com.example.demo.model.Usuario;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    
    List<Mascota> findByPropietario(Usuario propietario);

    List<Mascota> findByPropietarioAndEstado(Usuario propietario, String estado);
    
    List<Mascota> findByEstado(String estado);
}