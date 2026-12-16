# Aula 4: copiar de propósito

`CopiasTest` confere as classes da aula (em `student-engine/aula04/`, prontas, como aparecem no capítulo): a `Peca` da aula 3 com o método `copia()` e a `Copia`, com `doTabuleiro(char[][])`.

- **normal:** duas variáveis, uma peça (mover por uma move a outra); mover a cópia de uma peça não move a original; mexer na cópia do tabuleiro não mexe no original;
- **limite:** o `clone()` de um `char[][]` divide as linhas com o original; a cópia tem linhas novas da linha 0 à 7; a cópia de uma peça capturada em h8 continua capturada;
- **inválido:** copiar um tabuleiro `null` lança `IllegalArgumentException`; pedir a cópia por uma variável `null` lança `NullPointerException`.

Troque o corpo de `doTabuleiro`, depois do `if`, por `return tab.clone();` e rode de novo: dois testes falham e mostram o peão que sumiu de e2.

Rode com `bash tests/confere-aulas.sh 4` ou `mvn test -Dtest='aula04.*Test'`.
