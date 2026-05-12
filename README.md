# JogosDigitaisREPO

RehabRacer

Visão Geral

O RehabRacer será um jogo sério desenvolvido com o framework libGDX, voltado para apoiar a reabilitação física de pacientes em recuperação cardiovascular ou musculoesquelética de membros inferiores. A ideia central é simples: transformar o esforço repetitivo das pedaladas em uma bicicleta ergométrica em uma experiência de jogo interativa e motivadora.

O jogador controlará uma lancha navegando por um rio com obstáculos, e a velocidade da embarcação será controlada pelo ritmo das pedaladas no dispositivo IoT. Durante o desenvolvimento, sem o dispositivo físico disponível, o input será simulado pelo teclado: a tecla ESPAÇO simulará as pedaladas e as setas ← → controlarão a direção.

Contexto de Reabilitação

Sessões de reabilitação física costumam ser longas e repetitivas, o que frequentemente desanima os pacientes e prejudica a adesão ao tratamento. O RehabRacer buscará resolver isso usando a gamificação como motivação: cada pedalada gerará um resultado visual imediato no jogo, e a melhora no desempenho físico se refletirá diretamente em um desempenho melhor nas fases, criando um ciclo de reforço positivo que incentivará a continuidade da reabilitação.

Mecânica do Jogo

Cada pedalada gerará um impulso de velocidade na lancha, que decairá naturalmente com o tempo simulando a correnteza do rio. Para manter a embarcação em movimento, o jogador precisará sustentar um ritmo constante de pedaladas, o que espelha bem o objetivo terapêutico de uma sessão de exercício.

Um indicador de cadência aparecerá na tela em tempo real, mostrando se o ritmo está bom (verde), abaixo do ideal (amarelo) ou insuficiente (vermelho). As setas de direção servirão para desviar de obstáculos como troncos e pedras, adicionando um elemento simples de coordenação ao jogo.

As 3 Fases

*Fase 1 - Rio Calmo:* obstáculos espaçados e correnteza fraca. O objetivo será apenas manter uma velocidade mínima por um período de tempo, funcionando como introdução ao jogo e à mecânica de pedalada.

*Fase 2 - Corredeiras:* correnteza moderada, obstáculos mais frequentes e aparecimento de redemoinhos que empurrarão a lancha lateralmente. Itens de bônus surgirão no percurso recompensando quem mantiver ritmo consistente.

*Fase 3 - Tempestade:* correnteza forte, efeito de chuva na tela reduzindo a visibilidade e obstáculos em grupos. Um cronômetro regressivo exigirá que o jogador conclua o percurso antes do tempo acabar.

Pontuação e Métricas

A pontuação levará em conta a cadência média mantida durante a fase, a consistência do ritmo e o número de obstáculos desviados. Ao final de cada fase uma tela de resultado mostrará essas métricas e comparará com sessões anteriores, permitindo acompanhar a evolução do paciente ao longo do tempo.

Telas do Jogo

O jogo contará com um menu principal para iniciar, pausar e reiniciar, uma tela de jogo para cada uma das três fases e uma tela de resultado ao final. A estrutura será direta e atenderá ao que o projeto pede.

Tecnologias

O jogo será desenvolvido em libGDX com organização modular. A parte mais importante será o CadenciaManager, que abstrairá a origem do input e poderá receber tanto eventos de teclado quanto dados de um sensor IoT real, tornando a futura integração com a bicicleta ergométrica simples e sem grandes refatorações no restante do código.
