package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.FaseFinal;
import haxHax.partida.ResultadoPartida;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

// Tela de encerramento
public class EstadoResultado extends EstadoJogo {
    private static final Color COR_SOBREPOSICAO = new Color(0, 0, 0, 190);
    private static final int POSICAO_Y_TITULO = -70;
    private static final int POSICAO_Y_INSTRUCAO_CONTINUAR = 90;
    private static final int POSICAO_Y_INSTRUCAO_MENU = 125;

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 42);
    private static final Font FONTE_PLACAR = new Font(NOME_FONTE_PADRAO, Font.BOLD, 28);
    private static final Font FONTE_INSTRUCAO = new Font(NOME_FONTE_PADRAO, Font.PLAIN, 18);

    private final ResultadoPartida resultado;
    private final int golsJogador;
    private final int golsAdversario;
    private final boolean resultadoSemifinal;

    public EstadoResultado(
            JogoHaxHax jogo,
            ResultadoPartida resultado,
            int golsJogador,
            int golsAdversario,
            boolean resultadoSemifinal) {

        super(jogo);
        this.resultado = resultado;
        this.golsJogador = golsJogador;
        this.golsAdversario = golsAdversario;
        this.resultadoSemifinal = resultadoSemifinal;
    }

    @Override
    public void atualizar() {
        // A tela de resultado não possui atualização contínua
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_MENU);

        g.setColor(COR_SOBREPOSICAO);
        g.fillRect(0, 0, JogoHaxHax.LARGURA, JogoHaxHax.ALTURA);

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, obterTextoResultado(), FONTE_TITULO, POSICAO_Y_TITULO);

        String textoPlacar = golsJogador + "  x  " + golsAdversario;
        desenharTextoCentralizado(g, textoPlacar, FONTE_PLACAR, 0);

        desenharTextoCentralizado(g, "ENTER -> Continuar", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_CONTINUAR);
        desenharTextoCentralizado(g, "ESC -> Menu principal", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_MENU);
    }

    private String obterTextoResultado() {
        switch (resultado) {
            case VITORIA:
                return "VITÓRIA!";
            case DERROTA:
                return "DERROTA!";
            case EMPATE:
                return "EMPATE!";
            default:
                return "FIM DE PARTIDA.";
        }
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_ENTER) {
            boolean finalDesbloqueada = jogo.getPerfilJogador().isFinalDesbloqueada();

            if (resultadoSemifinal && resultado == ResultadoPartida.VITORIA && finalDesbloqueada) {
                jogo.trocarEstado(new EstadoPartida(jogo, new FaseFinal()));
            } else if (!resultadoSemifinal && finalDesbloqueada && resultado != ResultadoPartida.VITORIA) {
                jogo.trocarEstado(new EstadoPartida(jogo, new FaseFinal()));
            } else {
                jogo.trocarEstado(new EstadoModos(jogo));
            }
        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoMenu(jogo));
        }
    }
}