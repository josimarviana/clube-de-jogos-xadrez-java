# Aula 16: exceções

`LanceRecusadoTest`, `FicharioTest` e `MesaTest` conferem as classes da aula (em `student-engine/aula16/`, prontas, como aparecem no capítulo): o `mover` e o `jogar`, que agora são `void` e lançam uma `IllegalArgumentException` com o motivo; o `ehLegal`, que só pergunta; a `Pessoa`, que ouve o motivo e tenta de novo; a `Mesa`, que diz quem errou, guarda a causa e apaga a placa no `finally`; e o `Fichario`, que lê a súmula de um arquivo e a reproduz. As outras classes são as da aula 15.

- **normal:** o lance que vale; a pergunta sem exceção; a súmula lida e reproduzida; a pessoa que acerta na terceira tentativa; a placa acesa durante a partida e apagada no fim;
- **limite:** a partida que continua depois de uma recusa; o arquivo vazio; a entrada que acaba;
- **inválido:** cada motivo de recusa, com a mensagem; nada muda depois da recusa; o texto mal escrito; o arquivo que não existe; o jogador teimoso.

Quatro experimentos para fazer:

- no `mover` do `Tabuleiro`, troque o `throw` por `return`: 9 testes falham;
- na `Partida`, ponha o `lances.add` antes do `mover`: 3 testes falham;
- na `Mesa`, tire o `finally` e apague a placa antes do `return`: só 1 teste falha;
- na `Pessoa`, troque para `catch (Exception e)`: nenhum falha. Por que é pior mesmo assim?

O `ExcecoesTest`, que estava aqui, foi para a aula 24, com o nome `ExcecoesDoMotorTest`: ele usa o FEN e passa pelo motor do aluno.

Rode com `bash tests/confere-aulas.sh 16` ou `mvn test -Dtest='aula16.*Test'`.
