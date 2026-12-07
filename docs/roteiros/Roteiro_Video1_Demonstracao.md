# Roteiro do Vídeo 1 — Demonstração do sistema StudyQuest

Roteiro para a equipe gravar em reunião online. Quem grava, edita e entrega o vídeo é a equipe: este arquivo só
organiza a sequência, as ações na tela e as falas.

**O que o professor pede para este vídeo** (texto da atividade): apresentar o produto como uma apresentação oficial ao
contratante; explicar qual problema o sistema resolve, quem vai usá-lo e como as funcionalidades atendem a esses
usuários; mostrar **todas as funcionalidades implementadas** com dados de exemplo; testar **entradas inválidas e campos
obrigatórios em branco**, mostrando a mensagem e como corrigir; aplicar os **filtros** das telas de consulta.

**Duração:** o professor não informou duração neste texto. As estimativas por bloco abaixo são só uma referência de
ensaio. `[CONFIRMAR COM O PROFESSOR]` se há limite de tempo, formato ou tamanho de arquivo para o envio no Moodle.

---

## 0. Como ler este roteiro

| Marca | Significado |
|---|---|
| **Operador** | Quem compartilha a tela e clica/digita. Pode ser sempre a mesma pessoa. |
| **Apresentador** | Quem fala naquele bloco. Os nomes são **sugestão** de divisão, para a equipe ajustar. |
| **Tela** | O que o operador faz, na ordem. |
| **Fala** | Texto sugerido, em linguagem natural. Dá para adaptar, desde que os fatos se mantenham. |
| **Confirmar** | O que deve aparecer na tela para provar que funcionou. Se não aparecer, siga o plano de contingência (seção 6). |
| `[ENSAIAR]` | Passo que o código implementa, mas que **não foi exercitado** pelos testes automatizados nem pelo roteiro de interface registrado em `docs/VALIDACAO_INTEGRADA.md`. Ensaiem antes de gravar. |

Os textos de mensagens, rótulos de botões e valores de XP/Energia deste roteiro foram conferidos no código. Se algo
na sua tela estiver diferente, vale o que aparece na tela; avisem para corrigir o roteiro.

### O que o StudyQuest **não** tem (digam com naturalidade, não escondam)

- **Não há login, senha nem perfis de acesso diferentes.** O sistema é de uso pessoal: cada estudante tem o seu perfil
  de progresso (nome, XP, nível, Energia). Por isso não há "funcionalidades por perfil de acesso" a mostrar.
- **Não há tela de relatórios.** O acompanhamento é feito pelo Painel e pelo histórico do Modo Foco.
- **Não há alertas ou notificações de vencimento.** O Painel mostra o prazo relativo das próximas entregas e o status
  Atrasada.
- **Evidência é só um caminho de arquivo ou um link.** O sistema não copia nem envia o arquivo.

### Sugestão de divisão das falas

| Apresentador (sugestão) | Blocos | Tempo estimado |
|---|---|---|
| Ana Carolina | B1 Entrada e perfis, B8 Painel | ≈ 6 min |
| Miguel | B2 Disciplinas, B3 Missões: cadastro e validação | ≈ 9 min |
| Nicolli | B4 Missões: edição e filtros, B5 Evidências, B9 Perfil | ≈ 10 min |
| Tony | B0 Abertura, B6 Concluir missões e recompensas, B7 Modo Foco, B10 Encerramento | ≈ 13 min |

Essa divisão é só para equilibrar o tempo de fala. Ela **não** registra quem desenvolveu cada parte. A divisão real do
desenvolvimento aparece no Vídeo 2.

---

## 1. Checklist de preparação da reunião online

### 1.1 Papéis

- [ ] Operador definido (quem compartilha a tela). Sugestão: quem tem o ambiente configurado e já testado. `[CONFIRMAR COM O GRUPO]`
- [ ] Apresentador de cada bloco definido (tabela acima) e **ordem de fala** combinada.
- [ ] Alguém acompanha o roteiro impresso/em outra tela (ponto) para avisar de passos esquecidos.
- [ ] Combinado de como sinalizar erro durante a gravação (ex.: falar "corta", respirar e repetir só o bloco).

### 1.2 Áudio, vídeo e reunião

- [ ] Fones de ouvido e microfone testados por todos (gravar 30 s, ouvir de volta).
- [ ] Microfones de quem **não** está falando ficam no mudo; o apresentador do bloco abre o microfone antes de começar.
- [ ] Câmeras: decidir se aparecem. O que vale é a tela compartilhada legível.
- [ ] Compartilhar a **tela inteira** (não só a janela do app): os diálogos do Swing são janelas separadas e podem
      ficar fora do quadro se só a janela principal for compartilhada.
- [ ] Resolução da tela: 1920 × 1080 (ou 1366 × 768). A janela do StudyQuest abre em 1280 × 780 e não deve ser
      menor que 1100 × 680.
- [ ] Gravação iniciada **antes** do primeiro bloco e conferida (ícone de gravando) e espaço em disco suficiente.
- [ ] Teste de gravação curto feito antes: baixar o arquivo e conferir imagem, áudio e legibilidade dos textos.
- [ ] Todos sabem se a ferramenta de reunião avisa os participantes que a reunião está sendo gravada.

### 1.3 Ambiente limpo (privacidade e credenciais)

- [ ] Notificações desligadas em todos os computadores (modo "Não perturbe"/"Foco"), inclusive o do operador.
- [ ] Mensageiros, e-mail e abas pessoais do navegador **fechados**. Barra de favoritos oculta.
- [ ] Protetor de tela e suspensão desativados durante a gravação.
- [ ] Área de trabalho sem arquivos pessoais visíveis. Nada de dados pessoais além do necessário.
- [ ] **Nunca** abrir, mostrar ou digitar a senha do banco. Não abrir `config/database.properties` na gravação.
      Se alguém precisar mostrar a configuração, usar só `config/database.properties.example` (senha vazia).
- [ ] Nenhuma janela do cliente MySQL aberta com senha ou histórico de comandos visível.
- [ ] Relógio e fuso do computador corretos (os prazos de exemplo são relativos à data de hoje).

### 1.4 Sistema e banco de dados

- [ ] MySQL 8.0.16+ ou MariaDB 10.2+ (XAMPP) **em execução**. Lembrem: só um servidor ocupa a porta 3306 (README, seção 1).
- [ ] Banco `studyquest` criado com `sql/01_create_tables.sql` (já feito antes de ensaiar).
- [ ] `config/database.properties` preenchido **na máquina do operador** (arquivo ignorado pelo Git; não aparece na gravação).
- [ ] Aplicação iniciada pelo IntelliJ: clique direito em `studyquest.view.Aplicacao` → *Run 'Aplicacao.main()'*,
      com *Working directory* = pasta `studyquest` (README, seção 3, passo 6).
- [ ] A tela de entrada abre sem erro. Se mostrar "Não foi possível conectar ao banco de dados…", resolver **antes**.
- [ ] IntelliJ e outras janelas **minimizados ou em outra área de trabalho**. O vídeo mostra só o produto.
- [ ] **Perfil novo para cada tomada**, com o nome combinado (ex.: "Gravação 1"). Motivo: depois que uma sessão de foco
      é gravada, a missão e o perfil não podem mais ser excluídos pela interface (as chaves estrangeiras usam
      `ON DELETE RESTRICT`). Não apaguem dados do banco por SQL para "limpar" a gravação.
- [ ] Se quiserem partir de um perfil já com dados, existe o script opcional `sql/02_dados_demo.sql` (perfil
      "Demonstração (dados de exemplo)", 3 disciplinas e 5 missões). **Este roteiro não depende dele**: ele cria os
      dados ao vivo para mostrar os cadastros.
- [ ] Textos de teste (nome com 101 caracteres, título com 151) prontos para copiar (seção 2.3).

### 1.5 Ensaio

- [ ] Ensaio completo, do B0 ao B10, com perfil descartável (ex.: "Ensaio 1"). Marcar os passos `[ENSAIAR]`.
- [ ] Tempo medido por bloco e ajustado.
- [ ] Combinar que cada bloco **começa e termina em um estado conhecido** (campos "Estado inicial" e "Estado final").
      Assim, se algo falhar, regrava-se só aquele bloco.

---

## 2. Dados de demonstração

> Todos os dados abaixo são fictícios, apenas para a demonstração. Os prazos são relativos à data da gravação.

### 2.1 Perfil

| Campo | Valor |
|---|---|
| Nome do perfil principal | `Estudante Demonstração` (ou o nome da tomada, ex.: "Gravação 1") |
| Perfil temporário (B9, para excluir) | `Perfil Temporário` |

Todo perfil novo começa no **nível 1, com 0 XP e Energia 100**.

### 2.2 Disciplinas (B2)

| Nome | Professor(a) | Carga horária | Período |
|---|---|---|---|
| Programação Orientada a Objetos | Professor(a) de exemplo | 60 | 2 |
| Cálculo | Professor(a) de exemplo | 90 | 2 |
| Banco de Dados | Professor(a) de exemplo | 60 | 3 |
| Disciplina para excluir (temporária) | Professor(a) de exemplo | 30 | 1 |

### 2.3 Missões (B3)

| Código | Título | Categoria | Disciplina | Dificuldade | Prazo |
|---|---|---|---|---|---|
| M1 | Revisar diagrama de classes | Estudo | Programação Orientada a Objetos | 3 · Média | amanhã, 23:59 (já vem preenchido) |
| M2 | Lista de exercícios de derivadas | Estudo | Cálculo | 4 · Difícil | daqui a 4 dias, 18:00 |
| M3 | Modelar entidades do trabalho | Estudo | Banco de Dados | 5 · Muito difícil (depois editada para 4) | daqui a 9 dias, 23:59 |
| M4 | Caminhada ao fim da tarde | Lazer | Sem disciplina | 1 · Muito fácil | daqui a 2 dias, 18:30 |
| M5 | Resumo de limites | Estudo | Cálculo | 2 · Fácil | **2 dias atrás**, 23:59 (nasce Atrasada) |
| M6 | Missão para excluir (temporária) | Lazer | Sem disciplina | 1 · Muito fácil | daqui a 3 dias, 12:00 |

Descrição: pode ficar em branco ou usar "Missão de exemplo.".

Textos de teste para colar nos campos (conferidos: têm exatamente 101 e 151 caracteres):

```text
Nome de perfil com 101 caracteres:
Nome longo de teste para ultrapassar o limite de cem caracteres do perfil do estudante no StudyQuest.
```

```text
Título de missão com 151 caracteres:
Título propositalmente muito longo para testar o limite de cento e cinquenta caracteres do campo título da missão no StudyQuest durante a demonstração
```

### 2.4 Resultados esperados de XP, Energia e nível (para conferir na tela)

Regras do sistema (constantes de `MotorGamificacao`): Estudo no prazo = dificuldade × 20 XP e Energia +5; com atraso =
metade do XP e Energia −15; Lazer = 0 XP e Energia +10; Energia fica entre 0 e 100; o nível 2 começa em 100 XP.

Ordem das conclusões no B6 e o que **deve** aparecer:

| Ordem | Missão | Situação | XP ganho | Variação da Energia | XP total | Energia | Nível |
|---|---|---|---|---|---|---|---|
| início | — | — | — | — | 0 | 100 | 1 |
| 1ª | M5 Resumo de limites (dif. 2) | com atraso | +20 | −15 | 20 | 85 | 1 |
| 2ª | M1 Revisar diagrama de classes (dif. 3) | no prazo | +60 | +5 | 80 | 90 | 1 |
| 3ª | M3 Modelar entidades do trabalho (**dif. 4** após a edição) | no prazo | +80 | +5 | 160 | 95 | **2** |
| 4ª | M4 Caminhada ao fim da tarde | Lazer | +0 | +5 (10, limitado a 100) | 160 | 100 | 2 |

Depois do Modo Foco (B7), mais **+1 XP** por 1 minuto registrado: o XP total passa a 161.

> Se a energia da sua tela não bater com a tabela, não improvise explicação: confira se a ordem das conclusões foi a
> combinada e se M3 foi editada para dificuldade 4 antes de ser concluída.

### 2.5 Missões de reserva

Criem **antes da gravação**, fora do vídeo, em um perfil à parte ("Reserva"), ou tenham o texto pronto para criar
rápido: "Missão reserva A" e "Missão reserva B" (Estudo, qualquer disciplina, dificuldade 3). Servem se uma missão for
concluída por engano ou se uma conta de XP precisar ser refeita.

---

## 3. Visão geral da sequência

| Bloco | Tema | Apresentador (sug.) | ≈ min |
|---|---|---|---|
| B0 | Abertura: problema, usuários, escopo | Tony | 2 |
| B1 | Entrada e perfis (validação de nome) | Ana Carolina | 3 |
| B2 | Disciplinas: cadastrar, validar, editar, excluir | Miguel | 4 |
| B3 | Missões: cadastrar e validar entradas | Miguel | 5 |
| B4 | Missões: editar e filtros; integridade da exclusão | Nicolli | 4 |
| B5 | Evidências | Nicolli | 3 |
| B6 | Concluir missões e receber recompensas | Tony | 5 |
| B7 | Modo Foco (Pomodoro) e histórico | Tony | 5 |
| B8 | Painel | Ana Carolina | 3 |
| B9 | Perfil: nome, preferência, exclusão | Nicolli | 3 |
| B10 | Encerramento | Tony | 1 |

---

## 4. Roteiro por blocos

### B0 — Abertura (≈ 2 min) — Tony (sugestão)

**Estado inicial:** aplicação aberta na **tela de entrada** ("Quem vai estudar hoje?"). Operador pronto. Sem diálogos abertos.

**Tela**
1. Mostrar a tela de entrada inteira, sem clicar ainda.

**Fala**
> "Olá! Somos a equipe Void Labs, do curso de Ciência da Computação da UTFPR, Campus Santa Helena. Neste vídeo
> apresentamos o StudyQuest como se fosse a entrega oficial do produto ao contratante."
>
> "O problema que ele resolve é bem comum entre estudantes universitários: prazos espalhados, procrastinação e pouca
> motivação para manter a rotina. Ferramentas genéricas de tarefas não dão retorno sobre o progresso, e os sistemas da
> instituição não permitem uma autogestão personalizada."
>
> "O StudyQuest é uma aplicação desktop de uso pessoal. O estudante cadastra as disciplinas do semestre e as **missões**,
> que são as tarefas com prazo. Ao concluí-las, ganha **XP** e sobe de **nível**. Também tem uma **Energia**, um
> indicador lúdico de bem-estar: entregar com atraso reduz a Energia, e missões de **Lazer** a recuperam. Há ainda o
> **Modo Foco**, um cronômetro Pomodoro que converte o tempo estudado em XP."
>
> "Vamos mostrar tudo funcionando, incluindo o que acontece quando o usuário erra os dados. Uma observação importante:
> o sistema não tem login nem perfis de acesso, nem tela de relatórios; cada estudante simplesmente escolhe o seu perfil."

**Confirmar:** a tela de entrada visível durante a fala; ninguém clica antes de terminar.

**Passagem de fala:** "Passo a palavra para Ana Carolina, que mostra a entrada no sistema e a criação de perfis."

---

### B1 — Entrada e perfis (≈ 3 min) — Ana Carolina (sugestão)

**Estado inicial:** tela de entrada. **Estado final:** dentro do sistema, no **Painel**, com o perfil `Estudante Demonstração` (nível 1, 0 XP).

**Tela e fala**

1. **Mostrar a lista de perfis** (nome, nível, XP e barra de Energia de cada um).
   > "Na entrada o estudante vê os perfis cadastrados, com nível, XP e Energia. Como não há senha, escolhe o seu e entra."

2. **Campo obrigatório em branco.** No campo **Novo estudante \***, deixar vazio e clicar em **Criar perfil**.
   - **Confirmar:** mensagem vermelha junto ao campo: **"Informe o nome do estudante."**
   > "Se o nome ficar em branco, o sistema avisa ao lado do campo e não grava nada."

3. **Entrada longa demais.** Colar o texto de 101 caracteres (seção 2.3) e clicar em **Criar perfil**.
   - **Confirmar:** **"Use no máximo 100 caracteres."**
   > "Há também um limite de 100 caracteres, que é o tamanho da coluna no banco."

4. **Corrigir e gravar.** Apagar o campo, digitar `Estudante Demonstração` e clicar em **Criar perfil** (ou Enter).
   - **Confirmar:** aviso verde **"Perfil de Estudante Demonstração criado."** e o novo perfil aparece na lista.
   > "Corrigindo o dado, o perfil é criado e já aparece na lista, vindo do banco de dados."

5. **Entrar.** **Clicar no perfil novo para selecioná-lo** e depois em **Entrar** (ou duplo clique).
   - **Atenção (operador):** depois de criar, a lista é recarregada em ordem alfabética e a **primeira linha** fica
     selecionada, não necessariamente o perfil novo. Selecione o perfil certo antes de entrar.
   - **Confirmar:** abre a janela principal com título "StudyQuest — Estudante Demonstração", barra lateral com
     **Nível 1**, **0 / 100 XP** e **Energia 100**, e o **Painel** na tela.
   > "Entramos no sistema. À esquerda ficam a navegação e o resumo do progresso: nível, XP e Energia."

**Passagem de fala:** "Com o perfil criado, o Miguel mostra como organizamos as disciplinas e as missões."

---

### B2 — Disciplinas (≈ 4 min) — Miguel (sugestão)

**Estado inicial:** Painel, perfil novo, sem dados. **Estado final:** 3 disciplinas cadastradas (POO, Cálculo, Banco de Dados); a disciplina temporária **já excluída**.

**Tela e fala**

1. Clicar em **Disciplinas** na barra lateral (ou Ctrl+1…5 muda de tela: Painel=1, Missões=2, Disciplinas=3, Modo Foco=4, Perfil=5).
   - **Confirmar:** estado vazio "Nenhuma disciplina cadastrada" com o botão **Cadastrar disciplina**.
   > "Cada missão de estudo pertence a uma disciplina, então começamos por elas. A lista ainda está vazia."

2. Clicar em **Nova disciplina**. **Tudo em branco** → **Cadastrar**.
   - **Confirmar:** erros vermelhos junto aos campos: **"Informe o nome da disciplina."**, **"Informe o nome do(a) professor(a)."** e **"Use apenas números inteiros."** (carga horária vazia).
   > "Nome, professor e carga horária são obrigatórios. O sistema marca cada campo com o problema."

3. Preencher Nome = `Programação Orientada a Objetos`, Professor = `Professor(a) de exemplo`, Carga horária = `abc` → **Cadastrar**.
   - **Confirmar:** **"Use apenas números inteiros."**
4. Trocar a carga por `0` → **Cadastrar**.
   - **Confirmar:** **"A carga horária deve ser maior que zero."**
   > "Letras e zero são recusados: a carga horária precisa ser um inteiro maior que zero."

5. Corrigir para `60`, Período = `2` (campo com setas, de 1 a 12; a dica diz "Semestre do curso, de 1 a 12.") → **Cadastrar**.
   - **Confirmar:** o diálogo fecha, aviso verde **Disciplina "Programação Orientada a Objetos" cadastrada.** e a linha aparece na tabela (colunas Disciplina, Professor, Carga horária, Período, Missões).
   > "Gravada. Repare na coluna Missões: ela mostra quantas missões abertas e concluídas cada disciplina tem."

6. Cadastrar mais três, repetindo **Nova disciplina** (sem repetir os testes de erro, para ganhar tempo):
   `Cálculo` (90 h, período 2), `Banco de Dados` (60 h, período 3) e `Disciplina para excluir (temporária)` (30 h, período 1).
   - **Confirmar:** 4 linhas na tabela.

7. **Editar.** Selecionar `Cálculo` → **Editar** (ou duplo clique/Enter). Mudar a carga horária de `90` para `80` → **Salvar alterações**.
   - **Confirmar:** aviso **Disciplina "Cálculo" atualizada.** e a tabela mostra 80 h.
   > "Edição simples: o formulário já vem preenchido com os dados atuais."

8. **Excluir.** Selecionar `Disciplina para excluir (temporária)` → **Excluir**. No diálogo "Excluir ... ?", lembrar que o botão é vermelho e o foco começa em **Cancelar**; clicar em **Excluir disciplina**.
   - **Confirmar:** aviso **Disciplina "Disciplina para excluir (temporária)" excluída.** e a linha some (restam 3).
   > "A exclusão sempre pede confirmação, e o botão perigoso fica em vermelho."

**Passagem de fala (mesmo apresentador, B3):** "Com as disciplinas prontas, vamos às missões."

**Atenção:** a exclusão de disciplina **com missões** será demonstrada no B4, quando já existirem missões.

---

### B3 — Missões: cadastro e validação (≈ 5 min) — Miguel (sugestão)

**Estado inicial:** 3 disciplinas, nenhuma missão. **Estado final:** missões M1 a M6 cadastradas; M5 aparece como **Atrasada**.

**Tela e fala**

1. Clicar em **Missões**.
   - **Confirmar:** estado vazio "Nenhuma missão cadastrada" com **Criar primeira missão**.
   > "Aqui ficam as missões: tarefas com prazo, dificuldade de 1 a 5 e categoria Estudo ou Lazer."

2. Clicar em **Nova missão**.
   - **Confirmar:** diálogo "Nova missão" com Título, Descrição, Categoria (Estudo marcado), Dificuldade (3 · Média), Disciplina, Prazo (já com amanhã 23:59) e a frase "Estudo exige disciplina e vale 60 XP se concluída no prazo."
   > "O formulário já explica a recompensa: uma missão de Estudo de dificuldade 3 vale 60 XP no prazo. Se eu mudar a dificuldade, o texto muda junto."
   - Mudar a dificuldade para `5` e voltar a `3` para mostrar o texto mudando (vale 100 XP) e Lazer ("Lazer não gera XP e recupera 10 de Energia.").

3. **Título em branco.** Deixar o título vazio → **Criar missão**.
   - **Confirmar:** **"Informe o título da missão."** junto ao campo.
4. **Título longo.** Colar o título de 151 caracteres (seção 2.3) → **Criar missão**.
   - **Confirmar:** **"Use no máximo 150 caracteres (atual: 151)."**
   > "O contador mostra quantos caracteres foram digitados e qual é o limite."

5. **Estudo sem disciplina.** Digitar um título qualquer (`Teste`), em **Disciplina** escolher **Sem disciplina** (categoria continua Estudo) → **Criar missão**.
   - **Confirmar:** **"Missões de Estudo precisam de uma disciplina."**
   > "Esta é uma regra do domínio: missão de estudo sem disciplina não existe. Já a de Lazer pode ficar sem."

6. **Data inexistente.** Escolher uma disciplina de volta. No campo de data do **Prazo**, digitar `31/02/2026` (ou uma data de fevereiro com dia 31 do ano corrente) e sair do campo/clicar em **Criar missão**.
   - **Confirmar:** **"Data inválida. Escolha no calendário ou use dd/mm/aaaa."** e a borda do campo em vermelho. Nada é gravado.
   - `[ENSAIAR]` o exato momento em que o erro aparece (ao sair do campo ou ao clicar em Criar missão).
   > "Datas que não existem, como 31 de fevereiro, são rejeitadas, em vez de serem 'arrumadas' para 28 de fevereiro. Essa foi uma falha que encontramos nos testes e corrigimos."

7. **Data vazia.** Apagar o texto da data → **Criar missão**.
   - **Confirmar:** **"Informe a data do prazo."**

8. **Corrigir tudo e gravar M1.** Título = `Revisar diagrama de classes`, Disciplina = Programação Orientada a Objetos, dificuldade 3, abrir o **calendário** pelo ícone do campo, mostrar a navegação (‹ › por mês, « » por ano) e escolher o prazo (amanhã, 23:59) → **Criar missão**.
   - **Confirmar:** aviso **Missão "Revisar diagrama de classes" criada.** e a linha aparece com status **Pendente**.
   > "Corrigidos os dados, a missão é gravada. O prazo tem data e hora, e o calendário é um componente próprio, feito em Swing."

9. Cadastrar **M2, M3, M4, M5 e M6** (tabela 2.3), sem repetir os erros:
   - **M4** (Lazer): marcar **Lazer** e **Sem disciplina** (permitido).
   - **M5** (prazo no passado): no campo de data, **digitar** a data de dois dias atrás (dd/mm/aaaa) e hora 23:59.
     O sistema aceita prazos passados (a missão passa a ser Atrasada).
   - **Confirmar** ao final: 6 missões; **M5** com selo vermelho **Atrasada**, demais **Pendente**; coluna Disciplina de M4 e M6 mostra "Lazer".
   > "Cadastrei uma missão com prazo já vencido de propósito: o status é calculado pelo prazo e ela já aparece como Atrasada."

**Passagem de fala:** "Agora a Nicolli mostra como editar, filtrar e o que acontece com os vínculos entre dados."

**Atenção:** M1 tem de ficar **amanhã, 23:59** (ou outro prazo futuro). Se a gravação passar da meia-noite, M1 vira
atrasada e o resultado do B6 muda.

---

### B4 — Missões: edição, filtros e integridade (≈ 4 min) — Nicolli (sugestão)

**Estado inicial:** 6 missões (M5 Atrasada). **Estado final:** M3 com dificuldade 4; M6 excluída; ainda 5 missões abertas.

**Tela e fala**

1. **Filtros.** Na barra de filtros, escolher **Todos os status → Atrasada**.
   - **Confirmar:** só **M5** aparece; o resumo ao lado mostra "1 missão". A consulta é refeita no banco.
   > "Os filtros alteram a consulta ao banco. Aqui, só as atrasadas."
2. **Combinar** com **disciplina = Cálculo** e status **Todos os status**.
   - **Confirmar:** 2 missões (M2 e M5).
3. **Estado vazio do filtro.** Disciplina = Programação Orientada a Objetos **e** status = Atrasada.
   - **Confirmar:** "Nenhuma missão com esses filtros" e botão **Limpar filtros**. Clicar nele.
   > "Quando nenhum resultado combina, o sistema explica e oferece limpar os filtros."
   - **Confirmar:** voltam as 6 missões.

4. **Editar M3.** Selecionar **Modelar entidades do trabalho** → **Editar**. Mudar a dificuldade para `4 · Difícil` (o texto muda para "vale 80 XP...") → **Salvar alterações**.
   - **Confirmar:** aviso **Missão "Modelar entidades do trabalho" atualizada.** e a coluna Dificuldade mostra 4 pontos.
   - `[ENSAIAR]` (a edição de missão pela interface não foi automatizada).
   > "Editamos a dificuldade. Isso muda a recompensa futura, e o XP só é calculado na conclusão."

5. **Excluir M6.** Selecionar **Missão para excluir (temporária)** → **Excluir** → confirmar (**Excluir missão**).
   - **Confirmar:** aviso **Missão "Missão para excluir (temporária)" excluída.** (restam 5).
   > "A exclusão também pede confirmação. O texto lembra que missões com sessões de foco não podem ser excluídas; veremos isso mais adiante."

6. **Integridade: disciplina com missões.** Ir a **Disciplinas** → selecionar **Cálculo** (tem 2 missões) → **Excluir**.
   - **Confirmar:** aviso vermelho **"Cálculo" tem 2 missões vinculadas. Exclua ou mova essas missões antes de excluir a disciplina.** Nenhum diálogo de confirmação abre; nada é apagado. A coluna **Missões** mostra "2 abertas, 0 concluídas" para Cálculo.
   > "O sistema protege os vínculos: não deixa excluir uma disciplina que ainda tem missões, para não perder o histórico."
   - Voltar para **Missões**.

**Passagem de fala (mesma apresentadora, B5):** "Falta mostrar como comprovar uma entrega."

---

### B5 — Evidências (≈ 3 min) — Nicolli (sugestão)

**Estado inicial:** Missões, 5 abertas, nenhuma com evidência. **Estado final:** M1 com evidência do tipo arquivo (coluna Evidência = "Anexada").

**Tela e fala**

1. Selecionar **M1** → **Evidência**.
   - **Confirmar:** diálogo "Evidência da missão" com o título da missão e o campo **Arquivo ou link**.
   > "A evidência é opcional e serve para guardar onde está a prova da entrega: um arquivo do computador ou um link. O sistema guarda só o caminho, não copia o arquivo."
2. Campo vazio → **Salvar evidência**.
   - **Confirmar:** **"Informe um caminho de arquivo ou um link."**
3. Digitar um link: `https://example.com/entrega-poo` → **Salvar evidência**.
   - **Confirmar:** aviso **Evidência anexada a "Revisar diagrama de classes".** e a coluna **Evidência** da linha mostra **Anexada**.
4. Reabrir **Evidência** em M1. Mostrar **Abrir evidência atual** (abre o link no navegador) e depois **Remover evidência** → confirmar **Remover evidência**.
   - `[ENSAIAR]` "Abrir evidência atual" depende do navegador do computador. Se não for gravar essa parte, pular só o clique em Abrir.
   - **Confirmar** após remover: aviso **Evidência removida de "Revisar diagrama de classes".** e a coluna volta a ficar vazia.
   > "Dá para abrir, trocar ou remover. Remover só desfaz o vínculo; o arquivo em si nunca é apagado."
5. Reabrir **Evidência**, clicar em **Escolher arquivo…**, selecionar um arquivo real (sugestão: o PDF do documento de análise da equipe) → **Salvar evidência**.
   - **Confirmar:** aviso de evidência anexada; coluna **Evidência** = **Anexada**.

**Passagem de fala:** "Agora o Tony mostra o coração do sistema: concluir missões e ganhar recompensas."

---

### B6 — Concluir missões e receber recompensas (≈ 5 min) — Tony (sugestão)

**Estado inicial:** Missões; XP 0, nível 1, Energia 100; M3 com dificuldade 4. **Estado final:** XP 160, nível 2, Energia 100; M1, M3, M4, M5 concluídas; M2 pendente.

> Siga **exatamente** a ordem da tabela 2.4 (M5 → M1 → M3 → M4). Antes de cada conclusão, aponte o resumo na barra lateral.

**Tela e fala**

1. **Concluir com atraso: M5.** Selecionar **Resumo de limites** → **Concluir**.
   - **Confirmar** no diálogo "Concluir missão": texto com a data/hora e "Isso não pode ser desfeito. **Como o prazo já passou: +20 XP e Energia −15.**" Clicar em **Concluir missão**.
   > "Antes de concluir, o sistema mostra a recompensa estimada. Esta missão está atrasada: vale só metade do XP e custa 15 de Energia."
   - **Confirmar** após: aviso verde **"Missão concluída: +20 XP · Energia -15 (Energia atual: 85)"**, animação do XP e da Energia indo para a barra lateral, que passa para **20 / 100 XP** e **Energia 85**. A missão vai para o fim da lista com status **Concluída**, e os botões **Editar** e **Concluir** ficam desabilitados.
   - Passar o mouse no botão desabilitado: dica "Missões concluídas não podem ser editadas nem concluídas de novo."
2. **Concluir no prazo: M1.** Selecionar **Revisar diagrama de classes** → **Concluir**.
   - **Confirmar** no diálogo: "**Recompensa: +60 XP e Energia +5.**" → confirmar.
   - **Confirmar** após: **"Missão concluída: +60 XP · Energia +5 (Energia atual: 90)"**; barra: **80 / 100 XP**, Energia 90.
   > "No prazo vale dificuldade vezes 20: três vezes vinte, 60 XP, e a Energia sobe 5."
3. **Subir de nível: M3.** Selecionar **Modelar entidades do trabalho** (dificuldade 4) → **Concluir** → confirmar.
   - **Confirmar** no diálogo: "**+80 XP e Energia +5**".
   - **Confirmar** após: aviso termina com **"Você subiu para o nível 2!"**, confete e o painel central **"Nível 2!" — "Você subiu de nível. Continue assim!"**. Fechar com clique ou Enter. Barra lateral: **Nível 2**, **60 / 200 XP** neste nível; Energia 95.
   > "Com 160 XP ultrapassamos os 100 do primeiro nível: subimos para o nível 2. O próximo nível exige 300 XP no total."
4. **Lazer: M4.** Selecionar **Caminhada ao fim da tarde** → **Concluir** → confirmar.
   - **Confirmar** no diálogo: "**Recompensa: Energia +10 (Lazer não gera XP).**"
   - **Confirmar** após: **+0 XP** com **Energia +5 (Energia atual: 100)**. A Energia para em 100, que é o teto.
   > "Lazer não dá XP, mas recupera Energia, que nunca passa de 100."
5. **Filtro por status.** Escolher **Concluída**: aparecem **M5, M1, M3, M4**. Escolher **Pendente**: só **M2**. Voltar a **Todos os status**.
   > "As quatro concluídas, e uma ainda pendente: a lista de derivadas."

**Passagem de fala (mesmo apresentador, B7):** "Para somar XP estudando de verdade, existe o Modo Foco."

**Atenção:** concluir é **irreversível** (a missão não pode ser reaberta pela interface). Por isso o ensaio usa um perfil descartável.

---

### B7 — Modo Foco e histórico (≈ 5 min) — Tony (sugestão)

**Estado inicial:** Missões; M2 pendente. **Estado final:** 1 sessão de 1 min registrada em M2 (XP total 161); uma sessão descartada; histórico com 1 linha.

**Tela e fala**

1. Clicar em **Modo Foco**.
   - **Confirmar:** à esquerda "Sessão" (Missão, Duração, anel com 25:00 "pronto") e à direita "Histórico" (vazio: "Nenhuma sessão neste período").
   > "O Modo Foco é um Pomodoro. O estudante escolhe uma missão em aberto e a duração, de 1 a 240 minutos."
2. Em **Missão** escolher **Lista de exercícios de derivadas**. Mostrar os atalhos **25 min** e **50 min**. Digitar `1` na duração (para a demonstração) → **Iniciar foco**.
   - **Confirmar:** o anel começa a contar de 01:00, a dica diz "Focando em "Lista de exercícios de derivadas"" e aparecem **Pausar** e **Encerrar**; Missão e Duração ficam desabilitadas.
   > "Cada minuto registrado vale 1 XP. As pausas não contam como tempo de foco."
3. Clicar em **Pausar** (o texto vira **Retomar**), esperar 2–3 s e clicar em **Retomar**.
   - **Confirmar:** o relógio para na pausa e volta a correr.
4. **Aguardar o fim (≈ 60 s).** Enquanto espera, o apresentador explica as regras (use o texto abaixo; ensaiem para caber nos 60 s).
   > "Enquanto o cronômetro termina: ao zerar, a sessão é gravada no banco junto com o XP do estudante, em uma única transação. Se algo falhar na gravação, nada é registrado pela metade."
   - **Confirmar** ao fim: sinal sonoro, aviso **"Sessão concluída! 1 min em "Lista de exercícios de derivadas": +1 XP (Energia atual: 100)"**; a barra lateral vai a **61 / 200 XP**; o histórico ganha uma linha.
5. **Encerrar antes de 1 minuto (descartar).** Iniciar outra sessão e clicar logo em **Encerrar**.
   - **Confirmar:** diálogo **"Descartar sessão?"** — "Menos de 1 minuto foi focado, então não há o que registrar." Clicar em **Descartar sessão** → aviso **"Sessão descartada. Nada foi registrado."**
   - `[ENSAIAR]` (o encerramento antecipado pela interface não foi automatizado). Para mostrar também "registrar minutos parciais" seria preciso esperar mais de 1 minuto: opcional.
6. **Histórico por período.** Mostrar os atalhos **Hoje**, **7 dias** e **30 dias** (o atalho em uso fica destacado; abaixo aparece "Período aplicado: …").
7. **Data inválida.** No campo **De**, escolher uma data **posterior** à do campo **até**.
   - **Confirmar:** mensagem **"A data final não pode ser anterior à inicial."** e a consulta não é feita.
   > "O intervalo invertido é recusado antes mesmo de ir ao banco."
8. Corrigir clicando em **7 dias**.
   - **Confirmar:** o histórico volta a mostrar a sessão.
9. **Integridade da exclusão.** Ir a **Missões**, selecionar **Lista de exercícios de derivadas** (agora com sessão registrada) → **Excluir** → confirmar.
   - **Confirmar:** aviso vermelho **"Não é possível excluir esta tarefa: existem sessões de foco registradas para ela."** Nada é apagado.
   > "O banco impede apagar a missão que tem sessões: assim o histórico de estudo nunca se perde."

**Passagem de fala:** "A Ana Carolina fecha o percurso mostrando o Painel."

**Atenção:** depois desta etapa, M2 e o perfil **não podem mais ser excluídos pela interface**. Isso é esperado.

---

### B8 — Painel (≈ 3 min) — Ana Carolina (sugestão)

**Estado inicial:** qualquer tela. **Estado final:** Painel aberto, com M2 como única próxima entrega.

**Tela e fala**

1. Clicar em **Painel**.
   - **Confirmar** (valores conforme a tabela 2.4): **Nível 2**, XP total **161**, **Energia 100**, **Foco (7 dias) 1 min**; contadores **1 Pendentes, 0 Atrasadas, 4 Concluídas**; "Próximas entregas" com **Lista de exercícios de derivadas** e prazo relativo (ex.: "em 4 dias"); "Foco recente" com a sessão de 1 min.
   > "O Painel resume tudo em uma tela: nível e XP, Energia, minutos de foco nos últimos sete dias, quantas missões estão pendentes, atrasadas e concluídas, as próximas entregas e as sessões recentes."
2. Clicar na entrega **Lista de exercícios de derivadas**.
   - **Confirmar:** abre **Missões** já com essa missão selecionada e destacada.
   > "Cada entrega é clicável e leva direto à missão."
3. Voltar ao Painel e clicar em **Abrir Modo Foco** ou **Ver todas** (mostrar que são atalhos), voltando ao Painel.
   > "Sempre que o Painel abre, o sistema recalcula o status Pendente ou Atrasada pelo prazo e grava só o que mudou."

**Passagem de fala:** "O último bloco é o perfil, com a Nicolli."

---

### B9 — Perfil: nome, preferências e exclusão (≈ 3 min) — Nicolli (sugestão)

**Estado inicial:** Painel. **Estado final:** perfil principal renomeado (opcional) e o `Perfil Temporário` já excluído; de volta ao perfil principal.

**Tela e fala**

1. Clicar em **Perfil**.
   - **Confirmar:** cartões "Dados", "Progresso" (Nível 2, "161 XP no total · 61 de 200 XP neste nível · faltam 139", Energia 100 de 100), "Como funciona" (regras de XP e Energia), "Excluir perfil" e "Preferências".
   > "As regras de pontuação mostradas aqui vêm direto das constantes do código: o texto nunca fica diferente do que o sistema calcula."
2. **Nome em branco.** Apagar o nome → **Salvar nome**.
   - **Confirmar:** **"Informe o nome do estudante."** (o mesmo para mais de 100 caracteres: "Use no máximo 100 caracteres.")
3. Digitar `Estudante Demonstração` (ou o nome desejado) → **Salvar nome**.
   - **Confirmar:** aviso **"Nome atualizado para …"** e o nome na barra lateral/título da janela muda.
   - `[ENSAIAR]` (edição de perfil pela interface não foi automatizada; está coberta nos testes dos controllers).
4. **Preferência.** Marcar **Reduzir animações**.
   - **Confirmar:** aviso informativo **"Animações reduzidas: barras e telas mudam sem movimento."** Desmarcar: **"Animações ativadas."** Explicar que é uma preferência **local** (não vai para o banco).
5. **Exclusão bloqueada.** Em **Excluir perfil**, clicar no botão vermelho → confirmar **Excluir perfil**.
   - **Confirmar:** aviso vermelho **"Não é possível excluir este usuário: ele ainda possui disciplinas ou tarefas cadastradas."** Nada é apagado.
   > "O perfil só pode ser excluído quando não tem disciplinas nem missões. Com dados, o banco recusa."
6. **Exclusão permitida.** Clicar em **Trocar estudante** (barra lateral) → na entrada, criar `Perfil Temporário` → selecioná-lo → **Entrar** → **Perfil** → **Excluir perfil** → confirmar.
   - **Confirmar:** volta à tela de entrada com o aviso **"Perfil de Perfil Temporário excluído."** e o perfil some da lista.
   > "Sem vínculos, a exclusão é permitida e volta à tela de entrada."
   - (Opcional, 20 s, antes de excluir) mostrar o estado vazio do Painel e do **Modo Foco** ("Nenhuma missão em aberto") desse perfil.
7. Selecionar o perfil principal e **Entrar** de novo para o encerramento.
   - **Confirmar:** os dados (disciplinas, missões, XP 161) continuam ali: foram gravados no banco.
   > "Os dados persistem: saímos e voltamos e está tudo no banco de dados."

---

### B10 — Encerramento (≈ 1 min) — Tony (sugestão)

**Estado inicial:** Painel do perfil principal. **Estado final:** gravação encerrada.

**Tela:** mostrar o Painel.

**Fala**
> "Percorremos o que o StudyQuest entrega: perfis; cadastro, edição e exclusão de disciplinas e missões; filtros
> consultados no banco; evidências; conclusão de missões com XP, Energia e níveis; Modo Foco com histórico por período; e
> um Painel com o resumo. Sempre com validação das entradas, mensagens claras e proteção dos vínculos entre os dados."
>
> "No próximo vídeo mostramos por dentro: arquitetura, código, banco de dados e um debug completo de uma conclusão de
> missão. Obrigado!"

**Confirmar:** só encerrar a gravação depois de **2–3 segundos** de silêncio na tela.

---

## 5. Notas para evitar pausas e confusão

- O operador **só clica depois** de ouvir a fala do passo. Em passos longos, o apresentador avisa "vou clicar em…" para o operador não se antecipar.
- Digitar devagar. Para textos longos (101 e 151 caracteres), **colar** em vez de digitar.
- O sistema carrega rápido; o aviso "Carregando…" só aparece se a consulta passar de 250 ms. Se aparecer, esperar sem comentar.
- Os avisos verdes/vermelhos ficam no topo da janela principal e somem sozinhos depois de alguns segundos: o
  apresentador deve **ler a mensagem em voz alta** logo que ela aparece.
- Os diálogos fecham com **Esc** (cancelar) e confirmam com **Enter**. Em ações destrutivas o foco começa em **Cancelar**.
- Na troca de apresentador, fazer uma pausa curta de 1–2 s, dizer o nome de quem segue e só então o novo apresentador começa.
- Se errar um passo que não afeta os dados (digitou errado, clicou no lugar errado), seguir em frente e **corrigir falando**; só interromper a gravação se o dado gravado ficar errado.
- Atalhos de teclado (Ctrl+1 a Ctrl+5) são opcionais. Se o sistema operacional usar essas teclas para outra função, usem a barra lateral.

---

## 6. Plano de contingência

| Situação | O que fazer |
|---|---|
| Tela de entrada mostra "Não foi possível conectar ao banco de dados…" | Pausar a gravação. Ligar o MySQL/MariaDB e conferir se o banco `studyquest` existe. Clicar em **Tentar novamente**. Não mostrar o arquivo de configuração. |
| O programa não abre pelo IntelliJ | Conferir *Working directory* e o driver `lib/mysql-connector-j-26.10.0.jar` (README, seção 3). Se necessário, iniciar pela linha de comando (README, "Pela linha de comando"). |
| Mensagem de erro diferente da esperada | Ler a mensagem real em voz alta e seguir. Depois conferir no ensaio se o roteiro precisa de ajuste. |
| Uma missão foi concluída por engano ou fora de ordem | A conclusão não é reversível. Regravar o bloco com um **perfil novo** ou usar as missões de reserva e refazer a conta de XP. |
| Cálculo de XP diferente da tabela 2.4 | Conferir dificuldade das missões e se M5 está mesmo atrasada. Em último caso, regravar a partir do B3 com perfil novo. |
| Data de M5 aceita, mas não aparece como Atrasada | Recarregar a tela (trocar de tela e voltar). O status é recalculado ao abrir Painel, Missões e Modo Foco. |
| Sessão de foco travada em andamento | Clicar em **Encerrar** e descartar. Trocar de estudante com sessão em andamento mostra "Descartar sessão e continuar". |
| Queda do compartilhamento de tela / da reunião | Parar, reiniciar a gravação e regravar **a partir do início do bloco atual** (todos os blocos têm estado inicial e final descritos). |
| Algum participante falou ou clicou errado | Pausar 3 s, repetir a frase/ação desde o início do passo. O corte fica fácil na edição. |
| Dados da gravação "sujos" | Usar **outro perfil** com outro nome na próxima tomada. Não apagar dados por SQL. |

---

## 7. Checklist final de cobertura

Marquem depois de gravar e assistir o vídeo.

**Contexto pedido pelo professor**
- [ ] Explicou qual problema o sistema resolve (B0).
- [ ] Explicou quem vai usar e como as funcionalidades atendem esses usuários (B0, B8).
- [ ] Disse claramente que não há login/perfis de acesso nem relatórios (B0).

**Funcionalidades**
- [ ] Perfis: criar, escolher/entrar, editar nome, excluir (permitido e bloqueado) (B1, B9).
- [ ] Disciplinas: cadastrar, editar, excluir, exclusão bloqueada por vínculo (B2, B4).
- [ ] Missões: cadastrar (Estudo e Lazer), editar, excluir, exclusão bloqueada por sessão de foco (B3, B4, B7).
- [ ] Consulta e **filtros** por disciplina e status, combinados, com estado vazio e "Limpar filtros" (B4, B6).
- [ ] Evidência: anexar (link e arquivo), abrir, remover (B5).
- [ ] Conclusão com recompensa: atraso, no prazo, subida de nível, Lazer, limite da Energia (B6).
- [ ] Modo Foco: iniciar, pausar/retomar, concluir, descartar, histórico e filtro por período (B7).
- [ ] Painel: nível, XP, Energia, foco da semana, contadores, próximas entregas clicáveis (B8).
- [ ] Preferência "Reduzir animações" (B9).
- [ ] Persistência: sair/trocar de estudante e voltar com os dados intactos (B9).

**Validações (campo em branco/inválido → mensagem → correção)**
- [ ] Nome do perfil: vazio e 101 caracteres (B1).
- [ ] Disciplina: nome, professor e carga vazios; carga "abc" e `0` (B2).
- [ ] Missão: título vazio, título com 151 caracteres, Estudo sem disciplina, data inexistente, data vazia (B3).
- [ ] Evidência vazia (B5).
- [ ] Histórico: intervalo de datas invertido (B7).
- [ ] Nome do perfil vazio na tela Perfil (B9).
- [ ] Em cada caso, mostrou a **mensagem** e **corrigiu** o dado.

**Qualidade da gravação**
- [ ] Nenhuma senha, `config/database.properties` ou dado pessoal apareceu.
- [ ] Áudio claro em todos os blocos; textos legíveis na tela compartilhada.
- [ ] Todos os apresentadores falaram; as trocas foram anunciadas.
- [ ] O arquivo final foi aberto e assistido até o fim antes do envio.
- [ ] `[CONFIRMAR COM O PROFESSOR]` formato, duração e tamanho aceitos para o envio no Moodle (a entrega é feita pela equipe).

---

## Apêndice — Mensagens esperadas (consulta rápida)

| Onde | Situação | Mensagem |
|---|---|---|
| Entrada / Perfil | Nome vazio | Informe o nome do estudante. |
| Entrada / Perfil | Mais de 100 caracteres | Use no máximo 100 caracteres. |
| Entrada | Perfil criado | Perfil de *nome* criado. |
| Disciplina | Nome vazio | Informe o nome da disciplina. |
| Disciplina | Professor vazio | Informe o nome do(a) professor(a). |
| Disciplina | Carga vazia ou com letras | Use apenas números inteiros. |
| Disciplina | Carga ≤ 0 | A carga horária deve ser maior que zero. |
| Disciplina | Excluir com missões | "*nome*" tem *N* missão vinculada / missões vinculadas. Exclua ou mova essas missões antes de excluir a disciplina. |
| Missão | Título vazio | Informe o título da missão. |
| Missão | Título com mais de 150 | Use no máximo 150 caracteres (atual: *N*). |
| Missão | Estudo sem disciplina | Missões de Estudo precisam de uma disciplina. |
| Missão | Data inexistente/ilegível | Data inválida. Escolha no calendário ou use dd/mm/aaaa. |
| Missão | Data vazia | Informe a data do prazo. |
| Missão | Excluir com sessões de foco | Não é possível excluir esta tarefa: existem sessões de foco registradas para ela. |
| Evidência | Campo vazio | Informe um caminho de arquivo ou um link. |
| Conclusão | Resultado | Missão concluída: +*XP* XP · Energia ±*n* (Energia atual: *E*). Você subiu para o nível *N*! |
| Modo Foco | Intervalo invertido | A data final não pode ser anterior à inicial. |
| Modo Foco | Sessão curta descartada | Sessão descartada. Nada foi registrado. |
| Perfil | Excluir com vínculos | Não é possível excluir este usuário: ele ainda possui disciplinas ou tarefas cadastradas. |
