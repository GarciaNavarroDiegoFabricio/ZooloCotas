package com.example.demo.service;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.Cita;
import com.example.demo.model.Mascota;
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MascotaRepository;

@Service
public class MascotaServiceImpl implements MascotaService {

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private CitaRepository citaRepository;


    @Override
    public List<Mascota> listar() {
        return mascotaRepository.findAll();
    }

    @Override
    public Optional<Mascota> obtenerPorId(Long id) {
        return mascotaRepository.findById(id);
    }

    @Override
    public Mascota guardar(Mascota mascota) {
        return mascotaRepository.save(mascota);
    }

@Override
    public void eliminar(Long id) {
        Optional<Mascota> mascotaOpt = mascotaRepository.findById(id);
        
        if (mascotaOpt.isPresent()) {
            Mascota mascota = mascotaOpt.get();
            List<Cita> citas = citaRepository.findAllByMascota(mascota);
            
            citaRepository.deleteAll(citas);
            mascotaRepository.delete(mascota);
        }
    }
}