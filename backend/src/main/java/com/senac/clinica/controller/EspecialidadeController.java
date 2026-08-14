package com.senac.clinica.controller;

import com.senac.clinica.model.Especialidade;
import com.senac.clinica.repository.EspecialidadeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadeController {

    private final EspecialidadeRepository repository;
    private final com.senac.clinica.repository.MedicoRepository medicoRepository;

    public EspecialidadeController(EspecialidadeRepository repository, com.senac.clinica.repository.MedicoRepository medicoRepository) {
        this.repository = repository;
        this.medicoRepository = medicoRepository;
    }

    @GetMapping
    public List<Especialidade> listar() {
        return repository.findAll();
    }

    @PostMapping
    public Especialidade criar(@RequestBody Especialidade especialidade) {
        return repository.save(especialidade);
    }

    // Remove uma especialidade.
    // OBS: a entidade Especialidade está mapeada com cascade = ALL + orphanRemoval sobre
    // "medicos", então excluir uma especialidade apaga em cascata todos os médicos dela.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable Long id) {
        return repository.findById(id).map(especialidade -> {
            if (medicoRepository.existsByEspecialidadeId(id)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Não é possível excluir: existem médicos vinculados à especialidade.");
            }
            repository.delete(especialidade);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
