package haxHax.fisica;

import haxHax.entidade.ObjetoFisico;
import haxHax.fase.Fase;

public class SistemaColisoes {

    private static final double RESTITUICAO = 0.5;

    // Colisão entre dois objetos físicos.
    public void resolverColisao(ObjetoFisico a, ObjetoFisico b) {

        double diferencaX = b.getX() - a.getX();
        double diferencaY = b.getY() - a.getY();

        double distancia = Math.sqrt(
                diferencaX * diferencaX + diferencaY * diferencaY
        );

        double distanciaMinima = a.getRaio() + b.getRaio();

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
        double massaTotal = a.getMassaInversa() + b.getMassaInversa();

        double correcao = sobreposicao / massaTotal;

        a.setX(a.getX() - normalX * correcao * a.getMassaInversa());
        a.setY(a.getY() - normalY * correcao * a.getMassaInversa());

        b.setX(b.getX() + normalX * correcao * b.getMassaInversa());
        b.setY(b.getY() + normalY * correcao * b.getMassaInversa());

        double velocidadeRelativaX =
                b.getVelocidadeX() - a.getVelocidadeX();

        double velocidadeRelativaY =
                b.getVelocidadeY() - a.getVelocidadeY();

        double velocidadeNormal =
                velocidadeRelativaX * normalX
                        + velocidadeRelativaY * normalY;

        if (velocidadeNormal > 0) {
            return;
        }

        double impulso =
                -(1 + RESTITUICAO) * velocidadeNormal / massaTotal;

        double impulsoX = impulso * normalX;
        double impulsoY = impulso * normalY;

        a.setVelocidadeX(
                a.getVelocidadeX() - impulsoX * a.getMassaInversa()
        );

        a.setVelocidadeY(
                a.getVelocidadeY() - impulsoY * a.getMassaInversa()
        );

        b.setVelocidadeX(
                b.getVelocidadeX() + impulsoX * b.getMassaInversa()
        );

        b.setVelocidadeY(
                b.getVelocidadeY() + impulsoY * b.getMassaInversa()
        );
    }

    // Verifica colisões do objeto com as quatro traves e o fundo dos gols.
    public void resolverColisoesComGols(ObjetoFisico objeto, Fase fase) {

        resolverColisoesComTraves(objeto, fase);

        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();

        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();

        double profundidade = fase.getProfundidadeGol();

        // Fundo do gol esquerdo.
        resolverColisaoComParedeVertical(
                objeto,
                esquerda - profundidade,
                golSuperior,
                golInferior,
                true
        );

        // Fundo do gol direito.
        resolverColisaoComParedeVertical(
                objeto,
                direita + profundidade,
                golSuperior,
                golInferior,
                false
        );
    }

    // Verifica colisões do objeto apenas com as quatro traves.
    public void resolverColisoesComTraves(ObjetoFisico objeto, Fase fase) {

        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();

        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();

        double raioTrave = fase.getRaioTrave();

        // Traves do gol esquerdo.
        resolverColisaoComCirculoFixo(
                objeto, esquerda, golSuperior, raioTrave
        );

        resolverColisaoComCirculoFixo(
                objeto, esquerda, golInferior, raioTrave
        );

        // Traves do gol direito.
        resolverColisaoComCirculoFixo(
                objeto, direita, golSuperior, raioTrave
        );

        resolverColisaoComCirculoFixo(
                objeto, direita, golInferior, raioTrave
        );
    }

    // Paredes da rede dos dois gols
    public void resolverColisoesComRedes(ObjetoFisico objeto, Fase fase) {

        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();

        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();

        double profundidade = fase.getProfundidadeGol();

        double fundoEsquerdo = esquerda - profundidade;
        double fundoDireito = direita + profundidade;

        // Rede esquerda, lateral de cima, lateral de baixo e fundo.
        resolverColisaoComSegmento(objeto, fundoEsquerdo, golSuperior, esquerda, golSuperior);
        resolverColisaoComSegmento(objeto, fundoEsquerdo, golInferior, esquerda, golInferior);
        resolverColisaoComSegmento(objeto, fundoEsquerdo, golSuperior, fundoEsquerdo, golInferior);

        // Rede direita, lateral de cima, lateral de baixo e fundo.
        resolverColisaoComSegmento(objeto, direita, golSuperior, fundoDireito, golSuperior);
        resolverColisaoComSegmento(objeto, direita, golInferior, fundoDireito, golInferior);
        resolverColisaoComSegmento(objeto, fundoDireito, golSuperior, fundoDireito, golInferior);
    }

    // Colisão entre um objeto móvel e uma parede.
    private void resolverColisaoComSegmento(
            ObjetoFisico objeto,
            double x1, double y1,
            double x2, double y2) {

        double paredeX = x2 - x1;
        double paredeY = y2 - y1;

        // Ponto da parede mais próximo do centro do objeto.
        double posicao = (
                (objeto.getX() - x1) * paredeX
                        + (objeto.getY() - y1) * paredeY
        ) / (paredeX * paredeX + paredeY * paredeY);

        posicao = Math.max(0, Math.min(1, posicao));

        double diferencaX = objeto.getX() - (x1 + posicao * paredeX);
        double diferencaY = objeto.getY() - (y1 + posicao * paredeY);

        double distancia = Math.sqrt(
                diferencaX * diferencaX + diferencaY * diferencaY
        );

        if (distancia >= objeto.getRaio()) {
            return;
        }

        double normalX;
        double normalY;

        if (distancia == 0) {
            // Centro exatamente sobre a parede: sai pela perpendicular.
            double comprimento = Math.sqrt(paredeX * paredeX + paredeY * paredeY);
            normalX = -paredeY / comprimento;
            normalY = paredeX / comprimento;
        } else {
            normalX = diferencaX / distancia;
            normalY = diferencaY / distancia;
        }

        // Afasta o objeto da parede.
        double sobreposicao = objeto.getRaio() - distancia;

        objeto.setX(objeto.getX() + normalX * sobreposicao);
        objeto.setY(objeto.getY() + normalY * sobreposicao);

        // Anula só a velocidade que empurra contra a parede (o jogador desliza).
        double velocidadeNormal =
                objeto.getVelocidadeX() * normalX
                        + objeto.getVelocidadeY() * normalY;

        if (velocidadeNormal < 0) {
            objeto.setVelocidadeX(
                    objeto.getVelocidadeX() - velocidadeNormal * normalX
            );

            objeto.setVelocidadeY(
                    objeto.getVelocidadeY() - velocidadeNormal * normalY
            );
        }
    }

    // Colisão entre um objeto móvel e uma trave fixa.
    private void resolverColisaoComCirculoFixo(
            ObjetoFisico objeto,
            double centroX,
            double centroY,
            double raioTrave) {

        double diferencaX = objeto.getX() - centroX;
        double diferencaY = objeto.getY() - centroY;

        double distancia = Math.sqrt(
                diferencaX * diferencaX + diferencaY * diferencaY
        );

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

        // Afasta o objeto da trave.
        double sobreposicao = distanciaMinima - distancia;

        objeto.setX(objeto.getX() + normalX * sobreposicao);
        objeto.setY(objeto.getY() + normalY * sobreposicao);

        // Calcula a reação do impacto.
        double velocidadeNormal =
                objeto.getVelocidadeX() * normalX
                        + objeto.getVelocidadeY() * normalY;

        if (velocidadeNormal < 0) {

            double impulso =
                    (1 + RESTITUICAO) * velocidadeNormal;

            objeto.setVelocidadeX(
                    objeto.getVelocidadeX() - impulso * normalX
            );

            objeto.setVelocidadeY(
                    objeto.getVelocidadeY() - impulso * normalY
            );
        }
    }

    // Colisão com a parede vertical no fundo do gol.
    private void resolverColisaoComParedeVertical(
            ObjetoFisico objeto,
            double paredeX,
            double golSuperior,
            double golInferior,
            boolean paredeEsquerda) {

        double raio = objeto.getRaio();

        // Verifica se o objeto está na região vertical do gol.
        if (objeto.getY() + raio <= golSuperior
                || objeto.getY() - raio >= golInferior) {
            return;
        }

        if (paredeEsquerda) {

            if (objeto.getX() - raio < paredeX) {

                objeto.setX(paredeX + raio);

                if (objeto.getVelocidadeX() < 0) {
                    objeto.setVelocidadeX(
                            -objeto.getVelocidadeX() * RESTITUICAO
                    );
                }
            }

        } else {

            if (objeto.getX() + raio > paredeX) {

                objeto.setX(paredeX - raio);

                if (objeto.getVelocidadeX() > 0) {
                    objeto.setVelocidadeX(
                            -objeto.getVelocidadeX() * RESTITUICAO
                    );
                }
            }
        }
    }
}