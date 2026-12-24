# Aula 15: composição ou herança?

`MovimentoTest`, `PecasTest` e `ComposicaoTest` conferem as classes da aula (em `student-engine/aula15/`, prontas, como aparecem no capítulo): a `Direcao`, que desliza ou salta; o `Movimento`, uma lista de direções que não muda, com `RETAS`, `DIAGONAIS`, `EM_L`, `mais` e `umPasso`; a `Peca`, que guarda um movimento e delega o `alcanca` a ele; e o `torresSemMover` do `Tabuleiro`. As outras classes são as da aula 14.

- **normal:** as casas de cada movimento e de cada peça a partir de d4; a soma de dois movimentos; cada peça comparada com a da aula 14, nas 64 casas e nas duas cores; as duas torres paradas de cada lado, sem a dama;
- **limite:** os cantos; o movimento que não muda depois de somado; o peão na saída e na última fileira; a peça nova que só escreve o construtor; a torre que saiu e voltou;
- **inválido:** o movimento sem direção; a direção (0, 0), que nunca sairia do lugar; a peça sem movimento; o tabuleiro sem torres.

Quatro experimentos para fazer:

- faça a `Dama` estender a `Torre`: 4 testes falham, e a dama entra na lista das torres;
- no `mais`, acrescente as direções na própria lista, sem criar outra: 6 testes falham, e as torres passam a andar na diagonal;
- no `Movimento`, guarde a lista recebida sem o `List.copyOf`: só 1 teste falha;
- no `Rei`, tire o `umPasso()`: 2 testes falham.

O `DamaTest`, que estava aqui, foi para a aula 19: ele monta as posições pelo FEN e passa pelo motor do aluno.

Rode com `bash tests/confere-aulas.sh 15` ou `mvn test -Dtest='aula15.*Test'`.
