package haxHax.jogador;

import haxHax.entidade.ObjetoFisico;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Adversario extends ObjetoFisico {
    private static final double RAIO_PADRAO = 14.0;
    private static final double MASSA_INVERSA = 0.5;
    private static final double AMORTECIMENTO = 0.96;
    private static final double FATOR_FRENAGEM = 0.85;

    private final double aceleracao;
    private final double velocidadeMaxima;
    private final Color cor;
    private BufferedImage imagem;

    public Adversario(double x, double y, double aceleracao, double velocidadeMaxima) {
        super(x, y, RAIO_PADRAO, MASSA_INVERSA, AMORTECIMENTO);

        this.aceleracao = aceleracao;
        this.velocidadeMaxima = velocidadeMaxima;
        this.cor = Color.RED;
        this.imagem = null;
    }

    public void setImagem(BufferedImage imagem) {
        this.imagem = imagem;
    }

    public void mover(double direcaoX, double direcaoY) {
        double comprimento = Math.sqrt(direcaoX * direcaoX + direcaoY * direcaoY);

        if (comprimento == 0) {
            return;
        }

        direcaoX /= comprimento;
        direcaoY /= comprimento;

        setVelocidadeX(getVelocidadeX() + direcaoX * aceleracao);
        setVelocidadeY(getVelocidadeY() + direcaoY * aceleracao);

        limitarVelocidade(velocidadeMaxima);
    }

    public void frear() {
        setVelocidadeX(getVelocidadeX() * FATOR_FRENAGEM);
        setVelocidadeY(getVelocidadeY() * FATOR_FRENAGEM);
    }

    @Override
    public void atualizar() {
        integrarMovimento();
    }

    @Override
    public void desenhar(Graphics2D g) {
        int diametro = (int) (getRaio() * 2);
        int desenhoX = (int) (getX() - getRaio());
        int desenhoY = (int) (getY() - getRaio());

        if (imagem != null) {
            g.drawImage(imagem, desenhoX, desenhoY, diametro, diametro, null);
        } else {
            g.setColor(cor);
            g.fillOval(desenhoX, desenhoY, diametro, diametro);
        }

        g.setColor(Color.WHITE);
        g.drawOval(desenhoX, desenhoY, diametro, diametro);
    }
}