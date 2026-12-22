# Aula 12: polimorfismo

`PolimorfismoTest`, `TabuleiroTest` e `SobrescritaTest` conferem as classes da aula (em `student-engine/aula12/`, prontas, como aparecem no capítulo): a `Peca` ganha o `alcanca` (que devolve `false`), o `capturaEm` (que chama o `alcanca`) e o `casasAlcancadas`; as seis subclasses sobrescrevem o `alcanca` com `@Override`, e o `Peao` também o `capturaEm`; o `Tabuleiro` pergunta a qualquer peça, sem a escada de `instanceof`, confere o caminho livre e lista os `movimentosValidos`. As outras classes são as da aula 11.

- **normal:** seis classes em d4 e a mesma chamada, com seis respostas (torre 14, bispo 13, cavalo 8, rei 8, dama 27, peão 1); o peão andando para a frente do seu lado; os 20 lances da abertura; a fábrica criando as seis classes;
- **limite:** os cantos (o rei em a1 só tem a2, b2 e b1; a dama em h8, 21 casas); o peão que captura na diagonal, e o cavalo que captura onde anda; as peças presas da posição inicial e o peão trancado pela peça da frente;
- **inválido:** a `Peca` sem subclasse, que não anda; o peão preto que não sobe nem anda de lado; o `e2e5` e o `e2d3` da Carla; a torre que não captura a própria cor nem pula peças.

O `SobrescritaTest` confere por reflexão que as seis estendem `Peca` e declaram um `alcanca(Posicao)` público, que nenhuma sobrecarrega o `alcanca` ou o `capturaEm` com outros parâmetros, que só o `Peao` declara o `capturaEm`, e que o `Tabuleiro` não tem mais o `anda`. A reflexão não vê o `@Override`: ele só existe para o compilador.

Quatro experimentos para fazer:

- troque o `alcanca(Posicao destino)` do `Peao` por `alcanca(String casa)` e tire o `@Override`: 8 testes falham, porque o `Tabuleiro` passa a chamar o `alcanca` da `Peca` e nenhum peão anda; devolva o `@Override`, e o compilador recusa (`method does not override or implement a method from a supertype`);
- no `permite` do `Tabuleiro`, troque `capturaEm` por `alcanca`: 2 testes falham (o peão captura à frente e não na diagonal);
- troque o `return caminhoLivre(...)` por `return true`: 4 testes falham (a torre de a1 atravessa o peão de a2);
- volte a escada de `instanceof` da aula 11, com o rei e a dama mas sem o peão: 4 testes falham, e o peão aceita `e2e5`.

O `MovimentosTest` e o `MovimentosValidosTest`, que estavam aqui, foram para a aula 19: eles montam as posições pelo FEN e passam pelo motor do aluno (`lancesLegais`).

Rode com `bash tests/confere-aulas.sh 12` ou `mvn test -Dtest='aula12.*Test'`.
