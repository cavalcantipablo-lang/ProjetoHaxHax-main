package haxHax.estado;

import haxHax.JogoHaxHax;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

// Estado de pausa sobreposto à partida atual, preservando seu progresso
public class EstadoPausado extends EstadoJogo {
    private static final Color COR_SOBREPOSICAO = new Color(0, 0, 0, 150);
    private static final int POSICAO_Y_INSTRUCAO = 50;

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_INSTRUCAO = new Font(NOME_FONTE_PADRAO, Font.PLAIN, 20);

    private final EstadoPartida partidaEmAndamento;

    public EstadoPausado(JogoHaxHax jogo, EstadoPartida partidaEmAndamento) {
        super(jogo);
        this.partidaEmAndamento = partidaEmAndamento;
    }

    @Override
    public void atualizar() {
        // O jogo permanece congelado se pausado
    }

    @Override
    public void desenhar(Graphics2D g) {
        partidaEmAndamento.desenhar(g);

        g.setColor(COR_SOBREPOSICAO);
        g.fillRect(0, 0, JogoHaxHax.LARGURA, JogoHaxHax.ALTURA);

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, "PAUSADO", FONTE_TITULO, 0);
        desenharTextoCentralizado(g, "ESC -> Continuar | M -> Menu principal", FONTE_INSTRUCAO, POSICAO_Y_INSTRUCAO);
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_ESCAPE) {
            partidaEmAndamento.retomarCronometro();
            jogo.trocarEstado(partidaEmAndamento);
        } else if (codigoTecla == KeyEvent.VK_M) {
            jogo.trocarEstado(new EstadoMenu(jogo));
        }
    }
}