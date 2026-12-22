# Aula 10: listas

`PartidaTest`, `BuscaTest` e `ListasTest` conferem as classes da aula (em `student-engine/aula10/`, prontas, como aparecem no capítulo): a `Partida` da aula 9 com o histórico e as peças capturadas em listas que crescem. As outras classes são as da aula 9.

- **normal:** a partida nova, com as listas vazias; o histórico em ordem; as capturadas da Escandinava; as perdidas da partida da Ópera, da mais forte para a mais fraca; o lance achado pelo conteúdo e a peça achada pela identidade;
- **limite:** 400 lances, onde a partida da aula 9 parava no 300; o que a partida devolve não aceita `add` nem `clear` e não muda depois de um lance novo;
- **inválido:** lance fora da vez ou recusado pelo tabuleiro, que não entra em nenhuma lista; partida sem sócio ou com o mesmo sócio dos dois lados.

O `ListasTest` confere por reflexão que `lances` e `capturadas` são declarados como `List`, que não sobrou nenhum array nem o `MAX_LANCES`, e que `historico()`, `capturadas()` e `perdidas(Cor)` devolvem `List`.

Quatro experimentos para fazer:

- no `historico()`, devolva o próprio `lances`: o `limite_oQueAPartidaDevolveNaoMuda` falha;
- troque o `List.copyOf(lances)` por `Collections.unmodifiableList(lances)`: o mesmo teste falha, porque a vista acompanha a partida;
- declare o atributo como `ArrayList<Lance>`: o `osAtributosSaoListasDeclaradasPelaInterface` falha;
- no `jogar`, leia o alvo depois do `mover`: três testes falham.

Rode com `bash tests/confere-aulas.sh 10` ou `mvn test -Dtest='aula10.*Test'`.
