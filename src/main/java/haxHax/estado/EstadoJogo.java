package haxHax.estado;

import haxHax.JogoHaxHax;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

// Classe base abstrata para todos os estados/telas do jogo (padrão State)
public abstract class EstadoJogo {
    protected static final Color COR_FUNDO_MENU = new Color(20, 90, 40);
    protected static final String NOME_FONTE_PADRAO = "Monospaced";

    protected final JogoHaxHax jogo;

    public EstadoJogo(JogoHaxHax jogo) {
        this.jogo = jogo;
    }

    // Para atualizar a lógica do estado a cada frame
    public abstract void atualizar();

    // Para renderizar o visual do estado na tela
    public abstract void desenhar(Graphics2D g);

    // Trata o pressionamento de uma tecla
    public abstract void teclaPressionada(int codigoTecla);

    // Trata a liberação de uma tecla
    public void teclaSolta(int codigoTecla) {
        // Implementação vazia para telas estáticas
    }

    // Para preencher o fundo de uma tela com uma cor sólida
    protected void limparTela(Graphics2D g, Color cor) {
        g.setColor(cor);
        g.fillRect(0, 0, JogoHaxHax.LARGURA, JogoHaxHax.ALTURA);
    }

    // Para desenhar um texto centralizado no horizontal que se desloca no vertical de acordo com o centro
    protected void desenharTextoCentralizado(Graphics2D g, String texto, Font fonte, int deslocamentoY) {
        FontMetrics metricas = g.getFontMetrics(fonte);
        int x = (JogoHaxHax.LARGURA - metricas.stringWidth(texto)) / 2;
        int y = (JogoHaxHax.ALTURA - metricas.getHeight()) / 2 + metricas.getAscent();

        g.setFont(fonte);
        g.drawString(texto, x, y + deslocamentoY);
    }
}