package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import com.example.demo.model.Mascota;

public interface MascotaService {
    List<Mascota> listar();
    Optional<Mascota> obtenerPorId(Long id);
    Mascota guardar(Mascota mascota);
    void eliminar(Long id);
}