# Publicação do servidor — Render

O código fica no mesmo repositório GitHub das outras fases. Antes de publicar, confirme a presença de `Dockerfile` (sem .txt), `.dockerignore`, `build.gradle`, `gradlew`, `gradle/wrapper/gradle-wrapper.properties` e `src/`.

1. Crie uma instância PostgreSQL no Render. Guarde as credenciais apenas no painel, nunca no Git.
2. Crie um Web Service vinculado ao repositório principal, na branch que contém a Fase 06. Se o caminho real for diferente, ajuste Root Directory.
3. Configure Root Directory: `fases/fase-06-android/servidor`; Runtime: Docker; Dockerfile Path: `./Dockerfile`.
4. Configure as variáveis de ambiente:
   - `DB_URL`: `jdbc:postgresql://HOST:5432/BANCO` (use o host e nome do banco do Render, e os requisitos de TLS da conexão; não use diretamente a URL `postgresql://`).
   - `DB_USER`: usuário do PostgreSQL.
   - `DB_PASSWORD`: senha do PostgreSQL.
   - `MISSAOMARTE_JWT_SEGREDO`: segredo aleatório com pelo menos 32 bytes, armazenado somente como variável de ambiente.
   - `PORT`: fornecida pelo Render; localmente o padrão é 8080.
5. Faça o deploy. O Dockerfile recupera o Wrapper oficial e compila o JAR. A URL HTTPS real será fornecida pelo Render.
6. Valide `/swagger-ui/index.html`, cadastro, login, partidas, histórico e ranking. Não configure `/api/saude` como health check: essa rota não existe no código recuperado. Se necessário, use a verificação padrão de porta TCP.
7. Compile o Android com `-PservidorPadrao=https://URL-REAL` e teste o aplicativo.

O H2 continua sendo o padrão local. O suporte ao PostgreSQL e a configuração Docker foram incluídos, mas o deploy e a persistência remota ainda não foram testados. Não envie pastas `build`, `dados`, `.gradle`, `.env` nem `local.properties` ao GitHub. Em rede não confiável, evite expor o servidor HTTP local; use HTTPS para a publicação. Os planos e limites do Render devem ser confirmados no painel.
