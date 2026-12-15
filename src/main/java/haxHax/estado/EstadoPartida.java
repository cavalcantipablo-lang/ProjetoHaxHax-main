package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.Fase;
import haxHax.fase.FaseFinal;
import haxHax.fase.FaseSemifinal;
import haxHax.fisica.LadoGol;
import haxHax.modelo.PerfilJogador;
import haxHax.partida.Cronometro;
import haxHax.partida.Partida;
import haxHax.partida.Placar;
import haxHax.partida.ResultadoPartida;
import haxHax.loja.Skin;
import haxHax.loja.Poder;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

// Responsável pela execução da partida e exibição do placar e cronômetro
public class EstadoPartida extends EstadoJogo {
    private static final Color COR_FUNDO_PARTIDA = new Color(20, 70, 35);
    private static final int DURACAO_PARTIDA_SEGUNDOS = 90;
    private static final int POSICAO_Y_HUD = 35;
    private static final int MARGEM_ESQUERDA_FASE = 30;
    private static final int MARGEM_DIREITA_CRONOMETRO = 30;
    private static final int MOEDAS_VITORIA_SEMIFINAL = 2;
    private static final int MOEDAS_VITORIA_FINAL = 5;
    private static final int POSICAO_Y_PODER_HUD = 58;

    private final Poder poderDaPartida;

    private static final Font FONTE_PODER_HUD = new Font(NOME_FONTE_PADRAO, Font.PLAIN, 15);
    private static final Font FONTE_PLACAR = new Font(NOME_FONTE_PADRAO, Font.BOLD, 22);

    private Fase faseAtual;
    private Partida partida;
    private final Placar placar;
    private final Cronometro cronometro;
    private ResultadoPartida resultado;

    public EstadoPartida(JogoHaxHax jogo, Fase faseInicial) {
        super(jogo);

        this.faseAtual = faseInicial;
        this.partida = new Partida(faseInicial);
        this.placar = new Placar();
        this.cronometro = new Cronometro(DURACAO_PARTIDA_SEGUNDOS);
        this.cronometro.iniciar();
        this.poderDaPartida = jogo.getPerfilJogador().getPoderEquipado();

        aplicarSkin();
    }

    private void aplicarSkin() {
        PerfilJogador perfil = jogo.getPerfilJogador();
        List<Skin> skins = perfil.getSkins();
        int indiceSkinEquipada = perfil.getSkinEquipada();

        if (perfil.isIndiceSkinValido(indiceSkinEquipada)) {
            partida.definirImagemJogador(skins.get(indiceSkinEquipada).getImagem());
        }

        List<Skin> skinsDisponiveisAdversario = new ArrayList<>();
        for (int i = 0; i < skins.size(); i++) {
            if (i != indiceSkinEquipada && skins.get(i).getImagem() != null) {
                skinsDisponiveisAdversario.add(skins.get(i));
            }
        }

        if (!skinsDisponiveisAdversario.isEmpty()) {
            Skin skinAdversario = skinsDisponiveisAdversario.get(
                    new Random().nextInt(skinsDisponiveisAdversario.size())
            );
            partida.definirImagemAdversario(skinAdversario.getImagem());
        }
    }

    public void retomarCronometro() {
        if (resultado == null) {
            cronometro.iniciar();
        }
    }

    public ResultadoPartida getResultado() {
        return resultado;
    }

    @Override
    public void atualizar() {
        if (resultado != null) {
            return;
        }

        partida.atualizar();
        verificarUsoPoder();
        cronometro.atualizar();

        LadoGol gol = partida.consumirGol();
        if (gol != null) {
            placar.registrarGol(gol);

            if (placar.atingiuLimiteDeGols()) {
                cronometro.parar();
                encerrarPartida();
                return;
            }
        }

        if (cronometro.isFinalizado()) {
            encerrarPartida();
        }
    }

    private void verificarUsoPoder() {
        if (!partida.consumirPoderJogador()) {
            return;
        }

        PerfilJogador perfil = jogo.getPerfilJogador();
        Poder equipado = perfil.getPoderEquipado();

        if (equipado == Poder.BARREIRA_DEFENSIVA && partida.ativarBarreiraDefensiva()) {
            perfil.consumirPoderEquipado();
        } else if (equipado == Poder.CHUTE_CERTEIRO) {
            partida.ativarIndicadorAlcanceChute();
            if (partida.ativarChuteCerteiro()) {
                perfil.consumirPoderEquipado();
            }
        }
    }

    private void encerrarPartida() {
        resultado = placar.obterResultado();
        boolean ehSemifinal = faseAtual instanceof FaseSemifinal;

        if (resultado == ResultadoPartida.VITORIA) {
            if (ehSemifinal) {
                jogo.getPerfilJogador().desbloquearFinal();
                jogo.getPerfilJogador().adicionarMoedas(MOEDAS_VITORIA_SEMIFINAL);
            } else if (faseAtual instanceof FaseFinal) {
                jogo.getPerfilJogador().adicionarMoedas(MOEDAS_VITORIA_FINAL);
            }
        }

        jogo.trocarEstado(new EstadoResultado(
                jogo,
                resultado,
                placar.getGolsJogador(),
                placar.getGolsAdversario(),
                ehSemifinal
        ));
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_PARTIDA);

        desenharNomeFase(g);
        desenharIndicadorPoder(g);
        desenharPlacar(g);
        desenharCronometro(g);

        partida.desenhar(g);
    }

    private void desenharIndicadorPoder(Graphics2D g) {
        String nomeExibido = (poderDaPartida != null) ? poderDaPartida.getNome() : "Poder";
        int quantidadeRestante = (jogo.getPerfilJogador().getPoderEquipado() != null) ? 1 : 0;
        String texto = nomeExibido + " (" + quantidadeRestante + ")";

        g.setFont(FONTE_PODER_HUD);
        g.setColor(quantidadeRestante > 0 ? Color.YELLOW : Color.LIGHT_GRAY);
        g.drawString(texto, MARGEM_ESQUERDA_FASE, POSICAO_Y_PODER_HUD);
    }

    private void desenharNomeFase(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_PLACAR);

        g.drawString(faseAtual.getNome(), MARGEM_ESQUERDA_FASE, POSICAO_Y_HUD);
    }

    private void desenharPlacar(Graphics2D g) {
        String texto = "JOGADOR "
                + placar.getGolsJogador()
                + "  x  "
                + placar.getGolsAdversario()
                + " ADVERSARIO";

        g.setColor(Color.WHITE);
        g.setFont(FONTE_PLACAR);

        int larguraTexto = g.getFontMetrics().stringWidth(texto);
        int x = (JogoHaxHax.LARGURA - larguraTexto) / 2;

        g.drawString(texto, x, POSICAO_Y_HUD);
    }

    private void desenharCronometro(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_PLACAR);

        String tempo = cronometro.getTempoFormatado();
        int larguraTexto = g.getFontMetrics().stringWidth(tempo);
        int x = JogoHaxHax.LARGURA - larguraTexto - MARGEM_DIREITA_CRONOMETRO;

        g.drawString(tempo, x, POSICAO_Y_HUD);
    }

    private void iniciarNovaFase(Fase novaFase) {
        this.faseAtual = novaFase;
        this.partida = new Partida(novaFase);
        this.placar.reiniciar();
        this.resultado = null;

        this.cronometro.reiniciar();
        this.cronometro.iniciar();

        aplicarSkin();
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_ESCAPE) {
            if (resultado != null) {
                return;
            }
            partida.limparControles();
            cronometro.parar();
            jogo.trocarEstado(new EstadoPausado(jogo, this));
            return;
        }

        if (codigoTecla == KeyEvent.VK_1) {
            iniciarNovaFase(new FaseSemifinal());
            return;
        }

        if (codigoTecla == KeyEvent.VK_2) {
            iniciarNovaFase(new FaseFinal());
            return;
        }

        partida.teclaPressionada(codigoTecla);
    }

    @Override
    public void teclaSolta(int codigoTecla) {
        partida.teclaSolta(codigoTecla);
    }
}