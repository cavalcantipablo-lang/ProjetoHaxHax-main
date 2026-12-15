package haxHax.jogador;

import haxHax.controle.ControleJogador;
import haxHax.entidade.ObjetoFisico;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Jogador extends ObjetoFisico {
    private static final double RAIO_PADRAO = 15.0;
    private static final double MASSA_INVERSA = 0.5;
    private static final double AMORTECIMENTO = 0.96;
    private static final double ACELERACAO = 0.1;
    private static final double VELOCIDADE_MAXIMA = 3.0;

    private final ControleJogador controle;
    private final Color cor;
    private BufferedImage imagem;

    private double ultimaDirecaoX;
    private double ultimaDirecaoY;

    public Jogador(double x, double y, ControleJogador controle) {
        super(x, y, RAIO_PADRAO, MASSA_INVERSA, AMORTECIMENTO);

        if (controle == null) {
            throw new IllegalArgumentException("O controle do jogador não pode ser nulo.");
        }

        this.controle = controle;
        this.cor = Color.BLUE;
        this.ultimaDirecaoX = 1;
        this.ultimaDirecaoY = 0;
    }

    public boolean consumirPoder() {
        return controle.consumirPoder();
    }

    public void setImagem(BufferedImage imagem) {
        this.imagem = imagem;
    }

    @Override
    public void atualizar() {
        double direcaoX = controle.getMovimentoX();
        double direcaoY = controle.getMovimentoY();

        double comprimento = Math.sqrt(direcaoX * direcaoX + direcaoY * direcaoY);

        if (comprimento > 0) {
            direcaoX /= comprimento;
            direcaoY /= comprimento;

            ultimaDirecaoX = direcaoX;
            ultimaDirecaoY = direcaoY;

            setVelocidadeX(getVelocidadeX() + direcaoX * ACELERACAO);
            setVelocidadeY(getVelocidadeY() + direcaoY * ACELERACAO);
        }

        limitarVelocidade(VELOCIDADE_MAXIMA);
        integrarMovimento();
    }

    @Override
    public void desenhar(Graphics2D g) {
        int diametro = (int) (getRaio() * 2);
        int desenhoX = (int) (getX() - getRaio());
        int desenhoY = (int) (getY() - getRaio());

        if (imagem != null) {
            g.drawImage(imagem, desenhoX, desenhoY, diametro, diametro, null);
            return;
        }

        g.setColor(cor);
        g.fillOval(desenhoX, desenhoY, diametro, diametro);

        g.setColor(Color.WHITE);
        g.drawOval(desenhoX, desenhoY, diametro, diametro);
    }

    public double getUltimaDirecaoX() {
        return ultimaDirecaoX;
    }

    public double getUltimaDirecaoY() {
        return ultimaDirecaoY;
    }

    public boolean consumirChute() {
        return controle.consumirChute();
    }
}