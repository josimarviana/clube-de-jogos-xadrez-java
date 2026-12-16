# Aula 2: projeto com pacotes e Git

`TabuleirosTest` confere as duas classes `Tabuleiro` da aula (em `student-engine/aula02/xadrez/` e `student-engine/aula02/damas/`, prontas, como aparecem no capítulo):

- **normal:** o xadrez começa pela fileira 8, com as pretas; as damas começam pelo lado das pretas; os dois `Tabuleiro` convivem em pacotes diferentes;
- **limite:** as linhas 0 e 7 do desenho são as fileiras 8 e 1;
- **inválido:** as linhas 8 e −1 lançam `IllegalArgumentException`.

Troque `8 - linha` por `linha + 1` em `fileira` e rode de novo: dois testes falham e mostram o tabuleiro espelhado.

Rode com `bash tests/confere-aulas.sh 2` ou `mvn test -Dtest='aula02.*Test'`.
