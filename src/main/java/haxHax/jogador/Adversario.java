
package haxHax.jogador;

import haxHax.entidade.ObjetoFisico;

import java.awt.Color;
import java.awt.Graphics2D;

public class Adversario extends ObjetoFisico {

    private final double aceleracao;
    private final double velocidadeMaxima;

    private final Color cor;

    public Adversario(
            double x,
            double y,
            double aceleracao,
            double velocidadeMaxima) {

        super(x, y, 15, 0.5, 0.96);

        this.aceleracao = aceleracao;
        this.velocidadeMaxima = velocidadeMaxima;
        this.cor = Color.RED;
    }

    // Recebe a direção de movimento que será utilizada pela IA.
    public void mover(double direcaoX, double direcaoY) {

        double comprimento = Math.sqrt(
                direcaoX * direcaoX + direcaoY * direcaoY
        );

        if (comprimento == 0) {
            return;
        }

        direcaoX /= comprimento;
        direcaoY /= comprimento;

        setVelocidadeX(
                getVelocidadeX() + direcaoX * aceleracao
        );

        setVelocidadeY(
                getVelocidadeY() + direcaoY * aceleracao
        );

        limitarVelocidade();
    }

    private void limitarVelocidade() {

        double velocidade = Math.sqrt(
                getVelocidadeX() * getVelocidadeX()
                        + getVelocidadeY() * getVelocidadeY()
        );

        if (velocidade > velocidadeMaxima) {

            double fator = velocidadeMaxima / velocidade;

            setVelocidadeX(getVelocidadeX() * fator);
            setVelocidadeY(getVelocidadeY() * fator);
        }
    }

    public void frear() {
        setVelocidadeX(getVelocidadeX() * 0.85);
        setVelocidadeY(getVelocidadeY() * 0.85);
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

        g.setColor(Color.WHITE);

        g.drawOval(
                (int) (getX() - getRaio()),
                (int) (getY() - getRaio()),
                diametro,
                diametro
        );
    }
}
