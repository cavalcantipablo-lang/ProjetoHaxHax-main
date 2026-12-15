package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.Fase;
import haxHax.fase.FaseFinal;
import haxHax.fase.FaseSemifinal;
import haxHax.partida.ResultadoPartida;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

// Tela de encerramento
public class EstadoResultado extends EstadoJogo {
    private static final Color COR_SOBREPOSICAO = new Color(0, 0, 0, 190);
    private static final int POSICAO_Y_TITULO = -70;
    private static final int POSICAO_Y_INSTRUCAO_PRIMARIA = 90;
    private static final int POSICAO_Y_INSTRUCAO_SECUNDARIA = 125;
    private static final int POSICAO_Y_RECOMPENSA = 45;
    private static final int POSICAO_Y_AVISO = 170;

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 42);
    private static final Font FONTE_PLACAR = new Font(NOME_FONTE_PADRAO, Font.BOLD, 28);
    private static final Font FONTE_INSTRUCAO = new Font(NOME_FONTE_PADRAO, Font.PLAIN, 18);
    private static final Font FONTE_AVISO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 16);

    private final ResultadoPartida resultado;
    private final int golsJogador;
    private final int golsAdversario;
    private final boolean resultadoSemifinal;
    private boolean confirmandoSaida;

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
        this.confirmandoSaida = false;
    }

    @Override
    public void atualizar() {
        // a tela de resultado não possui atualização contínua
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

        if (resultado == ResultadoPartida.VITORIA) {
            int moedasGanhas = resultadoSemifinal ? 2 : 5;
            g.setColor(Color.YELLOW);
            desenharTextoCentralizado(
                    g,
                    "Você ganhou " + moedasGanhas + " moedas!",
                    FONTE_INSTRUCAO,
                    POSICAO_Y_RECOMPENSA
            );
            g.setColor(Color.WHITE);
        }

        desenharInstrucoes(g);
    }

    private void desenharInstrucoes(Graphics2D g) {
        if (isDerrota()) {
            desenharTextoCentralizado(g, "ESC -> Menu principal", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_PRIMARIA);
            return;
        }

        if (isEmpate()) {
            desenharTextoCentralizado(g, "ESC -> Jogar novamente", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_PRIMARIA);
            desenharTextoCentralizado(g, "M -> Menu principal", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_SECUNDARIA);
            desenharAvisoSaida(g, "M");
            return;
        }

        if (isVitoriaFinal()) {
            desenharTextoCentralizado(g, "M -> Menu principal", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_PRIMARIA);
            return;
        }

        desenharTextoCentralizado(g, "ENTER -> Continuar", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_PRIMARIA);
        desenharTextoCentralizado(g, "ESC -> Menu principal", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO_SECUNDARIA);
        desenharAvisoSaida(g, "ESC");
    }

    private void desenharAvisoSaida(Graphics2D g, String teclaConfirmacao) {
        if (!confirmandoSaida) {
            return;
        }

        g.setColor(Color.RED);
        desenharTextoCentralizado(
                g,
                "Você vai perder o progresso obtido! Tem certeza?",
                FONTE_AVISO,
                POSICAO_Y_AVISO
        );
        g.setColor(Color.WHITE);
    }

    private boolean isDerrota() {
        return resultado == ResultadoPartida.DERROTA;
    }

    private boolean isEmpate() {
        return resultado == ResultadoPartida.EMPATE;
    }

    private boolean isVitoriaFinal() {
        return resultado == ResultadoPartida.VITORIA && !resultadoSemifinal;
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
        if (isDerrota()) {
            if (codigoTecla == KeyEvent.VK_ESCAPE) {
                jogo.trocarEstado(new EstadoMenu(jogo));
            }
            return;
        }

        if (isEmpate()) {
            if (codigoTecla == KeyEvent.VK_ESCAPE) {
                reiniciarFaseEmpatada();
            } else if (codigoTecla == KeyEvent.VK_M) {
                tentarVoltarAoMenu();
            }
            return;
        }

        if (isVitoriaFinal()) {
            if (codigoTecla == KeyEvent.VK_M) {
                jogo.trocarEstado(new EstadoMenu(jogo));
            }
            return;
        }

        if (codigoTecla == KeyEvent.VK_ENTER) {
            boolean finalDesbloqueada = jogo.getPerfilJogador().isFinalDesbloqueada();

            if (resultadoSemifinal && finalDesbloqueada) {
                jogo.trocarEstado(new EstadoPartida(jogo, new FaseFinal()));
            } else {
                jogo.trocarEstado(new EstadoModos(jogo));
            }
        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            tentarVoltarAoMenu();
        }
    }

    private void tentarVoltarAoMenu() {
        if (!confirmandoSaida) {
            confirmandoSaida = true;
        } else {
            jogo.trocarEstado(new EstadoMenu(jogo));
        }
    }

    private void reiniciarFaseEmpatada() {
        Fase faseAtual = resultadoSemifinal ? new FaseSemifinal() : new FaseFinal();
        jogo.trocarEstado(new EstadoPartida(jogo, faseAtual));
    }
}