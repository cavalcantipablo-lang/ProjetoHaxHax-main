package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.FaseSemifinal;
import haxHax.util.RecursosVisuais;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

// tela de seleção com modo campanha e loja
public class EstadoModos extends EstadoJogo {
    private static final String[] OPCOES_MODO = {"Jogar campanha", "Loja"};
    private static final int OPCAO_CAMPANHA = 0;
    private static final int ESPACAMENTO_OPCOES = 60;
    private static final int DESLOCAMENTO_INICIAL_Y = -30;
    private static final int POSICAO_Y_RODAPE = 200;

    private static final int MARGEM_MOEDA_X = 25;
    private static final int MARGEM_MOEDA_Y = 20;
    private static final int TAMANHO_ICONE_MOEDA = 36;

    private static final Font FONTE_OPCAO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 32);
    private static final Font FONTE_MOEDAS = new Font(NOME_FONTE_PADRAO, Font.BOLD, 26);
    private static final Font FONTE_RODAPE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 20);

    private final BufferedImage imagemMoeda;
    private int indiceSelecionado;

    public EstadoModos(JogoHaxHax jogo) {
        super(jogo);
        this.imagemMoeda = RecursosVisuais.carregarImagem("/imagens/moeda.png");
        this.indiceSelecionado = 0;
    }

    @Override
    public void atualizar() {
        // Tela estática
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_MENU);

        desenharContadorMoedas(g);

        for (int i = 0; i < OPCOES_MODO.length; i++) {
            boolean selecionada = (i == indiceSelecionado);
            g.setColor(selecionada ? Color.YELLOW : Color.WHITE);
            String textoExibido = selecionada ? "> " + OPCOES_MODO[i] : OPCOES_MODO[i];
            int deslocamentoY = i * ESPACAMENTO_OPCOES + DESLOCAMENTO_INICIAL_Y;
            desenharTextoCentralizado(g, textoExibido, FONTE_OPCAO, deslocamentoY);
        }

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, "ESC -> Voltar", FONTE_RODAPE, POSICAO_Y_RODAPE);
    }

    private void desenharContadorMoedas(Graphics2D g) {
        if (imagemMoeda != null) {
            g.drawImage(
                    imagemMoeda,
                    MARGEM_MOEDA_X,
                    MARGEM_MOEDA_Y,
                    TAMANHO_ICONE_MOEDA,
                    TAMANHO_ICONE_MOEDA,
                    null
            );
        }

        g.setFont(FONTE_MOEDAS);
        g.setColor(Color.YELLOW);
        g.drawString(
                "x " + jogo.getPerfilJogador().getMoedas(),
                MARGEM_MOEDA_X + TAMANHO_ICONE_MOEDA + 10,
                MARGEM_MOEDA_Y + 27
        );
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_UP) {
            indiceSelecionado = (indiceSelecionado - 1 + OPCOES_MODO.length) % OPCOES_MODO.length;
        } else if (codigoTecla == KeyEvent.VK_DOWN) {
            indiceSelecionado = (indiceSelecionado + 1) % OPCOES_MODO.length;
        } else if (codigoTecla == KeyEvent.VK_ENTER) {
            executarOpcaoSelecionada();
        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoMenu(jogo));
        }
    }

    private void executarOpcaoSelecionada() {
        if (indiceSelecionado == OPCAO_CAMPANHA) {
            jogo.trocarEstado(new EstadoPartida(jogo, new FaseSemifinal()));
        } else {
            jogo.trocarEstado(new EstadoLoja(jogo));
        }
    }
}