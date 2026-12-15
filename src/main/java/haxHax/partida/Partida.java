package haxHax.partida;

import haxHax.adversario.AdversarioIA;
import haxHax.bola.Bola;
import haxHax.controle.ControleJogador;
import haxHax.fase.Fase;
import haxHax.fisica.ArenaFisica;
import haxHax.fisica.DetectorGol;
import haxHax.fisica.LadoGol;
import haxHax.fisica.SistemaColisoes;
import haxHax.jogador.Adversario;
import haxHax.jogador.Jogador;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// Para organizar os elementos em campo, a física e as regras de uma partida
public class Partida {
    private static final double FORCA_CHUTE = 5.0;
    private static final double ALCANCE_EXTRA_CHUTE = 8.0;
    private static final double PROPORCAO_POSICAO_JOGADOR = 0.25;
    private static final double PROPORCAO_POSICAO_ADVERSARIO = 0.75;

    private final Fase fase;
    private final Jogador jogador;
    private final Adversario adversario;
    private final Bola bola;

    private final ControleJogador controle;
    private final ArenaFisica arena;
    private final SistemaColisoes colisoes;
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
                fase.getCampoX() + fase.getCampoLargura() * PROPORCAO_POSICAO_JOGADOR,
                centroY,
                controle
        );

        this.adversario = new Adversario(
                fase.getCampoX() + fase.getCampoLargura() * PROPORCAO_POSICAO_ADVERSARIO,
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
                fase.getGolAltura()
        );

        this.colisoes = new SistemaColisoes();
        this.detectorGol = new DetectorGol();
        this.golPendente = null;
        this.inteligenciaArtificial = new AdversarioIA();
    }

    public void atualizar() {
        fase.atualizar();

        jogador.atualizar();
        bola.atualizar();

        LadoGol gol = detectorGol.verificarGol(bola, fase);
        if (gol != null) {
            golPendente = gol;
            reiniciarPosicoes();
            return;
        }

        inteligenciaArtificial.atualizar(adversario, bola, fase);
        adversario.atualizar();

        colisoes.resolverColisao(jogador, bola);
        colisoes.resolverColisao(adversario, bola);
        colisoes.resolverColisao(jogador, adversario);

        colisoes.resolverColisoesComTraves(adversario, fase);
        colisoes.resolverColisoesComRedes(adversario, fase);

        colisoes.resolverColisoesComTraves(jogador, fase);
        colisoes.resolverColisoesComRedes(jogador, fase);

        colisoes.resolverColisoesComGols(bola, fase);

        arena.limitarEntidade(jogador);
        arena.limitarEntidade(adversario);
        arena.limitarBola(bola);

        if (jogador.consumirChute()) {
            chutar();
        }
    }

    private void chutar() {
        double diferencaX = bola.getX() - jogador.getX();
        double diferencaY = bola.getY() - jogador.getY();
        double distancia = Math.sqrt(diferencaX * diferencaX + diferencaY * diferencaY);

        double distanciaMaxima = jogador.getRaio() + bola.getRaio() + ALCANCE_EXTRA_CHUTE;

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
        double centroX = fase.getCampoX() + fase.getCampoLargura() / 2.0;
        double centroY = fase.getCampoY() + fase.getCampoAltura() / 2.0;

        jogador.setX(fase.getCampoX() + fase.getCampoLargura() * PROPORCAO_POSICAO_JOGADOR);
        jogador.setY(centroY);

        adversario.setX(fase.getCampoX() + fase.getCampoLargura() * PROPORCAO_POSICAO_ADVERSARIO);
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

    public void limparControles() {
        controle.limparTeclas();
    }

    public void definirImagemJogador(BufferedImage imagem) {
        jogador.setImagem(imagem);
    }

    public void definirImagemAdversario(BufferedImage imagem) {
        adversario.setImagem(imagem);
    }

    public Jogador getJogador() {
        return jogador;
    }

    public Bola getBola() {
        return bola;
    }
}