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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.image.BufferedImage;

// Para organizar os elementos, a física e as regras de uma partida em campo
public class Partida {
    private static final double FORCA_CHUTE = 5.0;
    private static final double FORCA_CHUTE_CERTEIRO = 14.5;
    private static final double ALCANCE_EXTRA_CHUTE = 8.0;
    private static final double PROPORCAO_POSICAO_JOGADOR = 0.25;
    private static final double PROPORCAO_POSICAO_ADVERSARIO = 0.75;

    private static final int DURACAO_BARREIRA_FRAMES = 120; // mais ou menos uns 2s em frames
    private static final int LARGURA_BARREIRA = 8;
    private static final int DURACAO_INDICADOR_ALCANCE_FRAMES = 60; // 1 segundo
    private static final Color COR_INDICADOR_ALCANCE_CHUTE = new Color(220, 40, 40, 210);
    private static final Color COR_BARREIRA_PREENCHIMENTO = new Color(180, 180, 180, 140);
    private static final Color COR_BARREIRA_BORDA = new Color(130, 130, 130, 200);

    private int framesIndicadorAlcanceChuteRestantes;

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
    private int framesBarreiraRestantes;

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
        this.framesBarreiraRestantes = 0;
        this.inteligenciaArtificial = new AdversarioIA();
    }

    public void atualizar() {
        fase.atualizar();

        if (framesIndicadorAlcanceChuteRestantes > 0) {
            framesIndicadorAlcanceChuteRestantes--;
        }

        if (framesBarreiraRestantes > 0) {
            framesBarreiraRestantes--;
        }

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

        if (framesBarreiraRestantes > 0) {
            colisoes.resolverColisaoComBarreiraDefensiva(bola, fase);
        }

        arena.limitarEntidade(jogador);
        arena.limitarEntidade(adversario);
        arena.limitarBola(bola);

        if (jogador.consumirChute()) {
            chutar();
        }
    }

    public void ativarIndicadorAlcanceChute() {
        framesIndicadorAlcanceChuteRestantes = DURACAO_INDICADOR_ALCANCE_FRAMES;
    }

    public boolean ativarBarreiraDefensiva() {
        if (framesBarreiraRestantes > 0) {
            return false;
        }
        framesBarreiraRestantes = DURACAO_BARREIRA_FRAMES;
        return true;
    }

    public boolean ativarChuteCerteiro() {
        double diferencaX = bola.getX() - jogador.getX();
        double diferencaY = bola.getY() - jogador.getY();
        double distancia = Math.sqrt(diferencaX * diferencaX + diferencaY * diferencaY);

        double distanciaMaxima = jogador.getRaio() + bola.getRaio() + ALCANCE_EXTRA_CHUTE;

        if (distancia > distanciaMaxima) {
            return false;
        }

        double centroGolAdversarioX = fase.getCampoX() + fase.getCampoLargura();
        double centroGolAdversarioY = fase.getGolY() + fase.getGolAltura() / 2.0;

        double direcaoGolX = centroGolAdversarioX - bola.getX();
        double direcaoGolY = centroGolAdversarioY - bola.getY();
        double distanciaAteGol = Math.sqrt(direcaoGolX * direcaoGolX + direcaoGolY * direcaoGolY);

        if (distanciaAteGol == 0) {
            return false;
        }

        bola.parar();
        bola.aplicarImpulso(
                (direcaoGolX / distanciaAteGol) * FORCA_CHUTE_CERTEIRO,
                (direcaoGolY / distanciaAteGol) * FORCA_CHUTE_CERTEIRO
        );
        return true;
    }

    public boolean consumirPoderJogador() {
        return jogador.consumirPoder();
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
        framesBarreiraRestantes = 0;
        framesIndicadorAlcanceChuteRestantes = 0;
    }

    public void desenhar(Graphics2D g) {
        fase.desenhar(g);

        if (framesBarreiraRestantes > 0) {
            desenharBarreiraDefensiva(g);
        }

        if (framesIndicadorAlcanceChuteRestantes > 0) {
            desenharIndicadorAlcanceChute(g);
        }

        jogador.desenhar(g);
        adversario.desenhar(g);
        bola.desenhar(g);
    }

    private void desenharBarreiraDefensiva(Graphics2D g) {
        Stroke tracoOriginal = g.getStroke();

        int x = fase.getCampoX() - LARGURA_BARREIRA / 2;
        int y = fase.getGolY();
        int altura = fase.getGolAltura();

        g.setColor(COR_BARREIRA_PREENCHIMENTO);
        g.fillRect(x, y, LARGURA_BARREIRA, altura);

        g.setStroke(new BasicStroke(1.0f));
        g.setColor(COR_BARREIRA_BORDA);
        g.fillRect(x, y, LARGURA_BARREIRA, altura);

        g.setStroke(tracoOriginal);
    }

    private void desenharIndicadorAlcanceChute(Graphics2D g) {
        Stroke tracoOriginal = g.getStroke();

        double raioAlcanceVisual = jogador.getRaio() + ALCANCE_EXTRA_CHUTE;
        int diametro = (int) Math.round(raioAlcanceVisual * 2);
        int x = (int) Math.round(jogador.getX() - raioAlcanceVisual);
        int y = (int) Math.round(jogador.getY() - raioAlcanceVisual);

        g.setStroke(new BasicStroke(2.0f));
        g.setColor(COR_INDICADOR_ALCANCE_CHUTE);
        g.drawOval(x, y, diametro, diametro);

        g.setStroke(tracoOriginal);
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