package haxHax.entidade;

import haxHax.base.Atualizavel;
import haxHax.base.Desenhavel;

import java.awt.Graphics2D;

// Representa qualquer corpo circular com posição, velocidade, massa e amortecimento
public abstract class ObjetoFisico implements Atualizavel, Desenhavel {
    private double x;
    private double y;

    private double velocidadeX;
    private double velocidadeY;

    private final double raio;
    private final double massaInversa;
    private final double amortecimento;

    public ObjetoFisico(double x, double y, double raio,
                        double massaInversa, double amortecimento) {

        if (raio <= 0) {
            throw new IllegalArgumentException("O raio deve ser maior que 0.");
        }

        if (massaInversa <= 0) {
            throw new IllegalArgumentException("A massa inversa deve ser maior que 0.");
        }

        if (amortecimento < 0 || amortecimento > 1) {
            throw new IllegalArgumentException("Amortecimento deve estar entre 0 e 1.");
        }

        this.x = x;
        this.y = y;
        this.raio = raio;
        this.massaInversa = massaInversa;
        this.amortecimento = amortecimento;

        this.velocidadeX = 0;
        this.velocidadeY = 0;
    }

    // Atualiza a posição com base na velocidade atual e aplica o amortecimento
    protected void integrarMovimento() {
        this.x += this.velocidadeX;
        this.y += this.velocidadeY;

        this.velocidadeX *= this.amortecimento;
        this.velocidadeY *= this.amortecimento;
    }

    // Restringe o vetor velocidade ao limite máximo
    protected void limitarVelocidade(double velocidadeMaxima) {
        double velocidadeAtual = Math.sqrt(
                velocidadeX * velocidadeX + velocidadeY * velocidadeY
        );

        if (velocidadeAtual > velocidadeMaxima) {
            double fator = velocidadeMaxima / velocidadeAtual;
            this.velocidadeX *= fator;
            this.velocidadeY *= fator;
        }
    }

    @Override
    public abstract void atualizar();

    @Override
    public abstract void desenhar(Graphics2D g);

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVelocidadeX() {
        return velocidadeX;
    }

    public void setVelocidadeX(double velocidadeX) {
        this.velocidadeX = velocidadeX;
    }

    public double getVelocidadeY() {
        return velocidadeY;
    }

    public void setVelocidadeY(double velocidadeY) {
        this.velocidadeY = velocidadeY;
    }

    public double getRaio() {
        return raio;
    }

    public double getMassaInversa() {
        return massaInversa;
    }

    public double getAmortecimento() {
        return amortecimento;
    }
}