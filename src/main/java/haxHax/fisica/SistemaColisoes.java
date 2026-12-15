package haxHax.fisica;

import haxHax.entidade.ObjetoFisico;
import haxHax.fase.Fase;

// Gerencia colisões entre entidades circulares, traves e as redes
public class SistemaColisoes {
    private static final double RESTITUICAO = 0.5;

    public void resolverColisao(ObjetoFisico primeiroObjeto, ObjetoFisico segundoObjeto) {
        if (primeiroObjeto == null || segundoObjeto == null) {
            return;
        }

        double diferencaX = segundoObjeto.getX() - primeiroObjeto.getX();
        double diferencaY = segundoObjeto.getY() - primeiroObjeto.getY();

        double distancia = Math.sqrt(diferencaX * diferencaX + diferencaY * diferencaY);
        double distanciaMinima = primeiroObjeto.getRaio() + segundoObjeto.getRaio();

        if (distancia >= distanciaMinima) {
            return;
        }

        double normalX;
        double normalY;

        if (distancia == 0) {
            normalX = 1;
            normalY = 0;
        } else {
            normalX = diferencaX / distancia;
            normalY = diferencaY / distancia;
        }

        double sobreposicao = distanciaMinima - distancia;
        double massaTotal = primeiroObjeto.getMassaInversa() + segundoObjeto.getMassaInversa();
        double correcao = sobreposicao / massaTotal;

        primeiroObjeto.setX(primeiroObjeto.getX() - normalX * correcao * primeiroObjeto.getMassaInversa());
        primeiroObjeto.setY(primeiroObjeto.getY() - normalY * correcao * primeiroObjeto.getMassaInversa());

        segundoObjeto.setX(segundoObjeto.getX() + normalX * correcao * segundoObjeto.getMassaInversa());
        segundoObjeto.setY(segundoObjeto.getY() + normalY * correcao * segundoObjeto.getMassaInversa());

        double velocidadeRelativaX = segundoObjeto.getVelocidadeX() - primeiroObjeto.getVelocidadeX();
        double velocidadeRelativaY = segundoObjeto.getVelocidadeY() - primeiroObjeto.getVelocidadeY();

        double velocidadeNormal = velocidadeRelativaX * normalX + velocidadeRelativaY * normalY;

        if (velocidadeNormal > 0) {
            return;
        }

        double impulso = -(1 + RESTITUICAO) * velocidadeNormal / massaTotal;
        double impulsoX = impulso * normalX;
        double impulsoY = impulso * normalY;

        primeiroObjeto.setVelocidadeX(primeiroObjeto.getVelocidadeX() - impulsoX * primeiroObjeto.getMassaInversa());
        primeiroObjeto.setVelocidadeY(primeiroObjeto.getVelocidadeY() - impulsoY * primeiroObjeto.getMassaInversa());

        segundoObjeto.setVelocidadeX(segundoObjeto.getVelocidadeX() + impulsoX * segundoObjeto.getMassaInversa());
        segundoObjeto.setVelocidadeY(segundoObjeto.getVelocidadeY() + impulsoY * segundoObjeto.getMassaInversa());
    }

    public void resolverColisoesComGols(ObjetoFisico objeto, Fase fase) {
        if (objeto == null || fase == null) {
            return;
        }

        resolverColisoesComTraves(objeto, fase);

        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();
        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();
        double profundidade = fase.getProfundidadeGol();

        resolverColisaoComParedeVertical(objeto, esquerda - profundidade, golSuperior, golInferior, true);
        resolverColisaoComParedeVertical(objeto, direita + profundidade, golSuperior, golInferior, false);
    }

    public void resolverColisaoComBarreiraDefensiva(ObjetoFisico bola, Fase fase) {
        if (bola == null || fase == null) {
            return;
        }

        double linhaGolEsquerdo = fase.getCampoX();
        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();

        resolverColisaoComSegmento(bola, linhaGolEsquerdo, golSuperior, linhaGolEsquerdo, golInferior);

        // Quicagem da bola na barreira
        double diferencaX = Math.abs(bola.getX() - linhaGolEsquerdo);
        if (diferencaX <= bola.getRaio() + 0.5
                && bola.getY() >= golSuperior
                && bola.getY() <= golInferior
                && bola.getVelocidadeX() <= 0) {
            bola.setVelocidadeX(Math.max(1.5, Math.abs(bola.getVelocidadeX()) * RESTITUICAO));
        }
    }

    public void resolverColisoesComTraves(ObjetoFisico objeto, Fase fase) {
        if (objeto == null || fase == null) {
            return;
        }

        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();
        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();
        double raioTrave = fase.getRaioTrave();

        resolverColisaoComCirculoFixo(objeto, esquerda, golSuperior, raioTrave);
        resolverColisaoComCirculoFixo(objeto, esquerda, golInferior, raioTrave);
        resolverColisaoComCirculoFixo(objeto, direita, golSuperior, raioTrave);
        resolverColisaoComCirculoFixo(objeto, direita, golInferior, raioTrave);
    }

    public void resolverColisoesComRedes(ObjetoFisico objeto, Fase fase) {
        if (objeto == null || fase == null) {
            return;
        }

        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();
        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();
        double profundidade = fase.getProfundidadeGol();

        double fundoEsquerdo = esquerda - profundidade;
        double fundoDireito = direita + profundidade;

        resolverColisaoComSegmento(objeto, fundoEsquerdo, golSuperior, esquerda, golSuperior);
        resolverColisaoComSegmento(objeto, fundoEsquerdo, golInferior, esquerda, golInferior);
        resolverColisaoComSegmento(objeto, fundoEsquerdo, golSuperior, fundoEsquerdo, golInferior);

        resolverColisaoComSegmento(objeto, direita, golSuperior, fundoDireito, golSuperior);
        resolverColisaoComSegmento(objeto, direita, golInferior, fundoDireito, golInferior);
        resolverColisaoComSegmento(objeto, fundoDireito, golSuperior, fundoDireito, golInferior);
    }

    private void resolverColisaoComSegmento(ObjetoFisico objeto,
                                            double x1, double y1,
                                            double x2, double y2) {

        double paredeX = x2 - x1;
        double paredeY = y2 - y1;

        double posicao = ((objeto.getX() - x1) * paredeX + (objeto.getY() - y1) * paredeY)
                / (paredeX * paredeX + paredeY * paredeY);

        posicao = Math.max(0, Math.min(1, posicao));

        double diferencaX = objeto.getX() - (x1 + posicao * paredeX);
        double diferencaY = objeto.getY() - (y1 + posicao * paredeY);
        double distancia = Math.sqrt(diferencaX * diferencaX + diferencaY * diferencaY);

        if (distancia >= objeto.getRaio()) {
            return;
        }

        double normalX;
        double normalY;

        if (distancia == 0) {
            double comprimento = Math.sqrt(paredeX * paredeX + paredeY * paredeY);
            normalX = -paredeY / comprimento;
            normalY = paredeX / comprimento;
        } else {
            normalX = diferencaX / distancia;
            normalY = diferencaY / distancia;
        }

        double sobreposicao = objeto.getRaio() - distancia;
        objeto.setX(objeto.getX() + normalX * sobreposicao);
        objeto.setY(objeto.getY() + normalY * sobreposicao);

        double velocidadeNormal = objeto.getVelocidadeX() * normalX + objeto.getVelocidadeY() * normalY;

        if (velocidadeNormal < 0) {
            objeto.setVelocidadeX(objeto.getVelocidadeX() - velocidadeNormal * normalX);
            objeto.setVelocidadeY(objeto.getVelocidadeY() - velocidadeNormal * normalY);
        }
    }

    private void resolverColisaoComCirculoFixo(ObjetoFisico objeto,
                                               double centroX,
                                               double centroY,
                                               double raioTrave) {

        double diferencaX = objeto.getX() - centroX;
        double diferencaY = objeto.getY() - centroY;
        double distancia = Math.sqrt(diferencaX * diferencaX + diferencaY * diferencaY);
        double distanciaMinima = objeto.getRaio() + raioTrave;

        if (distancia >= distanciaMinima) {
            return;
        }

        double normalX;
        double normalY;

        if (distancia == 0) {
            normalX = 1;
            normalY = 0;
        } else {
            normalX = diferencaX / distancia;
            normalY = diferencaY / distancia;
        }

        double sobreposicao = distanciaMinima - distancia;
        objeto.setX(objeto.getX() + normalX * sobreposicao);
        objeto.setY(objeto.getY() + normalY * sobreposicao);

        double velocidadeNormal = objeto.getVelocidadeX() * normalX + objeto.getVelocidadeY() * normalY;

        if (velocidadeNormal < 0) {
            double impulso = (1 + RESTITUICAO) * velocidadeNormal;
            objeto.setVelocidadeX(objeto.getVelocidadeX() - impulso * normalX);
            objeto.setVelocidadeY(objeto.getVelocidadeY() - impulso * normalY);
        }
    }

    private void resolverColisaoComParedeVertical(ObjetoFisico objeto,
                                                  double paredeX,
                                                  double golSuperior,
                                                  double golInferior,
                                                  boolean paredeEsquerda) {

        double raio = objeto.getRaio();

        if (objeto.getY() + raio <= golSuperior || objeto.getY() - raio >= golInferior) {
            return;
        }

        if (paredeEsquerda) {
            if (objeto.getX() - raio < paredeX) {
                objeto.setX(paredeX + raio);
                if (objeto.getVelocidadeX() < 0) {
                    objeto.setVelocidadeX(-objeto.getVelocidadeX() * RESTITUICAO);
                }
            }
        } else {
            if (objeto.getX() + raio > paredeX) {
                objeto.setX(paredeX - raio);
                if (objeto.getVelocidadeX() > 0) {
                    objeto.setVelocidadeX(-objeto.getVelocidadeX() * RESTITUICAO);
                }
            }
        }
    }
}