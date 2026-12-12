package haxHax.loja;

// Poderes que o jogador compra na loja e usa durante a partida
public enum Poder {
    CHUTE_CERTEIRO("Chute Certeiro", 0, "Chuta direto ao gol e deixa o adversário mais lento."),
    CAMERA_LENTA("Câmera Lenta", 0, "Desacelera a bola e o adversário por alguns segundos."),
    BARREIRA_DEFENSIVA("Barreira Defensiva", 0, "Cria uma parede temporária diante do seu gol.");

    private final String nome;
    private final int preco;
    private final String descricao;

    Poder(String nome, int preco, String descricao) {
        this.nome = nome;
        this.preco = preco;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public int getPreco() {
        return preco;
    }

    public String getDescricao() {
        return descricao;
    }
}
