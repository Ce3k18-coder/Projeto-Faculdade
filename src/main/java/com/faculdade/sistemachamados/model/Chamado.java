
package com.faculdade.sistemachamados.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chamados")
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Usuario aluno;

    private String tipoProblema;
    private String equipamento;
    private String unidade;
    private String setor;
    private String pessoaContato;
    private String telefone;

    @Column(length = 2000)
    private String descricao;

    private String status;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataConclusao;

    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    private Usuario tecnico;

    @Column(length = 2000)
    private String solucao;

    private String prioridade;

    private LocalDateTime dataInicioAtendimento;

    private Long slaLimiteSegundos;

    private Long slaTempoConsumidoSegundos;

    private LocalDateTime slaInicioTrecho;

    public Chamado() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getAluno() {
        return aluno;
    }

    public void setAluno(Usuario aluno) {
        this.aluno = aluno;
    }

    public String getTipoProblema() {
        return tipoProblema;
    }

    public void setTipoProblema(String tipoProblema) {
        this.tipoProblema = tipoProblema;
    }

    public String getEquipamento() {
        return equipamento;
    }

    public void setEquipamento(String equipamento) {
        this.equipamento = equipamento;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public String getPessoaContato() {
        return pessoaContato;
    }

    public void setPessoaContato(String pessoaContato) {
        this.pessoaContato = pessoaContato;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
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

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public Usuario getTecnico() {
        return tecnico;
    }

    public void setTecnico(Usuario tecnico) {
        this.tecnico = tecnico;
    }

    public String getSolucao() {
        return solucao;
    }

    public void setSolucao(String solucao) {
        this.solucao = solucao;
    }

    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }

    public void setDataConclusao(LocalDateTime dataConclusao) {
        this.dataConclusao = dataConclusao;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public LocalDateTime getDataInicioAtendimento() {
        return dataInicioAtendimento;
    }

    public void setDataInicioAtendimento(LocalDateTime dataInicioAtendimento) {
        this.dataInicioAtendimento = dataInicioAtendimento;
    }

    public Long getSlaLimiteSegundos() {
        return slaLimiteSegundos;
    }

    public void setSlaLimiteSegundos(Long slaLimiteSegundos) {
        this.slaLimiteSegundos = slaLimiteSegundos;
    }

    public Long getSlaTempoConsumidoSegundos() {
        return slaTempoConsumidoSegundos;
    }

    public void setSlaTempoConsumidoSegundos(Long slaTempoConsumidoSegundos) {
        this.slaTempoConsumidoSegundos = slaTempoConsumidoSegundos;
    }

    public LocalDateTime getSlaInicioTrecho() {
        return slaInicioTrecho;
    }

    public void setSlaInicioTrecho(LocalDateTime slaInicioTrecho) {
        this.slaInicioTrecho = slaInicioTrecho;
    }
}
