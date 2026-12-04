package com.faculdade.sistemachamados.repository;

import com.faculdade.sistemachamados.model.SolicitacaoReabertura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitacaoReaberturaRepository
        extends JpaRepository<SolicitacaoReabertura, Long> {

    // Histórico de solicitações de um chamado.
    List<SolicitacaoReabertura>
    findByChamadoIdOrderByDataSolicitacaoDesc(Long chamadoId);

    // Verifica se existe uma solicitação pendente.
    boolean existsByChamadoIdAndStatus(
            Long chamadoId, String status);

    // Localiza a solicitação pendente de um chamado.
    Optional<SolicitacaoReabertura>
    findByChamadoIdAndStatus(
            Long chamadoId, String status);

    // Lista as solicitações destinadas ao técnico responsável.
    List<SolicitacaoReabertura>
    findByChamadoTecnicoIdAndStatusOrderByDataSolicitacaoAsc(
            Long tecnicoId, String status);

    // Histórico de solicitações do técnico responsável.
    List<SolicitacaoReabertura>
    findByChamadoTecnicoIdOrderByDataSolicitacaoDesc(
            Long tecnicoId);
}