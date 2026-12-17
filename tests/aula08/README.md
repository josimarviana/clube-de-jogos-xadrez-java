# Aula 8: static, final e enum

`CorTest`, `TipoPecaTest` e `TabuleiroTest` conferem as classes da aula (em `student-engine/aula08/`, prontas, como aparecem no capítulo): a `Cor` e o `TipoPeca` como enums, a classe utilitária `Notacao`, a `Peca` com tipo e cor, e o `Tabuleiro` com a constante `TAMANHO` e o `material`. O `EnumsTest` confere os mesmos enums no contrato (`contracts/contrato/`).

- **normal:** as duas cores se alternam com `adversaria()`; `toString` "brancas" e `name()` "BRANCAS"; a letra, o nome, o valor, o símbolo e o `comoAnda()` de cada tipo; na posição inicial, 16 peças e 39 de material de cada lado, e a captura em d5 tira 1 do material das pretas; `TAMANHO` é `public static final`, e a `Notacao` é `final`, com construtor privado e só métodos `static`;
- **limite:** `Cor.de` aceita "Brancas" e " PRETAS "; duas trocas de vez voltam ao começo; o peão não tem letra, mas tem símbolo P/p; o rei vale 0; no final da Elisa, a dama do Fábio conta entre as brancas e sai com D maiúsculo, e o rei preto não é capturado; a casa (7, 7) é h1;
- **inválido:** `Cor.de("roxas")`, `null` e o texto vazio; `Cor.valueOf("brancas")`, em minúsculas; `TipoPeca.daLetra` com "X", "" e "d"; `TipoPeca.valueOf("PRINCESA")`; peça sem tipo ou sem cor; casa fora do tabuleiro; peça da mesma cor no destino.

Três experimentos para fazer:

- no `Tabuleiro`, troque `alvo.getTipo() == TipoPeca.REI` por `alvo.getTipo().equals("Rei")`: compila (o `equals` recebe `Object`), e o rei volta a ser capturado;
- no `TipoPeca`, acrescente a constante `PRINCESA("P", "Princesa", 4)`: o `switch` do `comoAnda()` deixa de compilar, com `the switch expression does not cover all possible input values`;
- na `Notacao`, tire o `private` do construtor: o teste das constantes falha.

Rode com `bash tests/confere-aulas.sh 8` ou `mvn test -Dtest='aula08.*Test'`.
