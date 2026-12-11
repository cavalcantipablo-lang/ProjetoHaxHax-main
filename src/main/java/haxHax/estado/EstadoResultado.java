package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.partida.ResultadoPartida;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import haxHax.fase.FaseFinal;

public class EstadoResultado extends EstadoJogo {

    private static final Color COR_SOBREPOSICAO =
            new Color(0, 0, 0, 190);

    private static final Font FONTE_TITULO =
            new Font(NOME_FONTE_PADRAO, Font.BOLD, 42);

    private static final Font FONTE_PLACAR =
            new Font(NOME_FONTE_PADRAO, Font.BOLD, 28);

    private static final Font FONTE_INSTRUCAO =
            new Font(NOME_FONTE_PADRAO, Font.PLAIN, 18);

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
        // A tela de resultado não possui atualização contínua.
    }

    @Override
    public void desenhar(Graphics2D g) {

        limparTela(g, COR_FUNDO_MENU);

        g.setColor(COR_SOBREPOSICAO);
        g.fillRect(0, 0, JogoHaxHax.LARGURA, JogoHaxHax.ALTURA);

        g.setColor(Color.WHITE);

        desenharTextoCentralizado(
                g,
                obterTextoResultado(),
                FONTE_TITULO,
                -70
        );

        String textoPlacar = golsJogador
                + "  x  "
                + golsAdversario;

        desenharTextoCentralizado(
                g,
                textoPlacar,
                FONTE_PLACAR,
                0
        );

        desenharTextoCentralizado(
                g,
                "ENTER -> Continuar",
                FONTE_INSTRUCAO,
                90
        );

        desenharTextoCentralizado(
                g,
                "ESC -> Menu principal",
                FONTE_INSTRUCAO,
                125
        );
    }

    private String obterTextoResultado() {

        switch (resultado) {
            case VITORIA:
                return "VITORIA!";

            case DERROTA:
                return "DERROTA!";

            case EMPATE:
                return "EMPATE!";

            default:
                return "FIM DE PARTIDA";
        }
    }


    @Override
    public void teclaPressionada(int codigoTecla) {

        if (codigoTecla == KeyEvent.VK_ENTER) {

            // Vitória na semifinal: inicia a final.
            if (resultadoSemifinal
                    && resultado == ResultadoPartida.VITORIA
                    && jogo.isFinalDesbloqueada()) {

                jogo.trocarEstado(
                        new EstadoPartida(jogo, new FaseFinal())
                );

                // Derrota ou empate na final: permite jogar novamente.
            } else if (!resultadoSemifinal
                    && jogo.isFinalDesbloqueada()
                    && resultado != ResultadoPartida.VITORIA) {

                jogo.trocarEstado(
                        new EstadoPartida(jogo, new FaseFinal())
                );

            } else {
                jogo.trocarEstado(new EstadoModos(jogo));
            }

        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoMenu(jogo));
        }
    }
}