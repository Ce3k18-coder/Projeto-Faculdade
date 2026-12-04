package com.faculdade.sistemachamados.controller;

import com.faculdade.sistemachamados.model.Chamado;
import com.faculdade.sistemachamados.model.Usuario;
import com.faculdade.sistemachamados.model.Tramitacao;
import com.faculdade.sistemachamados.model.SolicitacaoReabertura;

import com.faculdade.sistemachamados.repository.ChamadoRepository;
import com.faculdade.sistemachamados.repository.UsuarioRepository;
import com.faculdade.sistemachamados.repository.TramitacaoRepository;
import com.faculdade.sistemachamados.repository.SolicitacaoReaberturaRepository;

import com.faculdade.sistemachamados.util.DataHoraUtil;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class ReaberturaController {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitacaoReaberturaRepository reaberturaRepository;
    private final TramitacaoRepository tramitacaoRepository;

    public ReaberturaController(
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            SolicitacaoReaberturaRepository reaberturaRepository,
            TramitacaoRepository tramitacaoRepository) {

        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.reaberturaRepository = reaberturaRepository;
        this.tramitacaoRepository = tramitacaoRepository;
    }

    // ========================================
    // SOLICITAÇÃO DE REABERTURA PELO ALUNO
    // ========================================

    @PostMapping("/aluno/chamados/{id}/reabrir")
    @Transactional
    public String solicitarReabertura(
            @PathVariable Long id,
            @RequestParam String motivo,
            @RequestParam String descricao,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");

        if (usuarioId == null ||
                !"ALUNO".equals(session.getAttribute("usuarioPerfil"))) {

            return "redirect:/";
        }

        Usuario aluno = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (aluno == null || !"ALUNO".equals(aluno.getPerfil())) {
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository
                .buscarPorIdComBloqueio(id)
                .orElse(null);

        if (chamado == null ||
                !usuarioId.equals(chamado.getAluno().getId())) {

            return "redirect:/aluno";
        }

        String retorno = "redirect:/aluno/chamados/" + id;

        if (!"FINALIZADO".equals(chamado.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Somente chamados finalizados podem ser reabertos.");

            return retorno;
        }

        if (chamado.getTecnico() == null) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "O chamado não possui um técnico responsável.");

            return retorno;
        }

        if (reaberturaRepository.existsByChamadoIdAndStatus(
                id, "PENDENTE")) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Já existe uma solicitação de reabertura pendente.");

            return retorno;
        }

        if (!"PROBLEMA_PERSISTENTE".equals(motivo) &&
                !"NOVO_PROBLEMA_RELACIONADO".equals(motivo)) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Selecione um motivo válido.");

            return retorno;
        }

        if (descricao.isBlank() || descricao.length() > 2000) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Informe uma descrição de até 2000 caracteres.");

            return retorno;
        }

        SolicitacaoReabertura solicitacao =
                new SolicitacaoReabertura();

        solicitacao.setChamado(chamado);
        solicitacao.setMotivo(motivo);
        solicitacao.setDescricao(descricao.trim());
        solicitacao.setStatus("PENDENTE");
        solicitacao.setDataSolicitacao(DataHoraUtil.agora());

        // Preserva os dados do atendimento anterior.

        solicitacao.setSolucaoAnterior(
                chamado.getSolucao());

        solicitacao.setDataConclusaoAnterior(
                chamado.getDataConclusao());

        solicitacao.setDataInicioAtendimentoAnterior(
                chamado.getDataInicioAtendimento());

        solicitacao.setPrioridadeAnterior(
                chamado.getPrioridade());

        solicitacao.setSlaLimiteAnterior(
                chamado.getSlaLimiteSegundos());

        solicitacao.setSlaConsumidoAnterior(
                chamado.getSlaTempoConsumidoSegundos());

        reaberturaRepository.save(solicitacao);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Solicitação de reabertura enviada ao técnico responsável.");

        return retorno;
    }

    // ========================================
    // APROVAÇÃO DA REABERTURA PELO TÉCNICO
    // ========================================

    @PostMapping("/tecnico/chamados/{id}/reabertura/aceitar")
    @Transactional
    public String aceitarReabertura(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Usuario tecnico = obterTecnico(session);

        if (tecnico == null) {
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository
                .buscarPorIdComBloqueio(id)
                .orElse(null);

        if (!tecnicoResponsavel(chamado, tecnico)) {
            return "redirect:/tecnico";
        }

        String retorno = "redirect:/tecnico/chamados/" + id;

        SolicitacaoReabertura solicitacao =
                reaberturaRepository
                        .findByChamadoIdAndStatus(id, "PENDENTE")
                        .orElse(null);

        if (solicitacao == null ||
                !"FINALIZADO".equals(chamado.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não existe uma solicitação válida para aprovação.");

            return retorno;
        }

        LocalDateTime agora = DataHoraUtil.agora();

        boolean reiniciarSla =
                "NOVO_PROBLEMA_RELACIONADO"
                        .equals(solicitacao.getMotivo());

        boolean possuiSla =
                chamado.getSlaLimiteSegundos() != null &&
                        chamado.getSlaTempoConsumidoSegundos() != null;

        // Atualiza o SLA conforme o motivo informado.

        if (possuiSla) {

            if (reiniciarSla) {

                chamado.setSlaTempoConsumidoSegundos(0L);
                chamado.setDataInicioAtendimento(agora);
            }

            chamado.setSlaInicioTrecho(agora);
        }

        // Reativa o atendimento.

        chamado.setStatus("EM_ANDAMENTO");
        chamado.setDataConclusao(null);
        chamado.setSolucao(null);

        chamadoRepository.save(chamado);

        // Registra a decisão do técnico.

        solicitacao.setStatus("ACEITA");
        solicitacao.setDataDecisao(agora);
        solicitacao.setTecnicoDecisao(tecnico);

        reaberturaRepository.save(solicitacao);

        String informacaoSla;

        if (!possuiSla) {

            informacaoSla =
                    "Chamado anterior sem SLA definido.";

        } else if (reiniciarSla) {

            informacaoSla =
                    "SLA reiniciado com o prazo integral da prioridade original.";

        } else {

            informacaoSla =
                    "SLA retomado de onde foi interrompido.";
        }

        registrarTramitacao(
                chamado,
                tecnico,
                "Solicitação de reabertura aprovada. " + informacaoSla,
                agora);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Chamado reaberto com sucesso. " + informacaoSla);

        return retorno;
    }

    // ========================================
    // RECUSA DA REABERTURA PELO TÉCNICO
    // ========================================

    @PostMapping("/tecnico/chamados/{id}/reabertura/recusar")
    @Transactional
    public String recusarReabertura(
            @PathVariable Long id,
            @RequestParam String justificativa,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Usuario tecnico = obterTecnico(session);

        if (tecnico == null) {
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository
                .buscarPorIdComBloqueio(id)
                .orElse(null);

        if (!tecnicoResponsavel(chamado, tecnico)) {
            return "redirect:/tecnico";
        }

        String retorno = "redirect:/tecnico/chamados/" + id;

        SolicitacaoReabertura solicitacao =
                reaberturaRepository
                        .findByChamadoIdAndStatus(id, "PENDENTE")
                        .orElse(null);

        if (solicitacao == null ||
                !"FINALIZADO".equals(chamado.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não existe uma solicitação válida para recusa.");

            return retorno;
        }

        if (justificativa.isBlank() ||
                justificativa.length() > 2000) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Informe uma justificativa de até 2000 caracteres.");

            return retorno;
        }

        LocalDateTime agora = DataHoraUtil.agora();

        solicitacao.setStatus("RECUSADA");
        solicitacao.setJustificativaRecusa(
                justificativa.trim());

        solicitacao.setDataDecisao(agora);
        solicitacao.setTecnicoDecisao(tecnico);

        reaberturaRepository.save(solicitacao);

        registrarTramitacao(
                chamado,
                tecnico,
                "Solicitação de reabertura recusada. "
                        + "Consulte a justificativa no histórico de reaberturas.",
                agora);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Solicitação recusada. O chamado permanece finalizado.");

        return retorno;
    }

    // ========================================
    // MÉTODOS AUXILIARES
    // ========================================

    private Usuario obterTecnico(HttpSession session) {

        Long usuarioId =
                (Long) session.getAttribute("usuarioId");

        if (usuarioId == null ||
                !"TECNICO".equals(session.getAttribute("usuarioPerfil"))) {

            return null;
        }

        Usuario tecnico = usuarioRepository
                .findById(usuarioId)
                .orElse(null);

        if (tecnico == null ||
                !"TECNICO".equals(tecnico.getPerfil())) {

            return null;
        }

        return tecnico;
    }

    private boolean tecnicoResponsavel(
            Chamado chamado,
            Usuario tecnico) {

        return chamado != null &&
                chamado.getTecnico() != null &&
                tecnico.getId().equals(
                        chamado.getTecnico().getId());
    }

    private void registrarTramitacao(
            Chamado chamado,
            Usuario tecnico,
            String descricao,
            LocalDateTime data) {

        Tramitacao tramitacao = new Tramitacao();

        tramitacao.setChamado(chamado);
        tramitacao.setTecnico(tecnico);
        tramitacao.setDescricao(descricao);
        tramitacao.setDataTramitacao(data);

        tramitacaoRepository.save(tramitacao);
    }
}