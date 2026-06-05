package orbita.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import orbita.modelo.Categoria;
import orbita.modelo.Companhia;
import orbita.modelo.Comentario;
import orbita.modelo.CorpoCeleste;
import orbita.modelo.Credencial;
import orbita.modelo.Perfil;
import orbita.modelo.Post;
import orbita.modelo.PostMissao;
import orbita.modelo.PostNoticia;
import orbita.modelo.PostPlano;
import orbita.modelo.Reserva;
import orbita.modelo.Viagem;
import orbita.servico.MotivoReserva;

/**
 * DTOs da API (entrada e saída). Records imutáveis com fábricas {@code de(...)}
 * que convertem do modelo de domínio. Nenhum DTO de credencial expõe dado
 * sensível — apenas indicação de "protegido" (regras imutáveis 1 e 5).
 */
public final class Dto {

    private Dto() {
    }

    // ----------------------------- Auth -----------------------------

    public record LoginReq(@NotBlank String email, @NotBlank String senha) {
    }

    public record RegistrarReq(
            @NotBlank String nome,
            @Email @NotBlank String email,
            @NotBlank String senha,
            @NotNull Perfil perfil) {
    }

    public record SessaoDTO(String token, UsuarioDTO usuario) {
    }

    public record UsuarioDTO(int id, String nome, String email, Perfil perfil, boolean verificado) {
        public static UsuarioDTO de(orbita.modelo.Usuario u) {
            return new UsuarioDTO(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(), u.isVerificado());
        }
    }

    // ----------------------------- Catálogo -----------------------------

    public record CategoriaDTO(int id, String nome, String descricao, boolean exigeProfissional) {
        public static CategoriaDTO de(Categoria c) {
            return new CategoriaDTO(c.getId(), c.getNome(), c.getDescricao(), c.isExigeProfissional());
        }
    }

    public record CompanhiaDTO(int id, String nome, String frota, Integer anoFundacao, boolean verificada) {
        public static CompanhiaDTO de(Companhia c) {
            return new CompanhiaDTO(c.getId(), c.getNome(), c.getFrota(), c.getAnoFundacao(), c.isVerificada());
        }
    }

    public record CorpoDTO(int id, String nome, String tipo, String classificacao, double gravidade,
                           double gravidadeRelativa, long distanciaKm, double tempMediaC,
                           double duracaoDiaH, String descricao) {
        public static CorpoDTO de(CorpoCeleste c) {
            return new CorpoDTO(c.getId(), c.getNome(), c.getTipo().name(), c.classificacao(),
                    c.getGravidade(), c.gravidadeRelativaTerra(), c.getDistanciaKm(),
                    c.getTempMediaC(), c.getDuracaoDiaH(), c.getDescricao());
        }
    }

    public record ViagemDTO(int id, Perfil tipo, LocalDate dataPartida, int duracaoDias, BigDecimal preco,
                            int vagasTotal, int vagasDisponiveis, String status, boolean temVaga,
                            String imagemUrl, CorpoDTO corpo, CompanhiaDTO companhia, CategoriaDTO categoria) {
        public static ViagemDTO de(Viagem v) {
            return new ViagemDTO(v.getId(), v.getTipo(), v.getDataPartida(), v.getDuracaoDias(), v.getPreco(),
                    v.getVagasTotal(), v.getVagasDisponiveis(), v.getStatus().name(), v.temVaga(),
                    v.getImagemUrl(),
                    v.getCorpo() != null ? CorpoDTO.de(v.getCorpo()) : null,
                    v.getCompanhia() != null ? CompanhiaDTO.de(v.getCompanhia()) : null,
                    v.getCategoria() != null ? CategoriaDTO.de(v.getCategoria()) : null);
        }
    }

    // ----------------------------- Feed -----------------------------

    public record ComentarioReq(@NotBlank String texto) {
    }

    public record ComentarioDTO(int id, int idUsuario, String autorNome, String texto, LocalDateTime data) {
        public static ComentarioDTO de(Comentario c) {
            return new ComentarioDTO(c.getId(), c.getIdUsuario(), c.getAutorNome(), c.getTexto(), c.getData());
        }
    }

    /** Post achatado: traz os campos do subtipo conforme {@code tipo}. */
    public record PostDTO(int id, String tipo, String titulo, String texto, LocalDateTime dataPub,
                          Integer idAutor, String autorNome, Integer idCorpo, String imagemUrl,
                          int curtidas, int comentarios, String acaoPrimaria, Boolean curtiu,
                          // notícia
                          String fonte, String url, String categoriaNoticia,
                          // missão
                          Integer idCompanhia, Integer idViagem, Integer vagas, Boolean verificada,
                          // plano
                          String planoStatus, Integer participantes, String participantesNomes,
                          Boolean participando) {

        public static PostDTO de(Post p, String autorNome, Boolean curtiu, Boolean participando) {
            String fonte = null, url = null, catNot = null, planoStatus = null, participantesNomes = null;
            Integer idComp = null, idViagem = null, vagas = null, participantes = null;
            Boolean verificada = null;
            if (p instanceof PostNoticia n) {
                fonte = n.getFonte();
                url = n.getUrl();
                catNot = n.getCategoriaNoticia();
            } else if (p instanceof PostMissao m) {
                idComp = m.getIdCompanhia();
                idViagem = m.getIdViagem();
                vagas = m.getVagas();
                verificada = m.isVerificada();
            } else if (p instanceof PostPlano pl) {
                idViagem = pl.getIdViagem();
                planoStatus = pl.getStatus();
                participantes = pl.getParticipantes();
                participantesNomes = pl.getParticipantesNomes();
            }
            return new PostDTO(p.getId(), p.getTipo().name(), p.getTitulo(), p.getTexto(), p.getDataPub(),
                    p.getIdAutor(), autorNome, p.getIdCorpo(), p.getImagemUrl(),
                    p.getCurtidas(), p.getComentarios(), p.acaoPrimaria(), curtiu,
                    fonte, url, catNot, idComp, idViagem, vagas, verificada, planoStatus, participantes,
                    participantesNomes, participando);
        }
    }

    // ----------------------------- Reserva -----------------------------

    public record ReservaReq(int idViagem) {
    }

    public record ReservaDTO(int id, String status, LocalDate dataReserva, ViagemDTO viagem) {
        public static ReservaDTO de(Reserva r) {
            return new ReservaDTO(r.getId(), r.getStatus().name(), r.getDataReserva(),
                    r.getViagem() != null ? ViagemDTO.de(r.getViagem()) : null);
        }
    }

    /** Corpo do 409 quando a regra de credencial bloqueia a reserva. */
    public record ReservaBloqueadaDTO(String motivo, String descricao, boolean exigeRegularizarCredencial) {
        public static ReservaBloqueadaDTO de(MotivoReserva m) {
            return new ReservaBloqueadaDTO(m.name(), m.getDescricao(), m.exigeRegularizarCredencial());
        }
    }

    // ----------------------------- Credencial -----------------------------

    public record EmitirCredencialReq(
            @NotBlank String documento,
            @NotBlank String aptidaoMedica,
            @NotBlank String contatoEmergencia,
            boolean profissional,
            @NotNull List<Integer> categorias) {
    }

    /** Credencial mascarada: nunca traz o dado sensível, só a indicação de protegido. */
    public record CredencialDTO(String codigo, String situacao, LocalDate validade, boolean profissional,
                                boolean valida, List<String> categorias,
                                boolean documentoProtegido, boolean aptidaoProtegida,
                                boolean contatoProtegido) {
        public static CredencialDTO de(Credencial c) {
            String situacao = c.vencida() ? "VENCIDA" : c.getStatus().name();
            List<String> cats = c.getCategoriasAutorizadas().stream().map(Categoria::getNome).toList();
            return new CredencialDTO(c.getCodigo(), situacao, c.getValidade(), c.isProfissional(), c.valida(),
                    cats,
                    c.getDocIdentidadeCif() != null,
                    c.getAptidaoMedicaCif() != null,
                    c.getContatoEmergenciaCif() != null);
        }
    }

    // ----------------------------- Companheiro / Profissional -----------------------------

    public record CompanheiroDTO(long diasAteEmbarque, ViagemDTO proximaViagem, String mensagemDoDia,
                                 List<String> checklist, List<String> canaisApoio, String nota) {
    }

    public record ProfissionalDTO(String seloStatus, boolean profissional, List<PostDTO> missoes) {
    }

    // ----------------------------- Erros -----------------------------

    public record ErroDTO(String erro) {
    }
}
