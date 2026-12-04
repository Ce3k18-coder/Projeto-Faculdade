
package com.faculdade.sistemachamados.controller;

import com.faculdade.sistemachamados.model.Chamado;
import com.faculdade.sistemachamados.model.Usuario;
import com.faculdade.sistemachamados.model.Tramitacao;
import com.faculdade.sistemachamados.repository.ChamadoRepository;
import com.faculdade.sistemachamados.repository.UsuarioRepository;
import com.faculdade.sistemachamados.repository.TramitacaoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.faculdade.sistemachamados.util.DataHoraUtil;
import com.faculdade.sistemachamados.util.SlaUtil;
import java.time.LocalDateTime;
import java.util.List;
import com.faculdade.sistemachamados.model.SolicitacaoReabertura;
import com.faculdade.sistemachamados.repository.SolicitacaoReaberturaRepository;

@Controller
public class PainelTecnicoController {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TramitacaoRepository tramitacaoRepository;
    private final SolicitacaoReaberturaRepository reaberturaRepository;

    public PainelTecnicoController(
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            TramitacaoRepository tramitacaoRepository,
            SolicitacaoReaberturaRepository reaberturaRepository) {

        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.tramitacaoRepository = tramitacaoRepository;
        this.reaberturaRepository = reaberturaRepository;
    }

    @GetMapping("/tecnico")
    public String painelTecnico(HttpSession session, Model model) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioNome = (String) session.getAttribute("usuarioNome");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        List<Chamado> chamados = chamadoRepository.findAll();

        long abertos = chamados.stream()
                .filter(c -> "ABERTO".equals(c.getStatus()))
                .count();

        long andamento = chamados.stream()
                .filter(c -> "EM_ANDAMENTO".equals(c.getStatus()))
                .count();

        long espera = chamados.stream()
                .filter(c -> "EM_ESPERA".equals(c.getStatus()))
                .count();

        long finalizados = chamados.stream()
                .filter(c -> "FINALIZADO".equals(c.getStatus()))
                .count();

        model.addAttribute("nomeTecnico", usuarioNome);
        List<Chamado> filaAtendimento = chamados.stream()
                .filter(c -> "ABERTO".equals(c.getStatus())
                        || "EM_ANDAMENTO".equals(c.getStatus())
                        || "EM_ESPERA".equals(c.getStatus()))
                .toList();

        List<Chamado> historicoFinalizados = chamados.stream()
                .filter(c -> "FINALIZADO".equals(c.getStatus()))
                .toList();

        model.addAttribute("filaAtendimento", filaAtendimento);
        model.addAttribute("historicoFinalizados", historicoFinalizados);
        model.addAttribute("totalChamados", chamados.size());
        model.addAttribute("chamadosAbertos", abertos);
        model.addAttribute("chamadosAndamento", andamento);
        model.addAttribute("chamadosEspera", espera);
        model.addAttribute("chamadosFinalizados", finalizados);

        LocalDateTime agora = DataHoraUtil.agora();

        java.util.Map<Long, Long> slaConsumidos =
                new java.util.HashMap<>();

        for (Chamado chamado : filaAtendimento) {

            if (SlaUtil.possuiSla(chamado)) {

                slaConsumidos.put(
                        chamado.getId(),
                        SlaUtil.calcularTempoConsumido(chamado, agora)
                );
            }
        }

        model.addAttribute("slaConsumidos", slaConsumidos);
        model.addAttribute("slaHorarioServidor", agora.toString());

        // Solicitações de reabertura pendentes.
        List<SolicitacaoReabertura> reaberturasPendentes =
                reaberturaRepository
                        .findByChamadoTecnicoIdAndStatusOrderByDataSolicitacaoAsc(
                                usuarioId, "PENDENTE");

// Histórico de solicitações de reabertura.
        List<SolicitacaoReabertura> historicoReaberturas =
                reaberturaRepository
                        .findByChamadoTecnicoIdOrderByDataSolicitacaoDesc(
                                usuarioId);

// Disponibiliza as informações para o painel.
        model.addAttribute("reaberturasPendentes", reaberturasPendentes);
        model.addAttribute("historicoReaberturas", historicoReaberturas);
        model.addAttribute("totalReaberturasPendentes", reaberturasPendentes.size());

        return "painel-tecnico";
    }

    @GetMapping("/tecnico/chamados/{id}")
    public String visualizarChamado(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioNome = (String) session.getAttribute("usuarioNome");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        List<Tramitacao> tramitacoes =
                tramitacaoRepository
                        .findByChamadoIdOrderByDataTramitacaoAsc(id);

        model.addAttribute("nomeTecnico", usuarioNome);
        model.addAttribute("chamado", chamado);
        model.addAttribute("tramitacoes", tramitacoes);

        LocalDateTime agora = DataHoraUtil.agora();

        boolean possuiSla = SlaUtil.possuiSla(chamado);

        model.addAttribute("possuiSla", possuiSla);

        if (possuiSla) {

            model.addAttribute(
                    "slaTempoConsumido",
                    SlaUtil.calcularTempoConsumido(chamado, agora)
            );

            model.addAttribute(
                    "slaTempoRestante",
                    SlaUtil.calcularTempoRestante(chamado, agora)
            );

            model.addAttribute(
                    "slaUltrapassado",
                    SlaUtil.slaUltrapassado(chamado, agora)
            );

            model.addAttribute("slaHorarioServidor", agora.toString());
        }

        // Histórico de solicitações de reabertura.
        model.addAttribute(
                "solicitacoesReabertura",
                reaberturaRepository
                        .findByChamadoIdOrderByDataSolicitacaoDesc(id));

// Solicitação pendente de aprovação.
        model.addAttribute(
                "solicitacaoPendente",
                reaberturaRepository
                        .findByChamadoIdAndStatus(id, "PENDENTE")
                        .orElse(null));

        return "detalhes-chamado";
    }

    @PostMapping("/tecnico/chamados/{id}/assumir")
    public String assumirChamado(
            @PathVariable("id") Long id,
            @RequestParam("prioridade") String prioridade,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario tecnico = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (tecnico == null || !"TECNICO".equals(tecnico.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        if ("ABERTO".equals(chamado.getStatus())
                && chamado.getTecnico() == null) {

            if (!"ALTA".equals(prioridade)
                    && !"MEDIA".equals(prioridade)
                    && !"BAIXA".equals(prioridade)) {

                redirectAttributes.addFlashAttribute(
                        "erro",
                        "Selecione uma prioridade válida."
                );

                return "redirect:/tecnico/chamados/" + id;
            }

            LocalDateTime agora = DataHoraUtil.agora();

            chamado.setTecnico(tecnico);
            chamado.setStatus("EM_ANDAMENTO");

            chamado.setPrioridade(prioridade);
            chamado.setDataInicioAtendimento(agora);
            chamado.setSlaLimiteSegundos(
                    SlaUtil.obterLimiteSegundos(prioridade)
            );
            chamado.setSlaTempoConsumidoSegundos(0L);
            chamado.setSlaInicioTrecho(agora);

            chamadoRepository.save(chamado);
        }

        return "redirect:/tecnico/chamados/" + id;
    }

    @PostMapping("/tecnico/chamados/{id}/tramitar")
    public String tramitarChamado(
            @PathVariable("id") Long id,
            @RequestParam("descricao") String descricao,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario tecnico = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (tecnico == null || !"TECNICO".equals(tecnico.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        if (!"EM_ANDAMENTO".equals(chamado.getStatus())
                || chamado.getTecnico() == null
                || !usuarioId.equals(chamado.getTecnico().getId())) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Você não pode tramitar este chamado."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        if (descricao.isBlank() || descricao.length() > 2000) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Informe uma descrição de até 2000 caracteres."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        Tramitacao tramitacao = new Tramitacao();

        tramitacao.setChamado(chamado);
        tramitacao.setTecnico(tecnico);
        tramitacao.setDescricao(descricao.trim());
        tramitacao.setDataTramitacao(DataHoraUtil.agora());

        tramitacaoRepository.save(tramitacao);

        redirectAttributes.addFlashAttribute(
                "sucesso", "Trâmite registrado com sucesso."
        );

        return "redirect:/tecnico/chamados/" + id;
    }

    @GetMapping("/tecnico/chamados/{id}/concluir")
    public String paginaConclusao(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioNome = (String) session.getAttribute("usuarioNome");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario tecnico = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (tecnico == null || !"TECNICO".equals(tecnico.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        if (!"EM_ANDAMENTO".equals(chamado.getStatus())
                || chamado.getTecnico() == null
                || !usuarioId.equals(chamado.getTecnico().getId())) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Você não pode concluir este chamado."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        model.addAttribute("nomeTecnico", usuarioNome);
        model.addAttribute("chamado", chamado);

        return "concluir-chamado";
    }

    @PostMapping("/tecnico/chamados/{id}/concluir")
    public String concluirChamado(
            @PathVariable("id") Long id,
            @RequestParam("solucao") String solucao,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario tecnico = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (tecnico == null || !"TECNICO".equals(tecnico.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        if (!"EM_ANDAMENTO".equals(chamado.getStatus())
                || chamado.getTecnico() == null
                || !usuarioId.equals(chamado.getTecnico().getId())) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Você não pode concluir este chamado."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        if (solucao.isBlank() || solucao.length() > 2000) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Informe uma solução de até 2000 caracteres."
            );

            return "redirect:/tecnico/chamados/" + id + "/concluir";
        }

        LocalDateTime agora = DataHoraUtil.agora();

        if (SlaUtil.possuiSla(chamado)) {

            long tempoConsumido =
                    SlaUtil.calcularTempoConsumido(chamado, agora);

            chamado.setSlaTempoConsumidoSegundos(tempoConsumido);
            chamado.setSlaInicioTrecho(null);
        }

        chamado.setSolucao(solucao.trim());
        chamado.setStatus("FINALIZADO");
        chamado.setDataConclusao(agora);

        chamadoRepository.save(chamado);

        redirectAttributes.addFlashAttribute(
                "sucesso", "Chamado finalizado com sucesso."
        );

        return "redirect:/tecnico/chamados/" + id;
    }

    @PostMapping("/tecnico/chamados/{id}/espera")
    @org.springframework.transaction.annotation.Transactional
    public String colocarEmEspera(
            @PathVariable("id") Long id,
            @RequestParam("motivo") String motivo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario tecnico = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (tecnico == null || !"TECNICO".equals(tecnico.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        if (!"EM_ANDAMENTO".equals(chamado.getStatus())
                || chamado.getTecnico() == null
                || !usuarioId.equals(chamado.getTecnico().getId())) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Você não pode colocar este chamado em espera."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        if (motivo.isBlank() || motivo.length() > 1900) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Informe um motivo de até 1900 caracteres."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        LocalDateTime agora = DataHoraUtil.agora();

        if (SlaUtil.possuiSla(chamado)) {

            long tempoConsumido =
                    SlaUtil.calcularTempoConsumido(chamado, agora);

            chamado.setSlaTempoConsumidoSegundos(tempoConsumido);
            chamado.setSlaInicioTrecho(null);
        }

        chamado.setStatus("EM_ESPERA");

        chamadoRepository.save(chamado);

        Tramitacao tramitacao = new Tramitacao();

        tramitacao.setChamado(chamado);
        tramitacao.setTecnico(tecnico);
        tramitacao.setDescricao(
                "Chamado colocado em espera. Motivo: " + motivo.trim()
        );
        tramitacao.setDataTramitacao(agora);

        tramitacaoRepository.save(tramitacao);

        redirectAttributes.addFlashAttribute(
                "sucesso", "Chamado colocado em espera com sucesso."
        );

        return "redirect:/tecnico/chamados/" + id;
    }

    @PostMapping("/tecnico/chamados/{id}/retomar")
    @org.springframework.transaction.annotation.Transactional
    public String retomarAtendimento(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"TECNICO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario tecnico = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (tecnico == null || !"TECNICO".equals(tecnico.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null) {
            return "redirect:/tecnico";
        }

        if (!"EM_ESPERA".equals(chamado.getStatus())
                || chamado.getTecnico() == null
                || !usuarioId.equals(chamado.getTecnico().getId())) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Você não pode retomar este chamado."
            );

            return "redirect:/tecnico/chamados/" + id;
        }

        LocalDateTime agora = DataHoraUtil.agora();

        if (SlaUtil.possuiSla(chamado)) {

            chamado.setSlaInicioTrecho(agora);
        }

        chamado.setStatus("EM_ANDAMENTO");

        chamadoRepository.save(chamado);

        Tramitacao tramitacao = new Tramitacao();

        tramitacao.setChamado(chamado);
        tramitacao.setTecnico(tecnico);
        tramitacao.setDescricao("Atendimento retomado pelo técnico.");
        tramitacao.setDataTramitacao(agora);

        tramitacaoRepository.save(tramitacao);

        redirectAttributes.addFlashAttribute(
                "sucesso", "Atendimento retomado com sucesso."
        );

        return "redirect:/tecnico/chamados/" + id;
    }

}
