# HaxHax

> Jogo de futebol 2D desenvolvido em **Java puro (Swing/AWT)**, inspirado em *HaxBall*, projetado sob os princípios de **Programação Orientada a Objetos (POO)**, arquitetura modular e motor de física customizado.

---

## Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Arquitetura e Padrões de Projeto](#-arquitetura-e-padrões-de-projeto)
- [Estrutura de Diretórios](#-estrutura-de-diretórios)
- [Controles e Jogabilidade](#-controles-e-jogabilidade)
- [Pré-requisitos e Instalação](#-pré-requisitos-e-instalação)
- [Como Executar](#-como-executar)
- [Gerando o Executável (.jar)](#-gerando-o-executável-jar)
- [Roadmap e Melhorias Futuras](#-roadmap-e-melhorias-futuras)

---

## Sobre o Projeto

O **HaxHax** é uma aplicação desktop 2D construída sem dependências de game engines externas, utilizando exclusivamente as bibliotecas nativas do ecossistema Java (`java.awt`, `javax.swing` e `javax.imageio`).

O foco central do desenvolvimento vai além da jogabilidade: o código foi estruturado para demonstrar **baixo acoplamento**, **alta coesão**, **encapsulamento de estado** e **extensibilidade**, separando claramente as camadas de domínio, interface gráfica, física, controle de entrada e gerenciamento de recursos.

---

## Funcionalidades Principais

* **Modo Torneio (Progressão de Fases):**
  * **Semifinal:** Partida classificatória contra o adversário controlado por Inteligência Artificial.
  * **Final:** Desbloqueada automaticamente após vencer a Semifinal, apresentando maior desafio tático.
* **Regras Dinâmicas de Partida:**
  * Condição de vitória dupla: vence quem atingir **3 gols primeiro** ou quem tiver a vantagem no placar ao término do **cronômetro oficial**.
  * Reinício automático de posicionamento após cada gol e detecção precisa de cruzamento da linha de fundo dentro das traves.
* **Motor de Física 2D Customizado:**
  * Resolução de colisões elásticas entre corpos circulares (`Jogador` × `Bola`, `Jogador` × `Adversário`).
  * Detecção e resposta de colisão contra segmentos de reta e limites do campo (paredes laterais, fundo e redes/traves).
  * Atrito, amortecimento de velocidade e aplicação de impulso direcional no chute.
* **Loja e Customização de Skins:**
  * Sistema de economia interna baseado em moedas acumuladas por vitórias.
  * Catálogo de skins temáticas de clubes brasileiros (*Flamengo, Palmeiras, Fluminense, Santos e Corinthians*) para personalização visual da bola em tempo real.
* **Interface e Experiência do Usuário:**
  * Navegação fluida entre telas via teclado, menu de pausa (`ESC`), placar dinâmico, cronômetro regressivo e tela de resultados com recompensas.

---

## Arquitetura e Padrões de Projeto

O projeto foi organizado sob o pacote raiz `haxHax`, aplicando boas práticas e padrões clássicos de engenharia de software:

| Padrão / Princípio | Aplicação no Projeto |
| :--- | :--- |
| **State Pattern** | Implementado pela hierarquia `EstadoJogo` (`EstadoMenu`, `EstadoModos`, `EstadoPartida`, `EstadoLoja`, `EstadoPausado`, `EstadoResultado`). Cada tela encapsula sua própria lógica de atualização (`atualizar()`), renderização (`renderizar()`) e tratamento de eventos de teclado, eliminando condicionais gigantescas no loop principal. |
| **Separação de Responsabilidades (SRP)** | `PerfilJogador` isola os dados de domínio do jogador (saldo de moedas, desbloqueio da final e inventário de skins) da classe controladora da janela (`JogoHaxHax`). |
| **Strategy / Polimorfismo de Fases** | A abstração `Fase` (`Semifinal`, `Final`) permite configurar parâmetros específicos de cada etapa do torneio sem alterar o motor da `Partida`. |
| **Utilitário Centralizado de Assets** | `RecursosVisuais` encapsula o carregamento seguro de imagens via `getResourceAsStream`, garantindo compatibilidade tanto na execução via IDE quanto empacotado dentro de um arquivo `.jar`. |
| **Desacoplamento de Input** | `ControleJogador` traduz eventos brutos de hardware (`KeyListener`) em intenções de movimento e chute com prevenção de travamento de teclas (*input sticking*). |

---

## Estrutura de Diretórios

```text
ProjetoHaxHax-main/
├── src/
│   └── main/
│       ├── java/
│       │   ├── Main.java                     # Ponto de entrada da aplicação (main)
│       │   └── haxHax/
│       │       ├── JogoHaxHax.java           # Game loop principal, JFrame/JPanel e gerenciador de estados
│       │       ├── controle/                 # Captura e tratamento de entradas do teclado
│       │       ├── entidade/                 # Entidades físicas do jogo (Jogador, Adversario, Bola)
│       │       ├── estado/                   # Telas e estados da máquina de estados (Menu, Partida, Loja, Pausa)
│       │       ├── fase/                     # Configuração e regras das fases (Semifinal, Final)
│       │       ├── fisica/                   # Motor de colisão circular, vetores, limites e detecção de gol
│       │       ├── loja/                     # Lógica de exibição, compra e seleção de itens
│       │       ├── modelo/                   # Modelos de domínio (PerfilJogador, Skin)
│       │       ├── partida/                  # Regras da partida, Placar, Cronometro e ResultadoPartida
│       │       └── util/                     # Carregamento de recursos gráficos (RecursosVisuais)
│       └── resources/
│           └── imagens/                      # Sprites das bolas/skins e ícone de moeda (.png)
├── .gitignore
└── README.md
