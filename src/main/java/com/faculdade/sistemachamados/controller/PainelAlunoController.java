
package com.faculdade.sistemachamados.controller;

import com.faculdade.sistemachamados.model.Usuario;
import com.faculdade.sistemachamados.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.faculdade.sistemachamados.util.DataHoraUtil;

import com.faculdade.sistemachamados.model.Chamado;
import com.faculdade.sistemachamados.repository.ChamadoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.faculdade.sistemachamados.model.Tramitacao;
import com.faculdade.sistemachamados.repository.TramitacaoRepository;

import java.util.List;import com.faculdade.sistemachamados.repository.SolicitacaoReaberturaRepository;

@Controller
public class PainelAlunoController {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TramitacaoRepository tramitacaoRepository;
    private final SolicitacaoReaberturaRepository reaberturaRepository;

    public PainelAlunoController(
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository,
            TramitacaoRepository tramitacaoRepository,
            SolicitacaoReaberturaRepository reaberturaRepository) {

        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.tramitacaoRepository = tramitacaoRepository;
        this.reaberturaRepository = reaberturaRepository;
    }

    @GetMapping("/aluno")
    public String painelAluno(HttpSession session, Model model) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioNome = (String) session.getAttribute("usuarioNome");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"ALUNO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        List<Chamado> chamados =
                chamadoRepository.findByAlunoId(usuarioId);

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

        model.addAttribute("nomeAluno", usuarioNome);
        model.addAttribute("chamados", chamados);
        model.addAttribute("totalChamados", chamados.size());
        model.addAttribute("chamadosAbertos", abertos);
        model.addAttribute("chamadosAndamento", andamento);
        model.addAttribute("chamadosEspera", espera);
        model.addAttribute("chamadosFinalizados", finalizados);

        // Identifica os chamados com reabertura pendente.
        java.util.Set<Long> chamadosAguardandoReabertura =
                new java.util.HashSet<>();

        for (Chamado chamado : chamados) {

            if ("FINALIZADO".equals(chamado.getStatus())
                    && reaberturaRepository.existsByChamadoIdAndStatus(
                    chamado.getId(), "PENDENTE")) {

                chamadosAguardandoReabertura.add(chamado.getId());
            }
        }

        model.addAttribute(
                "chamadosAguardandoReabertura",
                chamadosAguardandoReabertura);

        // Identifica chamados cuja última solicitação foi recusada.
        java.util.Set<Long> chamadosReaberturaRecusada =
                new java.util.HashSet<>();

        for (Chamado chamado : chamados) {

            if ("FINALIZADO".equals(chamado.getStatus())) {

                var solicitacoes = reaberturaRepository
                        .findByChamadoIdOrderByDataSolicitacaoDesc(
                                chamado.getId());

                if (!solicitacoes.isEmpty()
                        && "RECUSADA".equals(
                        solicitacoes.get(0).getStatus())) {

                    chamadosReaberturaRecusada.add(chamado.getId());
                }
            }
        }

        model.addAttribute(
                "chamadosReaberturaRecusada",
                chamadosReaberturaRecusada);

        return "painel-aluno";
    }

    @GetMapping("/aluno/novo-chamado")
    public String novoChamado(HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"ALUNO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        return "novo-chamado";
    }


    @PostMapping("/aluno/chamados")
    public String cadastrarChamado(
            @RequestParam String tipoProblema,
            @RequestParam String equipamento,
            @RequestParam String unidade,
            @RequestParam String setor,
            @RequestParam String pessoaContato,
            @RequestParam String telefone,
            @RequestParam String descricao,
            HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"ALUNO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Usuario aluno = usuarioRepository.findById(usuarioId)
                .orElse(null);

        if (aluno == null || !"ALUNO".equals(aluno.getPerfil())) {
            session.invalidate();
            return "redirect:/";
        }

        Chamado chamado = new Chamado();

        chamado.setAluno(aluno);
        chamado.setTipoProblema(tipoProblema);
        chamado.setEquipamento(equipamento);
        chamado.setUnidade(unidade);
        chamado.setSetor(setor);
        chamado.setPessoaContato(pessoaContato);
        chamado.setTelefone(telefone);
        chamado.setDescricao(descricao);

        chamado.setStatus("ABERTO");
        chamado.setDataAbertura(DataHoraUtil.agora());

        chamadoRepository.save(chamado);

        return "redirect:/aluno";
    }

    @GetMapping("/aluno/chamados/{id}")
    public String visualizarChamado(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String usuarioNome = (String) session.getAttribute("usuarioNome");
        String usuarioPerfil = (String) session.getAttribute("usuarioPerfil");

        if (usuarioId == null || !"ALUNO".equals(usuarioPerfil)) {
            return "redirect:/";
        }

        Chamado chamado = chamadoRepository.findById(id)
                .orElse(null);

        if (chamado == null
                || !usuarioId.equals(chamado.getAluno().getId())) {
            return "redirect:/aluno";
        }

        model.addAttribute("nomeAluno", usuarioNome);
        model.addAttribute("chamado", chamado);

        List<Tramitacao> tramitacoes =
                tramitacaoRepository
                        .findByChamadoIdOrderByDataTramitacaoAsc(id);

        model.addAttribute("tramitacoes", tramitacoes);

        // Histórico de solicitações de reabertura.
        model.addAttribute(
                "solicitacoesReabertura",
                reaberturaRepository
                        .findByChamadoIdOrderByDataSolicitacaoDesc(id));

// Verifica se existe uma solicitação pendente.
        model.addAttribute(
                "reaberturaPendente",
                reaberturaRepository
                        .existsByChamadoIdAndStatus(id, "PENDENTE"));

        return "detalhes-chamado-aluno";
    }

}
