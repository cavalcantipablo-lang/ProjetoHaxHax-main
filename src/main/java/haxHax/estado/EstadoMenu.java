package haxHax.estado;

import haxHax.JogoHaxHax;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

// Tela inicial do jogo
public class EstadoMenu extends EstadoJogo {
    private static final String[] OPCOES = {"Jogar", "Sair"};
    private static final int OPCAO_JOGAR = 0;
    private static final int ESPACAMENTO_OPCOES = 50;
    private static final int POSICAO_Y_TITULO = -120;

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 30);
    private static final Font FONTE_OPCAO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 32);

    private int indiceSelecionado;

    public EstadoMenu(JogoHaxHax jogo) {
        super(jogo);
        this.indiceSelecionado = 0;
    }

    @Override
    public void atualizar() {
        // Menu estático não possui 'atualização contínua'
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_MENU);

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, "HAXHAX", FONTE_TITULO, POSICAO_Y_TITULO);

        for (int i = 0; i < OPCOES.length; i++) {
            boolean selecionada = (i == indiceSelecionado);
            g.setColor(selecionada ? Color.YELLOW : Color.WHITE);
            String textoExibido = selecionada ? "> " + OPCOES[i] : OPCOES[i];
            desenharTextoCentralizado(g, textoExibido, FONTE_OPCAO, i * ESPACAMENTO_OPCOES);
        }
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_UP) {
            indiceSelecionado = (indiceSelecionado - 1 + OPCOES.length) % OPCOES.length;
        } else if (codigoTecla == KeyEvent.VK_DOWN) {
            indiceSelecionado = (indiceSelecionado + 1) % OPCOES.length;
        } else if (codigoTecla == KeyEvent.VK_ENTER) {
            executarOpcaoSelecionada();
        }
    }

    private void executarOpcaoSelecionada() {
        if (indiceSelecionado == OPCAO_JOGAR) {
            jogo.trocarEstado(new EstadoModos(jogo));
        } else {
            System.exit(0);
        }
    }
}