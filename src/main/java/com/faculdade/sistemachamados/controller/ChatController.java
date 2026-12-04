package com.faculdade.sistemachamados.controller;

import com.faculdade.sistemachamados.model.Chamado;
import com.faculdade.sistemachamados.model.MensagemChat;
import com.faculdade.sistemachamados.model.Usuario;
import com.faculdade.sistemachamados.repository.ChamadoRepository;
import com.faculdade.sistemachamados.repository.MensagemChatRepository;
import com.faculdade.sistemachamados.repository.UsuarioRepository;
import com.faculdade.sistemachamados.util.DataHoraUtil;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final MensagemChatRepository mensagemChatRepository;
    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;

    public ChatController(
            MensagemChatRepository mensagemChatRepository,
            ChamadoRepository chamadoRepository,
            UsuarioRepository usuarioRepository) {

        this.mensagemChatRepository = mensagemChatRepository;
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Identifica o usuário autenticado.

    private Usuario obterUsuario(HttpSession session) {

        Long usuarioId =
                (Long) session.getAttribute("usuarioId");

        if (usuarioId == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Sessão expirada."
            );
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuário não encontrado."
                ));
    }

    // Verifica se o usuário possui acesso ao chat.

    private Chamado verificarAcesso(
            Long chamadoId,
            Usuario usuario) {

        Chamado chamado = chamadoRepository.findById(chamadoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Chamado não encontrado."
                ));

        boolean alunoSolicitante =
                "ALUNO".equals(usuario.getPerfil())
                        && usuario.getId().equals(
                        chamado.getAluno().getId()
                );

        boolean tecnicoResponsavel =
                "TECNICO".equals(usuario.getPerfil())
                        && chamado.getTecnico() != null
                        && usuario.getId().equals(
                        chamado.getTecnico().getId()
                );

        if (!alunoSolicitante && !tecnicoResponsavel) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não possui acesso a esta conversa."
            );
        }

        return chamado;
    }

    // Consulta as mensagens do chamado.

    @GetMapping("/{chamadoId}/mensagens")
    public List<MensagemResposta> listarMensagens(
            @PathVariable("chamadoId") Long chamadoId,
            HttpSession session) {

        Usuario usuario = obterUsuario(session);

        verificarAcesso(chamadoId, usuario);

        return mensagemChatRepository
                .findByChamadoIdOrderByDataEnvioAscIdAsc(chamadoId)
                .stream()
                .map(mensagem -> converterMensagem(
                        mensagem, usuario
                ))
                .toList();
    }

    // Envia uma nova mensagem.

    @PostMapping("/{chamadoId}/enviar")
    @Transactional
    public MensagemResposta enviarMensagem(
            @PathVariable("chamadoId") Long chamadoId,
            @RequestParam("mensagem") String texto,
            HttpSession session) {

        Usuario usuario = obterUsuario(session);

        Chamado chamado =
                verificarAcesso(chamadoId, usuario);

        if ("FINALIZADO".equals(chamado.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O chamado já foi finalizado."
            );
        }

        if (chamado.getTecnico() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aguarde um técnico assumir o chamado."
            );
        }

        if (texto.isBlank() || texto.length() > 2000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe uma mensagem de até 2000 caracteres."
            );
        }

        MensagemChat mensagem = new MensagemChat();

        mensagem.setChamado(chamado);
        mensagem.setRemetente(usuario);
        mensagem.setMensagem(texto.trim());
        mensagem.setDataEnvio(DataHoraUtil.agora());
        mensagem.setLida(false);

        mensagemChatRepository.save(mensagem);

        return converterMensagem(mensagem, usuario);
    }

    // Marca as mensagens recebidas como lidas.

    @PostMapping("/{chamadoId}/ler")
    @Transactional
    public void marcarComoLidas(
            @PathVariable("chamadoId") Long chamadoId,
            HttpSession session) {

        Usuario usuario = obterUsuario(session);

        verificarAcesso(chamadoId, usuario);

        List<MensagemChat> mensagens =
                mensagemChatRepository
                        .findByChamadoIdAndRemetenteIdNotAndLidaFalse(
                                chamadoId,
                                usuario.getId()
                        );

        mensagens.forEach(mensagem ->
                mensagem.setLida(true)
        );

        mensagemChatRepository.saveAll(mensagens);
    }

    // Consulta a quantidade de mensagens não lidas.

    @GetMapping("/{chamadoId}/nao-lidas")
    public long contarNaoLidas(
            @PathVariable("chamadoId") Long chamadoId,
            HttpSession session) {

        Usuario usuario = obterUsuario(session);

        verificarAcesso(chamadoId, usuario);

        return mensagemChatRepository
                .countByChamadoIdAndRemetenteIdNotAndLidaFalse(
                        chamadoId,
                        usuario.getId()
                );
    }

    @GetMapping("/notificacoes")
    @Transactional(readOnly = true)
    public java.util.Map<Long, Long> consultarNotificacoes(
            HttpSession session) {

        Usuario usuario = obterUsuario(session);

        java.util.Map<Long, Long> notificacoes =
                new java.util.HashMap<>();

        List<Chamado> chamados;

        if ("ALUNO".equals(usuario.getPerfil())) {

            chamados = chamadoRepository.findByAlunoId(
                    usuario.getId()
            );

        } else if ("TECNICO".equals(usuario.getPerfil())) {

            chamados = chamadoRepository.findAll()
                    .stream()
                    .filter(chamado ->
                            chamado.getTecnico() != null
                                    && usuario.getId().equals(
                                    chamado.getTecnico().getId()
                            )
                    )
                    .toList();

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN
            );
        }

        for (Chamado chamado : chamados) {

            long quantidade = mensagemChatRepository
                    .countByChamadoIdAndRemetenteIdNotAndLidaFalse(
                            chamado.getId(),
                            usuario.getId()
                    );

            if (quantidade > 0) {

                notificacoes.put(
                        chamado.getId(),
                        quantidade
                );
            }
        }

        return notificacoes;
    }

    // Retorna somente os dados necessários para a interface.

    private MensagemResposta converterMensagem(
            MensagemChat mensagem,
            Usuario usuario) {

        return new MensagemResposta(
                mensagem.getId(),
                mensagem.getRemetente().getNome(),
                mensagem.getRemetente().getPerfil(),
                mensagem.getMensagem(),
                mensagem.getDataEnvio().format(
                        DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy HH:mm"
                        )
                ),
                mensagem.getRemetente().getId()
                        .equals(usuario.getId()),
                mensagem.isLida()
        );
    }

    public record MensagemResposta(
            Long id,
            String remetente,
            String perfil,
            String mensagem,
            String dataEnvio,
            boolean propria,
            boolean lida
    ) {
    }
}