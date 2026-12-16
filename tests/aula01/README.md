# Aula 1: tabuleiro em texto

`TabuleiroTextoTest` confere a classe `TabuleiroTexto` da aula (em `student-engine/aula01/`, pronta, como ela aparece no capítulo):

- **normal:** a posição inicial desenhada; as damas em d1 e d8; a mesma semente dá o mesmo sorteio;
- **limite:** a8 e h1 nos cantos certos; em 50 sorteios saem os dois nomes;
- **inválido:** uma casa fora do tabuleiro não tem nome (`""`).

Rode com `bash tests/confere-aulas.sh 1`.
