# Checklist de preparação da apresentação online — StudyQuest

Visão única para o dia da gravação. Os detalhes, falas e passos estão em:

- [Roteiro do Vídeo 1 — Demonstração](Roteiro_Video1_Demonstracao.md)
- [Roteiro do Vídeo 2 — Apresentação técnica](Roteiro_Video2_Apresentacao_Tecnica.md)

## 0. Confirmar com o professor

- [ ] A atividade pede **dois vídeos distintos** enviados pelo Moodle. Uma apresentação online ao vivo **não** é
      automaticamente equivalente. Se a equipe quiser apresentar ao vivo, confirmar com o professor se isso substitui os
      dois arquivos.
- [ ] Duração, formato e tamanho aceitos (o texto da atividade não informa).

## 1. Ambiente (computador de quem compartilha a tela)

- [ ] MySQL em execução. No macOS com Homebrew: `brew services start mysql@8.4`.
- [ ] Banco `studyquest` com as tabelas (`sql/01_create_tables.sql`).
- [ ] `config/database.properties` preenchido (nunca abrir na gravação).
- [ ] IntelliJ: *Project Structure > Project > SDK* com um JDK instalado (sem SDK, o projeto não compila).
- [ ] IntelliJ: JUnit 4 no classpath (cursor em `@Test` → *Alt+Enter* → *Add 'JUnit4' to classpath*).
- [ ] Executar `studyquest.view.Aplicacao` e ver a tela de entrada sem erro.
- [ ] Executar os testes sem banco (30) e ver todos verdes.
- [ ] Cliente do banco (DBeaver) conectado **antes** da gravação, com as consultas do debug prontas.

## 2. Reunião

- [ ] Quem opera a tela e a ordem de fala definidos (a divisão dos roteiros é uma sugestão).
- [ ] Microfones testados; quem não fala fica no mudo.
- [ ] Compartilhar a **tela inteira** (os diálogos são janelas separadas).
- [ ] Resolução 1920 × 1080 ou 1366 × 768; fonte do editor ampliada no Vídeo 2.
- [ ] Notificações desligadas; mensageiros, e-mail e abas pessoais fechados.
- [ ] Gravação testada por 30 segundos (imagem, áudio, texto legível).

## 3. Ordem

1. Vídeo 1: abertura → perfis → disciplinas → missões → filtros → evidências → recompensas → Modo Foco → Painel →
   perfil → encerramento.
2. Vídeo 2: abertura → MVC → model → controllers e exceções → DAO/JDBC/Singleton → view → bibliotecas → **debug** →
   testes → divisão de responsabilidades → encerramento.

## 4. Dados demonstrativos

- [ ] Vídeo 1: um **perfil novo por tomada** (dados na seção 2 do roteiro 1).
- [ ] Vídeo 2: perfil `Aluno Debug` com a missão de dificuldade 5 e prazo futuro, mais uma de reserva.
- [ ] Textos de teste (101 e 151 caracteres) prontos para colar.
- [ ] Concluir missão é irreversível: ensaiar com outro perfil. Não apagar dados por SQL.

## 5. Materiais a separar

- [ ] Os dois roteiros (impressos ou em outra tela).
- [ ] Um arquivo qualquer sem dados pessoais para anexar como evidência.
- [ ] Documento de análise (DOCX e PDF) já conferido.
- [ ] Projeto compactado **sem** `config/database.properties`, `.idea/`, `out/`, `build/`, `dist/` e arquivos `._*`.

## 6. Contingência

| Problema | Ação |
|---|---|
| Banco indisponível | Iniciar o MySQL e clicar em *Tentar novamente*. Não abrir o arquivo de configuração na tela. |
| IDE não compila | Conferir SDK e o JAR de `lib/` nas dependências; *Build > Rebuild Project*. |
| Breakpoint não para | Conferir *Mute Breakpoints* e a linha (seção 6.2 do roteiro 2). |
| Queda da reunião ou da gravação | Regravar a partir do início do bloco atual. |
| Dado errado gravado | Usar um perfil novo ou a missão de reserva. |
