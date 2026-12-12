package haxHax.partida;

import haxHax.fisica.LadoGol;

public class Placar {
    public static final int GOLS_PARA_VENCER = 3;

    private int golsJogador;
    private int golsAdversario;

    public Placar() {
        this.golsJogador = 0;
        this.golsAdversario = 0;
    }

    public void registrarGol(LadoGol ladoGol) {
        if (ladoGol == null) {
            throw new IllegalArgumentException(
                    "O lado do gol não pode ser nulo."
            );
        }

        switch (ladoGol) {
            case ESQUERDO:
                golsAdversario++;
                break;

            case DIREITO:
                golsJogador++;
                break;
        }
    }

    public boolean atingiuLimiteDeGols() {
        return golsJogador >= GOLS_PARA_VENCER || golsAdversario >= GOLS_PARA_VENCER;
    }

    public int getGolsJogador() {
        return golsJogador;
    }

    public int getGolsAdversario() {
        return golsAdversario;
    }

    public ResultadoPartida obterResultado() {
        if (golsJogador > golsAdversario) {
            return ResultadoPartida.VITORIA;
        }

        if (golsJogador < golsAdversario) {
            return ResultadoPartida.DERROTA;
        }

        return ResultadoPartida.EMPATE;
    }

    public void reiniciar() {
        golsJogador = 0;
        golsAdversario = 0;
    }
}