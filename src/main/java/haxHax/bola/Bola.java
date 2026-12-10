package haxHax.bola;

import haxHax.entidade.ObjetoFisico;

import java.awt.Color;
import java.awt.Graphics2D;

public class Bola extends ObjetoFisico {

    private Color cor;

    public Bola(double x, double y) {

        super(x, y, 10, 1.0, 0.99);

        this.cor = Color.WHITE;
    }

    @Override
    public void atualizar() {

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

        g.setColor(cor);

        g.fillOval(
                (int) (getX() - getRaio()),
                (int) (getY() - getRaio()),
                diametro,
                diametro
        );

        g.setColor(Color.BLACK);

        g.drawOval(
                (int) (getX() - getRaio()),
                (int) (getY() - getRaio()),
                diametro,
                diametro
        );
    }

    public void aplicarImpulso(double impulsoX, double impulsoY) {

        setVelocidadeX(
                getVelocidadeX() + impulsoX * getMassaInversa()
        );

        setVelocidadeY(
                getVelocidadeY() + impulsoY * getMassaInversa()
        );
    }

    public void parar() {

        setVelocidadeX(0);
        setVelocidadeY(0);
    }
}
