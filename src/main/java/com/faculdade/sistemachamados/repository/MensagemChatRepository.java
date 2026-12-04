package com.faculdade.sistemachamados.repository;

import com.faculdade.sistemachamados.model.MensagemChat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemChatRepository
        extends JpaRepository<MensagemChat, Long> {

    List<MensagemChat> findByChamadoIdOrderByDataEnvioAscIdAsc(
            Long chamadoId
    );

    long countByChamadoIdAndRemetenteIdNotAndLidaFalse(
            Long chamadoId,
            Long remetenteId
    );

    List<MensagemChat> findByChamadoIdAndRemetenteIdNotAndLidaFalse(
            Long chamadoId,
            Long remetenteId
    );
}