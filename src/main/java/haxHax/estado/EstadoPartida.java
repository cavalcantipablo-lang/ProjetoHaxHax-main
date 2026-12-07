package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.Fase;
import haxHax.fase.FaseFinal;
import haxHax.fase.FaseSemifinal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

// Responsável pela execução da partida, HUD e controle da fase
public class EstadoPartida extends EstadoJogo {
    private static final Color COR_FUNDO_PARTIDA = new Color(20, 70, 35);
    private static final int POSICAO_Y_NUMERO_FASE = -230;
    private static final int POSICAO_Y_NOME_FASE = -205;

    private static final Font FONTE_NUMERO_FASE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_NOME_FASE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 18);

    private Fase faseAtual;

    public EstadoPartida(JogoHaxHax jogo, Fase faseInicial) {
        super(jogo);
        this.faseAtual = faseInicial;
    }

    @Override
    public void atualizar() {
        faseAtual.atualizar();
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_PARTIDA);

        desenharCabecalhoFase(g);
        faseAtual.desenhar(g);
    }

    private void desenharCabecalhoFase(Graphics2D g) {
        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, faseAtual.getNumero(), FONTE_NUMERO_FASE, POSICAO_Y_NUMERO_FASE);
        desenharTextoCentralizado(g, faseAtual.getNome(), FONTE_NOME_FASE, POSICAO_Y_NOME_FASE);
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoPausado(jogo, this));
        } else if (codigoTecla == KeyEvent.VK_1) {
            // Para testar trocas de fase
            this.faseAtual = new FaseSemifinal();
        } else if (codigoTecla == KeyEvent.VK_2) {
            // Para testar trocas de fases
            this.faseAtual = new FaseFinal();
        }
    }
}