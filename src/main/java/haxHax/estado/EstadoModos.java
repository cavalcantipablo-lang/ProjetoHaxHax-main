package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.FaseSemifinal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import haxHax.fase.FaseFinal;

// Tela de seleção entre modo campanha e loja
public class EstadoModos extends EstadoJogo {
    private static final String[] OPCOES_MODO = {"Jogar campanha", "Loja"};
    private static final int OPCAO_CAMPANHA = 0;
    private static final int ESPACAMENTO_OPCOES = 60;
    private static final int DESLOCAMENTO_INICIAL_Y = -30;
    private static final int POSICAO_Y_RODAPE = 200;

    private static final Font FONTE_OPCAO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 32);
    private static final Font FONTE_RODAPE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 20);

    private int indiceSelecionado;

    public EstadoModos(JogoHaxHax jogo) {
        super(jogo);
        this.indiceSelecionado = 0;
    }

    @Override
    public void atualizar() {
        // Tela estática
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_MENU);

        for (int i = 0; i < OPCOES_MODO.length; i++) {
            boolean selecionada = (i == indiceSelecionado);
            g.setColor(selecionada ? Color.YELLOW : Color.WHITE);
            String textoExibido = selecionada ? "> " + OPCOES_MODO[i] : OPCOES_MODO[i];
            int deslocamentoY = i * ESPACAMENTO_OPCOES + DESLOCAMENTO_INICIAL_Y;
            desenharTextoCentralizado(g, textoExibido, FONTE_OPCAO, deslocamentoY);
        }

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, "'ESC' -> Voltar", FONTE_RODAPE, POSICAO_Y_RODAPE);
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

            if (jogo.isFinalDesbloqueada()) {
                jogo.trocarEstado(
                        new EstadoPartida(jogo, new FaseFinal())
                );

            } else {
                jogo.trocarEstado(
                        new EstadoPartida(jogo, new FaseSemifinal())
                );
            }

        } else {
            jogo.trocarEstado(new EstadoLoja(jogo));
        }
    }
}