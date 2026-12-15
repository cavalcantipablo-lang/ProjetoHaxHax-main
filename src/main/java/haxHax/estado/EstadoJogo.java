package haxHax.estado;

import haxHax.JogoHaxHax;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

// uma classe base abstrata para todos estados do jogo. aplicando o padrão de projeto State
public abstract class EstadoJogo {
    protected static final Color COR_FUNDO_MENU = new Color(20, 90, 40);
    protected static final String NOME_FONTE_PADRAO = "Monospaced";

    protected final JogoHaxHax jogo;

    public EstadoJogo(JogoHaxHax jogo) {
        this.jogo = jogo;
    }

    // vai atualizar a lógica do estado a cada frame
    public abstract void atualizar();

    // vai renderizar o visual do estado na tela
    public abstract void desenhar(Graphics2D g);

    // vai tratar o pressionamento de uma tecla
    public abstract void teclaPressionada(int codigoTecla);

    // vai tratar a liberação de uma tecla
    public void teclaSolta(int codigoTecla) {
        // para telas estáticas
    }

    protected void limparTela(Graphics2D g, Color cor) {
        g.setColor(cor);
        g.fillRect(0, 0, JogoHaxHax.LARGURA, JogoHaxHax.ALTURA);
    }

    protected void desenharTextoCentralizado(Graphics2D g, String texto, Font fonte, int deslocamentoY) {
        FontMetrics metricas = g.getFontMetrics(fonte);
        int x = (JogoHaxHax.LARGURA - metricas.stringWidth(texto)) / 2;
        int y = (JogoHaxHax.ALTURA - metricas.getHeight()) / 2 + metricas.getAscent();

        g.setFont(fonte);
        g.drawString(texto, x, y + deslocamentoY);
    }
}