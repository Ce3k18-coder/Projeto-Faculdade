package com.faculdade.sistemachamados.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitacoes_reabertura")
public class SolicitacaoReabertura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "chamado_id", nullable = false)
    private Chamado chamado;

    @Column(nullable = false, length = 50)
    private String motivo;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(nullable = false, length = 20)
    private String status = "PENDENTE";

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao;

    private LocalDateTime dataDecisao;

    @ManyToOne
    @JoinColumn(name = "tecnico_decisao_id")
    private Usuario tecnicoDecisao;

    @Column(length = 2000)
    private String justificativaRecusa;

    // Histórico do atendimento anterior.

    @Column(length = 2000)
    private String solucaoAnterior;

    private LocalDateTime dataConclusaoAnterior;

    private LocalDateTime dataInicioAtendimentoAnterior;

    private String prioridadeAnterior;

    private Long slaLimiteAnterior;

    private Long slaConsumidoAnterior;

    public SolicitacaoReabertura() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Chamado getChamado() {
        return chamado;
    }

    public void setChamado(Chamado chamado) {
        this.chamado = chamado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(
            LocalDateTime dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public LocalDateTime getDataDecisao() {
        return dataDecisao;
    }

    public void setDataDecisao(
            LocalDateTime dataDecisao) {
        this.dataDecisao = dataDecisao;
    }

    public Usuario getTecnicoDecisao() {
        return tecnicoDecisao;
    }

    public void setTecnicoDecisao(
            Usuario tecnicoDecisao) {
        this.tecnicoDecisao = tecnicoDecisao;
    }

    public String getJustificativaRecusa() {
        return justificativaRecusa;
    }

    public void setJustificativaRecusa(
            String justificativaRecusa) {
        this.justificativaRecusa = justificativaRecusa;
    }

    public String getSolucaoAnterior() {
        return solucaoAnterior;
    }

    public void setSolucaoAnterior(
            String solucaoAnterior) {
        this.solucaoAnterior = solucaoAnterior;
    }

    public LocalDateTime getDataConclusaoAnterior() {
        return dataConclusaoAnterior;
    }

    public void setDataConclusaoAnterior(
            LocalDateTime dataConclusaoAnterior) {
        this.dataConclusaoAnterior = dataConclusaoAnterior;
    }

    public LocalDateTime getDataInicioAtendimentoAnterior() {
        return dataInicioAtendimentoAnterior;
    }

    public void setDataInicioAtendimentoAnterior(
            LocalDateTime dataInicioAtendimentoAnterior) {
        this.dataInicioAtendimentoAnterior =
                dataInicioAtendimentoAnterior;
    }

    public String getPrioridadeAnterior() {
        return prioridadeAnterior;
    }

    public void setPrioridadeAnterior(
            String prioridadeAnterior) {
        this.prioridadeAnterior = prioridadeAnterior;
    }

    public Long getSlaLimiteAnterior() {
        return slaLimiteAnterior;
    }

    public void setSlaLimiteAnterior(
            Long slaLimiteAnterior) {
        this.slaLimiteAnterior = slaLimiteAnterior;
    }

    public Long getSlaConsumidoAnterior() {
        return slaConsumidoAnterior;
    }

    public void setSlaConsumidoAnterior(
            Long slaConsumidoAnterior) {
        this.slaConsumidoAnterior = slaConsumidoAnterior;
    }
}