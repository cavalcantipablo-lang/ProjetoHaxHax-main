package haxHax.partida;

import haxHax.bola.Bola;
import haxHax.controle.ControleJogador;
import haxHax.fase.Fase;
import haxHax.fisica.ArenaFisica;
import haxHax.fisica.SistemaColisoes;
import haxHax.jogador.Jogador;
import haxHax.jogador.Adversario;
import haxHax.adversario.AdversarioIA;
import haxHax.fisica.DetectorGol;
import haxHax.fisica.LadoGol;

import java.awt.Graphics2D;

public class Partida {

    private static final double FORCA_CHUTE = 5.0;

    private final Fase fase;
    private final Jogador jogador;
    private final Bola bola;

    private final ControleJogador controle;
    private final ArenaFisica arena;
    private final SistemaColisoes colisoes;
    private final Adversario adversario;
    private final AdversarioIA inteligenciaArtificial;
    private final DetectorGol detectorGol;
    private LadoGol golPendente;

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

        // Cria o adversário no lado direito do campo.
        this.adversario = new Adversario(
                fase.getCampoX() + fase.getCampoLargura() * 0.75,
                centroY,
                fase.getAceleracaoAdversario(),
                fase.getVelocidadeMaximaAdversario()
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

        this.detectorGol = new DetectorGol();
        this.golPendente = null;

        this.inteligenciaArtificial = new AdversarioIA();
    }

    public void atualizar() {

        fase.atualizar();

        // Atualiza o movimento do jogador e da bola.
        jogador.atualizar();
        bola.atualizar();

        LadoGol gol = detectorGol.verificarGol(bola, fase);

        if (gol != null) {
            golPendente = gol;
            reiniciarPosicoes();
            return;
        }

        // Atualiza as decisões da inteligência artificial.
        inteligenciaArtificial.atualizar(
                adversario,
                bola,
                fase
        );

        // Executa o movimento físico do adversário.
        adversario.atualizar();

        // Resolve o contato entre jogador e bola.
        colisoes.resolverColisao(jogador, bola);

        // Resolve os contatos do adversário.
        colisoes.resolverColisao(adversario, bola);
        colisoes.resolverColisao(jogador, adversario);

        colisoes.resolverColisoesComTraves(adversario, fase);
        colisoes.resolverColisoesComRedes(adversario, fase);

        // O jogador bate nas traves e nas paredes da rede
        colisoes.resolverColisoesComTraves(jogador, fase);
        colisoes.resolverColisoesComRedes(jogador, fase);

        // A bola bate nas traves e no fundo dos gols.
        colisoes.resolverColisoesComGols(bola, fase);

        // Aplica os limites físicos independentes.
        arena.limitarJogador(jogador);
        arena.limitarBola(bola);
        arena.limitarAdversario(adversario);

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

    public LadoGol consumirGol() {

        LadoGol gol = golPendente;
        golPendente = null;

        return gol;
    }

    private void reiniciarPosicoes() {

        double centroX = fase.getCampoX()
                + fase.getCampoLargura() / 2.0;

        double centroY = fase.getCampoY()
                + fase.getCampoAltura() / 2.0;

        jogador.setX(
                fase.getCampoX() + fase.getCampoLargura() * 0.25
        );

        jogador.setY(centroY);

        adversario.setX(
                fase.getCampoX() + fase.getCampoLargura() * 0.75
        );

        adversario.setY(centroY);

        bola.setX(centroX);
        bola.setY(centroY);

        jogador.setVelocidadeX(0);
        jogador.setVelocidadeY(0);

        adversario.setVelocidadeX(0);
        adversario.setVelocidadeY(0);

        bola.parar();
    }

    public void desenhar(Graphics2D g) {

        fase.desenhar(g);
        jogador.desenhar(g);
        adversario.desenhar(g);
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