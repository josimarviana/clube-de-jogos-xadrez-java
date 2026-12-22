# Aula 11: herança

`PecasTest`, `TabuleiroTest` e `HerancaTest` conferem as classes da aula (em `student-engine/aula11/`, prontas, como aparecem no capítulo): `Torre`, `Bispo` e `Cavalo` estendem a `Peca`, cada uma com o seu `alcanca`, e o `Tabuleiro` cria as três e pergunta a elas se andam assim. As outras classes são as da aula 10.

- **normal:** quantas casas cada peça alcança do centro (torre 14, bispo 13, cavalo 8); o que a subclasse herda da `Peca` (tipo, cor, casa, símbolo, `toString`); a posição inicial com as subclasses; cada peça andando do seu jeito; a lista de capturadas da `Partida` guardando cavalos;
- **limite:** os cantos (o cavalo em a1 só tem b3 e c2); a própria casa não conta; a torre que lembra que se mexeu, e o lance recusado que não conta;
- **inválido:** a torre na diagonal, o bispo em linha reta, o cavalo três casas em linha reta, o `b1h8` da Carla; a subclasse que não escapa da invariante da `Peca` (cor nula, casa fora do tabuleiro).

O `HerancaTest` confere por reflexão que as três estendem `Peca`, que não copiam os atributos dela (a torre só acrescenta o `moveu`), que o `protected` ficou só nas contas `linhasAte` e `colunasAte`, e que a `Torre` sobrescreve o `irPara`.

Três experimentos para fazer:

- no `irPara` da `Torre`, apague a linha `super.irPara(destino);`: o `limite_aTorreLembraQueSeMexeu` falha, porque a torre anda no tabuleiro e continua achando que está em a1;
- escreva o `alcanca` do `Cavalo` como `dl + dc == 3`: três testes falham (o cavalo passa a alcançar 12 casas do centro, quatro do canto a1, e o d4d7 é aceito);
- tire o `extends Peca` do `Cavalo` e copie para ele os atributos da `Peca`: a `Peca`, o `Tabuleiro` e os testes deixam de compilar (`incompatible types: Cavalo cannot be converted to Peca`).

O `MovimentosTest`, que estava aqui, foi para a aula 12 e depois para a aula 19: ele monta as posições pelo FEN e passa pelo motor do aluno (`lancesLegais`).

Rode com `bash tests/confere-aulas.sh 11` ou `mvn test -Dtest='aula11.*Test'`.
