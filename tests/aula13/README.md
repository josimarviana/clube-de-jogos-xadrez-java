# Aula 13: a Peca abstrata e o método modelo

`AbstrataTest`, `FabricaTest` e `NotacaoTest` conferem as classes da aula (em `student-engine/aula13/`, prontas, como aparecem no capítulo): a `Peca` fica abstrata, com o `alcanca` abstrato e o construtor `protected`; a fábrica `nova`, que estava no `Tabuleiro`, vai para a `Peca` como método `static`; o `casasAlcancadas` e o novo `notacao` são métodos modelo `final`; o `capturaEm` e o `prefixo` são ganchos, e só o `Peao` os sobrescreve; a `Partida` guarda a súmula na notação algébrica. As outras classes são as da aula 12.

- **normal:** a `Peca` e o `alcanca` abstratos, as seis subclasses concretas; a fábrica criando as seis classes; o final da Elisa (`Re1`, `Td4`, `re8`) montado pela fábrica, com a torre que anda; cada peça se anotando (`Re2`, `Dh5`, `Ta4`, `Bxf7`, `Cf3`, `e4`); a súmula da abertura (`1. e4 e5 2. Cf3 Cc6 3. Bc4 Cf6`) e a da Escandinava, com capturas;
- **limite:** os métodos modelo `final` e os ganchos não; a fábrica no canto e com as pretas; a posição inicial montada pela fábrica; o peão que captura com a coluna de onde sai (`exd5`, `dxe4`); a súmula vazia e a de um lance;
- **inválido:** só o `Peao` sobrescreve os ganchos, e o `Tabuleiro` não tem mais a fábrica; a peça sem tipo, sem cor ou fora do tabuleiro; o lance recusado, que não entra na súmula.

O que o compilador recusa não chega a virar teste: `new Peca(...)` (`Peca is abstract; cannot be instantiated`), uma subclasse sem `alcanca` (`... is not abstract and does not override abstract method alcanca(Posicao) in Peca`) e uma subclasse que sobrescreve um método `final` (`overridden method is final`).

Quatro experimentos para fazer:

- tire o `prefixo` do `Peao`: 3 testes falham; o peão herda o gancho da `Peca`, que devolve a letra do tipo, vazia no peão, e a captura sai `xd5`, sem a coluna;
- no `notacao` da `Peca`, troque `captura ? "x" : ""` por `""`: 3 testes falham (`Bf7` no lugar de `Bxf7`);
- na `Partida`, peça a jogada à peça depois do `mover`, e não antes: só 1 teste falha, o da Escandinava, porque o peão que captura em d5 já está em d5 e se anota `dxd5`;
- devolva à `Peca` um `alcanca` com corpo (`return false;`), sem `abstract`, e apague o `alcanca` da `Torre`: tudo compila, e 4 testes falham (a torre da Elisa fica parada); com a `Peca` abstrata, a mesma `Torre` não compila.

Rode com `bash tests/confere-aulas.sh 13` ou `mvn test -Dtest='aula13.*Test'`.
