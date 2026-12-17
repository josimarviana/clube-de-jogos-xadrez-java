# Aula 7: toString, equals, hashCode e os records

`PosicaoTest`, `LanceTest` e `IgualdadeTest` conferem as classes da aula (em `student-engine/aula07/`, prontas, como aparecem no capítulo): a `Posicao` e o `Lance` como records, a `Peca` com `toString` e sem `equals`, e o `Tabuleiro` com `mover(Lance)` e `toString`. O `RecordsTest` confere os mesmos records no contrato (`contracts/contrato/`), onde o `Lance` também leva a promoção.

- **normal:** `Posicao.de("e4")` e `new Posicao(4, 4)` são dois objetos, mas iguais, com o mesmo `hashCode` e o `toString` `e4`; num `HashSet`, a e4 entra uma vez só e é achada; `Lance.de("e2e4")`, `Lance.de("e2-e4")` e `new Lance(...)` são o mesmo lance; depois de `e2e4`, o peão diz que está em e4 e a `Posicao` dele é igual a `Posicao.de("e4")`; a Posicao e o Lance são records, a Peca e o Tabuleiro não;
- **limite:** os cantos a8 e h1; as 64 casas dão 64 posições diferentes; `a1h8` e `h8a1` são lances diferentes; duas peças com tudo igual são peças diferentes, e a peça que andou continua o mesmo objeto;
- **inválido:** e4 não é igual a e5, a d4, a `null` nem à `String` `"e4"`; casas fora do tabuleiro; os lances `e2e2` (com a mensagem `a peça não sai do lugar: e2e2`), `e9e4`, `e2e` e `null`; o lance recusado pelo tabuleiro não muda nada.

Três experimentos para fazer:

- troque o record `Posicao` por uma classe com os mesmos métodos (`de`, `linha()`, `coluna()` e o `toString`), mas sem `equals` e sem `hashCode`: 9 dos 14 testes deixam de passar, e um deles diz `expected: aula07.Posicao@...<e4> but was: aula07.Posicao@...<e4>` (o JUnit mostra o endereço porque os dois `toString` são iguais);
- nessa classe, escreva só o `equals`, sem o `hashCode`: 5 testes falham, e o `HashSet` fica com duas e4 (`expected: <1> but was: <2>`);
- no `Lance`, troque `origem.equals(destino)` por `origem == destino`: o `e2e2` passa a ser aceito, e 2 testes falham.

Rode com `bash tests/confere-aulas.sh 7` ou `mvn test -Dtest='aula07.*Test'`.
