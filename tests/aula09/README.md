# Aula 9: associação, agregação e composição

`SocioTest`, `PartidaTest` e `ComposicaoTest` conferem as classes da aula (em `student-engine/aula09/`, prontas, como aparecem no capítulo): o `Socio`, que a partida só conhece, e a `Partida`, que cria o próprio tabuleiro e o próprio histórico. As outras classes são as da aula 8.

- **normal:** a partida nova, com as brancas na vez e nenhum lance; a vez alterna a cada lance aceito, e o histórico guarda os lances em ordem, numerados como `1. e2e4 e7e5 2. g1f3`;
- **limite:** a Ana é o mesmo sócio em duas partidas, e cada partida tem o seu tabuleiro (o lance de uma não aparece na outra); o histórico devolvido é uma cópia; o histórico enche no lance 300;
- **inválido:** lance fora da vez ou de casa vazia; lance que o tabuleiro recusa, que não entra no histórico nem troca a vez; partida sem sócio ou com o mesmo sócio dos dois lados; sócio sem nome.

O `ComposicaoTest` confere a composição por reflexão: nenhum construtor da `Partida` recebe um `Tabuleiro`, nenhum método devolve o tabuleiro, e as partes são `private final`.

Três experimentos para fazer:

- acrescente um segundo construtor, `Partida(Socio brancas, Socio pretas, Tabuleiro tabuleiro)`, a porta por onde a simultânea da aula dividiu o tabuleiro: o `ninguemEntregaOTabuleiroAPartida` falha;
- acrescente `public Tabuleiro getTabuleiro()`: o `aPartidaNaoDevolveOTabuleiro` falha;
- no `historico()`, devolva o próprio `lances`: o `limite_oHistoricoEhUmaCopia` falha.

Rode com `bash tests/confere-aulas.sh 9` ou `mvn test -Dtest='aula09.*Test'`.
