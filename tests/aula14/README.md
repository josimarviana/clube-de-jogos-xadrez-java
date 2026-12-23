# Aula 14: a interface Jogador e a ordem dos lances

`JogadorTest`, `OrdemTest` e `MesaTest` conferem as classes da aula (em `student-engine/aula14/`, prontas, como aparecem no capítulo): a interface `Jogador`, assinada pela `Pessoa`, pelo `JogadorQueSorteia` e pelo `JogadorGuloso`; a `Mesa`, que pede os lances a dois jogadores sem saber quem são; o `Lance` com `Comparable`; o `PorCaptura`, um `Comparator`; e os métodos novos da `Partida`, `lancesValidos` e `copiar`. As outras classes são as da aula 13.

- **normal:** a interface e as três classes que a assinam, sem superclasse em comum; o sorteio válido e repetível; o guloso que toma a dama; a ordem natural e a ordem por captura; os vinte lances da abertura; duas pessoas, uma pessoa contra um programa e dois programas;
- **limite:** sem captura, o primeiro lance da ordem natural; o nome padrão e os nomes escritos; o `compareTo` zero para lances iguais; o empate com `thenComparing`; zero lances e duas chamadas do `jogar`;
- **inválido:** a pessoa que digita um lance que não vale; o jogador trapaceiro, que joga na cópia; o lance inválido ou nulo; a mesa sem jogador ou com dois nomes iguais.

Quatro experimentos para fazer:

- na `Mesa`, entregue `partida` no lugar de `partida.copiar()`: só 1 teste falha, o do trapaceiro;
- no `PorCaptura`, troque a ordem para `valor(a), valor(b)`: 3 testes falham, e o guloso passa a fugir das capturas;
- na `Partida`, tire o `Collections.sort(validos)`: 3 testes falham;
- na `Pessoa`, apague o `getNome`: tudo compila, por causa do `default`, e 3 testes falham (a súmula diz `Pessoa`).

O teste do `JogadorQueSorteia` do pacote `aluno`, que usa o `Motor` do contrato, está em `tests/aula19`.

Rode com `bash tests/confere-aulas.sh 14` ou `mvn test -Dtest='aula14.*Test'`.
