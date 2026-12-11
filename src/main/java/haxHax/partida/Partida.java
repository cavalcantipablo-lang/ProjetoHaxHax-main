package haxHax.partida;

import haxHax.bola.Bola;
import haxHax.controle.ControleJogador;
import haxHax.fase.Fase;
import haxHax.fisica.ArenaFisica;
import haxHax.fisica.SistemaColisoes;
import haxHax.jogador.Jogador;

import java.awt.Graphics2D;

public class Partida {

    private static final double FORCA_CHUTE = 5.0;

    private final Fase fase;
    private final Jogador jogador;
    private final Bola bola;

    private final ControleJogador controle;
    private final ArenaFisica arena;
    private final SistemaColisoes colisoes;

    public Partida(Fase fase) {

        if (fase == null) {
            throw new IllegalArgumentException("A fase não pode ser nula.");
        }

        this.fase = fase;

        this.controle = new ControleJogador();

        double centroX = fase.getCampoX() + fase.getCampoLargura() / 2.0;
        double centroY = fase.getCampoY() + fase.getCampoAltura() / 2.0;

        this.jogador = new Jogador(
                fase.getCampoX() + fase.getCampoLargura() * 0.25,
                centroY,
                controle
        );

        this.bola = new Bola(centroX, centroY);

        this.arena = new ArenaFisica(
                fase.getCampoX(),
                fase.getCampoY(),
                fase.getCampoLargura(),
                fase.getCampoAltura(),
                fase.getProfundidadeGol(),
                fase.getProfundidadeGol(),
                fase.getGolAltura()
        );

        this.colisoes = new SistemaColisoes();
    }

    public void atualizar() {

        fase.atualizar();

        // Atualiza o movimento dos objetos.
        jogador.atualizar();
        bola.atualizar();

        // Resolve o contato entre jogador e bola.
        colisoes.resolverColisao(jogador, bola);

        // O jogador bate nas traves e nas paredes da rede
        colisoes.resolverColisoesComTraves(jogador, fase);
        colisoes.resolverColisoesComRedes(jogador, fase);

        // A bola bate nas traves e no fundo dos gols.
        colisoes.resolverColisoesComGols(bola, fase);

        // Aplica os limites físicos independentes.
        arena.limitarJogador(jogador);
        arena.limitarBola(bola);

        // Verifica se o jogador solicitou um chute.
        if (jogador.consumirChute()) {
            chutar();
        }
    }

    private void chutar() {

        double diferencaX = bola.getX() - jogador.getX();
        double diferencaY = bola.getY() - jogador.getY();

        double distancia = Math.sqrt(
                diferencaX * diferencaX + diferencaY * diferencaY
        );

        // Só permite chutar quando o jogador está próximo da bola.
        double distanciaMaxima = jogador.getRaio() + bola.getRaio() + 8;

        if (distancia > distanciaMaxima) {
            return;
        }

        bola.aplicarImpulso(
                jogador.getUltimaDirecaoX() * FORCA_CHUTE,
                jogador.getUltimaDirecaoY() * FORCA_CHUTE
        );
    }

    public void desenhar(Graphics2D g) {

        fase.desenhar(g);
        jogador.desenhar(g);
        bola.desenhar(g);
    }

    public void teclaPressionada(int codigoTecla) {
        controle.teclaPressionada(codigoTecla);
    }

    public void teclaSolta(int codigoTecla) {
        controle.teclaSolta(codigoTecla);
    }

    public void definirImagemJogador(java.awt.image.BufferedImage imagem) {
        jogador.setImagem(imagem);
    }
    public Jogador getJogador() {
        return jogador;
    }

    public Bola getBola() {
        return bola;
    }
}