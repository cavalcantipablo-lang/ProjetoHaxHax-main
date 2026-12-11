package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.fase.Fase;
import haxHax.fase.FaseFinal;
import haxHax.fase.FaseSemifinal;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import haxHax.partida.Partida;

// Responsável pela execução da partida, HUD e controle da fase
public class EstadoPartida extends EstadoJogo {
    private static final Color COR_FUNDO_PARTIDA = new Color(20, 70, 35);
    private static final int POSICAO_Y_NUMERO_FASE = -230;
    private static final int POSICAO_Y_NOME_FASE = -205;

    private static final Font FONTE_NUMERO_FASE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_NOME_FASE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 18);

    private Fase faseAtual;
    private Partida partida;

    public EstadoPartida(JogoHaxHax jogo, Fase faseInicial) {
        super(jogo);
        this.faseAtual = faseInicial;
        this.partida = new Partida(faseInicial);
        aplicarSkin();
    }

    // Passa para a bola a imagem da skin equipada na loja, se houver
    private void aplicarSkin() {
        int equipada = jogo.getSkinEquipada();
        if (equipada >= 0) {
            partida.definirImagemJogador(jogo.getSkins().get(equipada).getImagem());
        }
    }

    @Override
    public void atualizar() {
        partida.atualizar();
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_PARTIDA);

        desenharCabecalhoFase(g);
        partida.desenhar(g);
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
            return;
        }

        if (codigoTecla == KeyEvent.VK_1) {
            faseAtual = new FaseSemifinal();
            partida = new Partida(faseAtual);
            aplicarSkin();
            return;
        }

        if (codigoTecla == KeyEvent.VK_2) {
            faseAtual = new FaseFinal();
            partida = new Partida(faseAtual);
            aplicarSkin();
            return;
        }

        partida.teclaPressionada(codigoTecla);
    }

    @Override
    public void teclaSolta(int codigoTecla) {
        partida.teclaSolta(codigoTecla);
    }
}