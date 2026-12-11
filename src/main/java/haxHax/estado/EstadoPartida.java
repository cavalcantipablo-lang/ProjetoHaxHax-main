package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.Fase;
import haxHax.fase.FaseFinal;
import haxHax.fase.FaseSemifinal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import haxHax.partida.Partida;
import haxHax.fisica.LadoGol;
import haxHax.partida.Placar;
import haxHax.partida.Cronometro;
import haxHax.partida.ResultadoPartida;

// Responsável pela execução da partida, HUD e controle da fase
public class EstadoPartida extends EstadoJogo {
    private static final Color COR_FUNDO_PARTIDA = new Color(20, 70, 35);
    private static final int POSICAO_Y_NUMERO_FASE = -230;
    private static final int POSICAO_Y_NOME_FASE = -205;

    private static final Font FONTE_NUMERO_FASE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_NOME_FASE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 18);

    private Fase faseAtual;
    private Partida partida;
    private final Placar placar;
    private final Cronometro cronometro;
    private ResultadoPartida resultado;

    private static final Font FONTE_PLACAR =
            new Font(NOME_FONTE_PADRAO, Font.BOLD, 22);

    public EstadoPartida(JogoHaxHax jogo, Fase faseInicial) {
        super(jogo);

        this.faseAtual = faseInicial;
        this.partida = new Partida(faseInicial);
        this.placar = new Placar();
        this.cronometro = new Cronometro(30);
        this.cronometro.iniciar();

        aplicarSkin();
    }

    // Passa para a bola a imagem da skin equipada na loja, se houver
    private void aplicarSkin() {
        int equipada = jogo.getSkinEquipada();
        if (equipada >= 0) {
            partida.definirImagemJogador(jogo.getSkins().get(equipada).getImagem());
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
        cronometro.atualizar();

        LadoGol gol = partida.consumirGol();

        if (gol != null) {
            placar.registrarGol(gol);
        }

        if (cronometro.isFinalizado()) {
            resultado = placar.obterResultado();

            if (faseAtual instanceof FaseSemifinal
                    && resultado == ResultadoPartida.VITORIA) {
                jogo.desbloquearFinal();
            }

            jogo.trocarEstado(new EstadoResultado(
                    jogo,
                    resultado,
                    placar.getGolsJogador(),
                    placar.getGolsAdversario(),
                    faseAtual instanceof FaseSemifinal
            ));

            return;
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_PARTIDA);

        desenharPlacar(g);
        desenharCronometro(g);

        partida.desenhar(g);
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

        g.drawString(texto, x, 35);
    }

    private void desenharCronometro(Graphics2D g) {

        g.setColor(Color.WHITE);
        g.setFont(FONTE_PLACAR);

        String tempo = cronometro.getTempoFormatado();

        int larguraTexto = g.getFontMetrics().stringWidth(tempo);

        int x = JogoHaxHax.LARGURA - larguraTexto - 30;

        g.drawString(tempo, x, 35);
    }

    private void desenharCabecalhoFase(Graphics2D g) {
        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, faseAtual.getNumero(), FONTE_NUMERO_FASE, POSICAO_Y_NUMERO_FASE);
        desenharTextoCentralizado(g, faseAtual.getNome(), FONTE_NOME_FASE, POSICAO_Y_NOME_FASE);
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_ESCAPE) {
            if (resultado != null) {
            return;
        }
            cronometro.parar();
            jogo.trocarEstado(new EstadoPausado(jogo, this));
            return;
        }

        if (codigoTecla == KeyEvent.VK_1) {
            faseAtual = new FaseSemifinal();
            partida = new Partida(faseAtual);
            placar.reiniciar();
            resultado = null;

            cronometro.reiniciar();
            cronometro.iniciar();

            aplicarSkin();
            return;
        }

        if (codigoTecla == KeyEvent.VK_2) {
            faseAtual = new FaseFinal();
            partida = new Partida(faseAtual);
            placar.reiniciar();
            resultado = null;

            cronometro.reiniciar();
            cronometro.iniciar();

            aplicarSkin();
            return;
        }

        partida.teclaPressionada(codigoTecla);
    }

    @Override
    public void teclaSolta(int codigoTecla) {
        partida.teclaSolta(codigoTecla);
    }
}