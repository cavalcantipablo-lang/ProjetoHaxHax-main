package haxHax.jogador;

import haxHax.entidade.ObjetoFisico;
import haxHax.controle.ControleJogador;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Jogador extends ObjetoFisico {

    private final ControleJogador controle;

    private Color cor;
    private BufferedImage imagem;

    private double ultimaDirecaoX;
    private double ultimaDirecaoY;

    private static final double ACELERACAO = 0.1;
    private static final double VELOCIDADE_MAXIMA = 3.0;

    public Jogador(double x, double y, ControleJogador controle) {

        super(x, y, 15, 0.5, 0.96);

        this.controle = controle;
        this.cor = Color.BLUE;

        this.ultimaDirecaoX = 1;
        this.ultimaDirecaoY = 0;
    }

    public void setImagem(BufferedImage imagem) {
        this.imagem = imagem;
    }

    @Override
    public void atualizar() {

        double direcaoX = controle.getMovimentoX();
        double direcaoY = controle.getMovimentoY();

        double comprimento = Math.sqrt(
                direcaoX * direcaoX + direcaoY * direcaoY
        );

        if (comprimento > 0) {

            direcaoX /= comprimento;
            direcaoY /= comprimento;

            ultimaDirecaoX = direcaoX;
            ultimaDirecaoY = direcaoY;

            setVelocidadeX(
                    getVelocidadeX() + direcaoX * ACELERACAO
            );

            setVelocidadeY(
                    getVelocidadeY() + direcaoY * ACELERACAO
            );
        }

        double velocidade = Math.sqrt(
                getVelocidadeX() * getVelocidadeX()
                        + getVelocidadeY() * getVelocidadeY()
        );

        if (velocidade > VELOCIDADE_MAXIMA) {

            double fator = VELOCIDADE_MAXIMA / velocidade;

            setVelocidadeX(getVelocidadeX() * fator);
            setVelocidadeY(getVelocidadeY() * fator);
        }

        setX(getX() + getVelocidadeX());
        setY(getY() + getVelocidadeY());

        setVelocidadeX(
                getVelocidadeX() * getAmortecimento()
        );

        setVelocidadeY(
                getVelocidadeY() * getAmortecimento()
        );
    }

    @Override
    public void desenhar(Graphics2D g) {

        int diametro = (int) (getRaio() * 2);

        if (imagem != null) {
            g.drawImage(imagem,
                    (int) (getX() - getRaio()),
                    (int) (getY() - getRaio()),
                    diametro, diametro, null);
            return;
        }

        g.setColor(cor);

        g.fillOval(
                (int) (getX() - getRaio()),
                (int) (getY() - getRaio()),
                diametro,
                diametro
        );

        g.setColor(Color.WHITE);

        g.drawOval(
                (int) (getX() - getRaio()),
                (int) (getY() - getRaio()),
                diametro,
                diametro
        );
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