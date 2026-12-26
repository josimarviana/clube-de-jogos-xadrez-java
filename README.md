# Clube de Jogos: xadrez em Java

Repositório do livro **Programação Orientada a Objetos em Java**, da série Clube de Jogos do Córrego Rico, de Josimar Viana Silva. O livro e as aulas estão em <https://cursos.corregorico.com.br>.

Você não recebe o jogo pronto. Recebe as regras, o contrato e os testes de cada aula, e constrói o motor de xadrez com as suas classes.

## O que tem aqui

| Pasta | O que é |
|---|---|
| `contracts/contrato/` | o contrato: `Motor`, `FabricaDeMotor`, `Jogador`, `Lance`, `Posicao` e os enums. Não mude estes arquivos. |
| `student-engine/aluno/` | o seu código: `MotorDoAluno` e as outras classes, com a aula em que cada método é escrito |
| `student-engine/aula01/` | o `TabuleiroTexto` da aula 1, pronto |
| `student-engine/aula02/` | os dois `Tabuleiro` da aula 2 (xadrez e damas), em pacotes, prontos |
| `student-engine/aula03/` | a `Peca` da aula 3, pronta |
| `student-engine/aula04/` | a `Peca` com `copia()` e a `Copia` da aula 4, prontas |
| `student-engine/aula05/` | a `Peca` com construtores e a `Posicao` válida da aula 5, prontas |
| `student-engine/aula06/` | a `Posicao` imutável, a `Peca` encapsulada e o `Tabuleiro` com interface pública da aula 6, prontos |
| `student-engine/aula07/` | a `Posicao` e o `Lance` como records, a `Peca` e o `Tabuleiro` com `toString` da aula 7, prontos |
| `student-engine/aula08/` | os enums `Cor` e `TipoPeca`, as constantes e a `Notacao` da aula 8, prontos |
| `student-engine/aula09/` | o `Socio` e a `Partida` com o tabuleiro por composição da aula 9, prontos |
| `student-engine/aula10/` | a `Partida` com o histórico e as capturadas em listas da aula 10, pronta |
| `student-engine/aula11/` | a `Peca` como superclasse e as subclasses `Torre`, `Bispo` e `Cavalo` da aula 11, prontas |
| `student-engine/aula12/` | a `Peca` com o `alcanca` que as seis subclasses sobrescrevem e o `Tabuleiro` sem a escada de `instanceof`, da aula 12, prontos |
| `student-engine/aula13/` | a `Peca` abstrata, com a fábrica `Peca.nova` e os métodos modelo `casasAlcancadas` e `notacao`, e a `Partida` com a súmula, da aula 13, prontas |
| `student-engine/aula14/` | a interface `Jogador`, com a `Pessoa`, o `JogadorQueSorteia` e o `JogadorGuloso`, a `Mesa` que joga com qualquer um deles, o `Lance` comparável e o `PorCaptura`, da aula 14, prontos |
| `student-engine/aula15/` | a `Direcao` e o `Movimento`, que cada `Peca` guarda e consulta, e o `Tabuleiro` com a lista das torres que ainda não se mexeram, da aula 15, prontos |
| `student-engine/aula16/` | o `Tabuleiro` e a `Partida` que recusam com exceção e dizem o motivo, a `Mesa` com o `finally` e o `Fichario`, que lê a súmula de um arquivo, da aula 16, prontos |
| `student-engine/aula17/` | a `LanceIlegalException` e a `SumulaInvalidaException`, a `Pessoa` que separa digitação de lance ilegal e o `Fichario` que grava a partida com `try` com recursos, da aula 17, prontos |
| `student-engine/aula18/` | o roque, no `Rei`, no `Tabuleiro` e na `Partida`, da aula 18, pronto. Nesta aula, quem escreve os testes é você; compare depois com `tests/aula18/` |
| `student-engine/aula19/` | a `Fen`, que lê e escreve uma posição em texto, a `Partida` que começa de uma posição dada, o xeque e o xeque-mate, da aula 19, prontos |
| `student-engine/aula20/` | o conjunto das casas atacadas no `Tabuleiro`, o rei que não fica em xeque, o roque completo e a `Partida` que conta as posições num mapa e sabe quando empata, da aula 20, prontos |
| `student-engine/aula21/` | a `Pilha<T>`, os `Extremos` com o método genérico, a `Partida` que desfaz e refaz lances e responde com `Optional`, da aula 21, prontos |
| `student-engine/aula22/` | a `Peca` com a ordem por valor, o `Tabuleiro` e a `Partida` com streams, as capturadas em ordem, as capturas possíveis, o placar e o `JogadorGuloso` sem o `PorCaptura`, da aula 22, prontos |
| `student-engine/aula23/` | a `Partida` dividida por motivo de mudança, com a `Sumula`, as `Repeticoes` e o `Telao`, e as regras de empate (`RegraDeEmpate`) nas listas do `Regulamento`, da aula 23, prontas |
| `student-engine/aula24/` | o `Jogo` e o `JogadorQuePensa` (minimax), os `DadosDoEmpate`, a `Tela` com a `TelaDoCelular` e a `Mesa` que recebe tudo pelo construtor, da aula 24, prontos |
| `student-engine/aula25/` | o `Torneio` todos contra todos, com a `Rodada`, o `Confronto` e a `Classificacao`, da aula 25, prontos; usam o `Socio` e a `Partida` da aula 24 |
| `student-engine/aula26/` | o xadrez completo: as classes da aula 24 com promoção e en passant, mais a `Algebrica`, que escreve e lê a notação inteira, prontos |
| `projeto/` | os modelos do projeto final: pedido de revisão e registro de decisão, com um exemplo |
| `tests/aulaNN/` | os testes JUnit 5 de cada aula |
| `examples/posicoes/` | posições em FEN |
| `gui/` | o tabuleiro em JavaFX, que joga com o **seu** motor: `mvn -f gui/pom.xml javafx:run` (veja `gui/README.md`) |
| `ai/` | a IA do autor, que ainda vai chegar |

## Como rodar os testes

Você precisa do JDK 21 e do Maven.

```bash
mvn test                              # todas as aulas
mvn test -Dtest='aula12.*Test'        # só uma aula
bash tests/confere-aulas.sh           # as aulas listadas em aulas-feitas.txt
mvn -f gui/pom.xml test               # os testes da tela, sem abrir janela
```

Os testes acham o seu motor pela `FabricaDeMotor`: o arquivo `student-engine/META-INF/services/contrato.FabricaDeMotor` diz qual classe usar.

Algumas aulas (1, 2, 4, 6, 7, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25 e 26) testam as classes que a própria aula desenha. Os testes delas chegam junto com a aula. Em `tests/aula24/` estão também os 50 testes do seu `MotorDoAluno` e das outras classes de `student-engine/aluno/`; em `tests/aula25/`, os 3 do seu `Pareamento`; em `tests/aula26/`, os 2 do `ProjetoFinalTest`, com o seu motor.

## A CI

A cada push, o GitHub compila tudo e roda os testes de todas as aulas. Ela só fica vermelha se algo não compilar, ou se falhar uma aula que você marcou em `aulas-feitas.txt`.

## Licença

O código é MIT (veja `LICENSE`). Textos e imagens são CC BY 4.0, salvo o que estiver em `CREDITOS.md`.
