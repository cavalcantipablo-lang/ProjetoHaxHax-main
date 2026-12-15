# HAXHAX

> Jogo de futebol 2D desenvolvido em **Java puro (Swing/AWT)**, inspirado em *HaxBall*, projetado sob os princípios de **Programação Orientada a Objetos**, arquitetura modular e motor de física customizado.

---

## Capturas de Tela

![1imagemMenuPrincipal.png](imagensREADME/1imagemMenuPrincipal.png)
![2imagemModos.png](imagensREADME/2imagemModos.png)
![3imagemLoja.png](imagensREADME/3imagemLoja.png)
![4imagemPartida.png](imagensREADME/4imagemPartida.png)
![5imagemPausado.png](imagensREADME/5imagemPausado.png)
![6imagemVitoria.png](imagensREADME/6imagemVitoria.png)
![7imagemDerrota.png](imagensREADME/7imagemDerrota.png)

---

# Integrantes

* Pablo Vinícius
* Aleckson Muniz
* João Pedro

---

## Sobre o Projeto

O **HaxHax** é uma aplicação desktop 2D construída sem o uso de game engines externas, utilizando as bibliotecas nativas do ecossistema Java (`java.awt`, `javax.swing` e `javax.imageio`).

O código foi estruturado para demonstrar **baixo acoplamento**, **alta coesão**, **encapsulamento de estado** e **extensibilidade**, separando claramente as camadas de domínio, interface gráfica, física, controle de entrada, persistência de dados e gerenciamento de recursos.

---

## Funcionalidades Principais

- **Campanha:**
  - **Semifinal:** Partida classificatória contra um adversário controlado por Inteligência Artificial.
  - **Final:** Desbloqueada automaticamente após vencer a Semifinal, apresentando maior desafio.
- **Regras de Partida:**
  - Duas condições de vitória: quem atingir **3 gols primeiro** ou quem tiver a vantagem no placar ao término do **tempo**.
  - Reinício automático de posicionamento após um gol e detecção precisa de cruzamento da linha de fundo dentro das traves.
- **Motor de Física 2D Customizado:**
  - Resolução de colisões entre corpos 'círculos' (`Jogador` × `Bola`, `Jogador` × `Adversário`).
  - Detecção e resposta de colisão contra retas e limites do campo (paredes laterais, fundo e traves).
  - Atrito, amortecimento de velocidade e aplicação de direcional no chute.
- **Loja, Customização e Persistência:**
  - Sistema de economia baseado em moedas por vitórias (2 por semifinal e 5 por final).
  - Catálogo de skins temáticas de clubes brasileiros (*Flamengo, Palmeiras, Fluminense, Santos e Corinthians*) para personalização visual do jogador em tempo real.
  - - **Poderes Especiais (Consumíveis):** Habilidades de uso único ativadas pela tecla `F`, disponíveis na loja:
    - *Barreira Defensiva:* Cria temporariamente uma barreira à frente do gol para bloquear finalizações.
    - *Chute Certeiro:* Dispara a bola diretamente para o centro do gol adversário quando acionado dentro do alcance de chute.
  - Salvamento automático do progresso (saldo de moedas, desbloqueio da final e skins adquiridas/equipadas) no arquivo local `haxhax_save.properties`.
- **Interface e Experiência do Usuário:**
  - Navegação fluida via teclado, menu de pausa (`ESC`), placar dinâmico, cronômetro regressivo, indicador de poder equipado no canto superior esquerdo e tela de resultados com recompensas.

---

## Arquitetura e Padrões de Projeto

O projeto foi organizado sob o pacote raiz `haxHax`, aplicando boas práticas e padrões clássicos de engenharia de software:

| Padrão / Princípio | Aplicação no Projeto |
| :--- | :--- |
| **State Pattern** | Implementado pela hierarquia `EstadoJogo` (`EstadoMenu`, `EstadoModos`, `EstadoPartida`, `EstadoLoja`, `EstadoPausado`, `EstadoResultado`). Cada tela encapsula sua própria lógica de atualização (`atualizar()`), renderização (`renderizar()`) e tratamento de eventos de teclado, eliminando condicionais grandes demais no loop principal. |
| **Separação de Responsabilidades (SRP)** | `PerfilJogador` isola os dados do jogador (saldo de moedas, inventário de skins e poder equipado) da classe controladora da janela (`JogoHaxHax`). |
| **Persistência Desacoplada** | `PersistenciaPerfil` isola a leitura e a gravação dos dados de progresso em `haxhax_save.properties`, carregando o perfil salvo na inicialização ou criando um estado padrão na primeira execução. |
| **Strategy / Polimorfismo de Fases** | A abstração `Fase` (`FaseSemifinal`, `FaseFinal`) permite configurar parâmetros específicos de cada etapa do torneio sem alterar o motor da `Partida`. |
| **Utilitário Centralizado de Assets** | `RecursosVisuais` encapsula o carregamento seguro de imagens via `getResourceAsStream`, garantindo compatibilidade tanto na execução via IDE quanto empacotado dentro de um arquivo `.jar`. |
| **Desacoplamento de Input** | `ControleJogador` traduz eventos brutos de hardware (`KeyListener`) em movimento, chute (`Espaço`/`X`) e ativação de poder (`F`) com prevenção de travamento de teclas (*input sticking*). |

---

## Estrutura de Diretórios

```text
ProjetoHaxHax-main/
├── out/
│   └── artifacts/
│       └── HAXHAX/                           # Executável distribuível (HAXHAX.jar) e guia LEIA-ME.txt
├── src/
│   └── main/
│       ├── java/
│       │   ├── Main.java                     # Ponto de entrada da aplicação (main)
│       │   └── haxHax/
│       │       ├── JogoHaxHax.java           # Game loop principal, JFrame/JPanel e gerenciador de estados
│       │       ├── adversario/               # Inteligência Artificial do oponente (AdversarioIA)
│       │       ├── base/                     # Interfaces base de ciclo de vida (Atualizavel, Desenhavel)
│       │       ├── bola/                     # Entidade física e comportamento da bola (Bola)
│       │       ├── controle/                 # Captura e tratamento de entradas do teclado (ControleJogador)
│       │       ├── entidade/                 # Classe base para entidades físicas (ObjetoFisico)
│       │       ├── estado/                   # Telas e estados da máquina de estados (Menu, Modos, Partida, Loja, Pausa, Resultado)
│       │       ├── fase/                     # Configuração e regras das fases (Fase, FaseSemifinal, FaseFinal)
│       │       ├── fisica/                   # Motor de colisão circular, arena e detecção de gol
│       │       ├── jogador/                  # Entidades controláveis e oponente (Jogador, Adversario)
│       │       ├── loja/                     # Modelos e itens da loja (Skin, Poder)
│       │       ├── modelo/                   # Modelos de domínio (PerfilJogador)
│       │       ├── partida/                  # Regras da partida, Placar, Cronometro e ResultadoPartida
│       │       ├── persistencia/             # Leitura e gravação do progresso em arquivo (PersistenciaPerfil)
│       │       └── util/                     # Carregamento de recursos gráficos (RecursosVisuais)
│       └── resources/
│           └── imagens/                      # Sprites das skins e ícone de moeda (.png)
├── .gitignore
├── haxhax_save.properties                    # Arquivo de progresso salvo automaticamente
└── README.md
```
---

## Pré-requisitos e Instalação

- **Java Runtime Environment (JRE) ou Java Development Kit (JDK) 17 ou superior:** Necessário para executar o arquivo `.jar` compilado ou compilar o código-fonte.
