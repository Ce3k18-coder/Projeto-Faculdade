package com.faculdade.sistemachamados.repository;

import com.faculdade.sistemachamados.model.Chamado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChamadoRepository
        extends JpaRepository<Chamado, Long> {

    List<Chamado> findByAlunoId(Long alunoId);

    // Bloqueia temporariamente o chamado durante
    // o processamento de uma solicitação de reabertura.

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Chamado c WHERE c.id = :id")
    Optional<Chamado> buscarPorIdComBloqueio(
            @Param("id") Long id);
}