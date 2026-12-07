package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.util.RecursosVisuais;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

// Tela da loja (Poderes e Skins)
public class EstadoLoja extends EstadoJogo {
    private static final String[] ABAS = {"PODERES", "SKINS"};
    private static final int ABA_PODERES = 0;

    private static final int MARGEM_ESQUERDA = 40;
    private static final int ESPACAMENTO_ABAS = 220;
    private static final int POSICAO_Y_TITULO = 55;
    private static final int POSICAO_Y_ABAS = 112;
    private static final int POSICAO_Y_INDICADOR_ABA = 120;
    private static final int ALTURA_INDICADOR_ABA = 4;
    private static final int TAMANHO_ICONE_MOEDA = 40;
    private static final int POSICAO_Y_RODAPE = 230;

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_MOEDAS = new Font(NOME_FONTE_PADRAO, Font.BOLD, 28);
    private static final Font FONTE_ABA = new Font(NOME_FONTE_PADRAO, Font.BOLD, 26);
    private static final Font FONTE_CONTEUDO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 24);
    private static final Font FONTE_RODAPE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 18);

    private final BufferedImage imagemMoeda;
    private int abaSelecionada;

    public EstadoLoja(JogoHaxHax jogo) {
        super(jogo);
        this.imagemMoeda = RecursosVisuais.carregarImagem("/imagens/moeda.png");
        this.abaSelecionada = ABA_PODERES;
    }

    @Override
    public void atualizar() {
        // Tela estática
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_MENU);

        desenharCabecalho(g);
        desenharAbas(g);
        desenharConteudoAba(g);

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, "Setas '<-' e '->' trocam de aba | 'ESC' -> Voltar", FONTE_RODAPE, POSICAO_Y_RODAPE);
    }

    private void desenharCabecalho(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_TITULO);
        g.drawString("LOJA", MARGEM_ESQUERDA, POSICAO_Y_TITULO);

        if (imagemMoeda != null) {
            g.drawImage(imagemMoeda, JogoHaxHax.LARGURA - 150, 15, TAMANHO_ICONE_MOEDA, TAMANHO_ICONE_MOEDA, null);
        }

        g.setFont(FONTE_MOEDAS);
        g.setColor(Color.YELLOW);
        g.drawString("x " + jogo.getMoedas(), JogoHaxHax.LARGURA - 100, 45);
    }

    private void desenharAbas(Graphics2D g) {
        g.setFont(FONTE_ABA);
        FontMetrics metricas = g.getFontMetrics();

        for (int i = 0; i < ABAS.length; i++) {
            int x = MARGEM_ESQUERDA + i * ESPACAMENTO_ABAS;
            if (i == abaSelecionada) {
                g.setColor(Color.YELLOW);
                g.fillRect(x, POSICAO_Y_INDICADOR_ABA, metricas.stringWidth(ABAS[i]), ALTURA_INDICADOR_ABA);
            } else {
                g.setColor(Color.LIGHT_GRAY);
            }
            g.drawString(ABAS[i], x, POSICAO_Y_ABAS);
        }
    }

    private void desenharConteudoAba(Graphics2D g) {
        g.setColor(Color.WHITE);
        String mensagem = (abaSelecionada == ABA_PODERES) ? "Poderes (em breve)" : "Skins (em breve)";
        desenharTextoCentralizado(g, mensagem, FONTE_CONTEUDO, 0);
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_LEFT || codigoTecla == KeyEvent.VK_RIGHT) {
            abaSelecionada = (abaSelecionada + 1) % ABAS.length;
        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoModos(jogo));
        }
    }
}