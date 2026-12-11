package haxHax.bola;

import haxHax.entidade.ObjetoFisico;

import java.awt.Color;
import java.awt.Graphics2D;

// Representa a bola da partida e suas reações
public class Bola extends ObjetoFisico {
    private static final double RAIO_PADRAO = 10.0;
    private static final double MASSA_INVERSA = 1.0;
    private static final double AMORTECIMENTO = 0.99;

    private final Color cor;

    public Bola(double x, double y) {
        super(x, y, RAIO_PADRAO, MASSA_INVERSA, AMORTECIMENTO);
        this.cor = Color.WHITE;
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

        g.setColor(cor);
        g.fillOval(desenhoX, desenhoY, diametro, diametro);

        g.setColor(Color.BLACK);
        g.drawOval(desenhoX, desenhoY, diametro, diametro);
    }

    public void aplicarImpulso(double impulsoX, double impulsoY) {
        setVelocidadeX(getVelocidadeX() + impulsoX * getMassaInversa());
        setVelocidadeY(getVelocidadeY() + impulsoY * getMassaInversa());
    }

    public void parar() {
        setVelocidadeX(0);
        setVelocidadeY(0);
    }
}