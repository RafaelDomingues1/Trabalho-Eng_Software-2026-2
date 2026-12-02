# STime NOW

Projeto da disciplina de Engenharia de Software (2026.2). O STime NOW reúne fluxos de vínculo por código em dois contextos. Na área familiar, um filho entra na família e o responsável consulta seus membros. Na área de equipes, um colaborador entra ou sai de uma equipe e o gerente acompanha os membros ativos.

## Funcionalidades disponíveis

| Área | O que já funciona |
| --- | --- |
| Família (F.01) | Ingresso com código e nome, vínculo associado ao navegador e painel da família protegido pelo login do responsável. |
| Equipes (CB.01) | Ingresso com convite ativo, consulta do próprio vínculo, saída com confirmação ou cancelamento e painel de membros ativos por gerente. A saída preserva o histórico e permite um novo ingresso. |
| Registros de uso | Entidades e dados de exemplo para colaboradores, programas e intervalos de uso. Ainda não há rotas HTTP para consultar ou registrar uso. |

A área de equipes usa login de demonstração. O login corporativo definitivo e a gestão de equipes e convites ainda precisam ser integrados.

## Tecnologias e estrutura

- Java 17, Spring Boot 4.2.0, Spring MVC e Jakarta Validation.
- Spring Data JPA, Hibernate e PostgreSQL.
- HTML, CSS e JavaScript servidos pela própria aplicação.
- Maven Wrapper, Docker Compose, JUnit e MockMvc.

| Caminho | Conteúdo |
| --- | --- |
| `src/main/java/com/example/Stimenow/Controllers` e `DTO` | Rotas HTTP e dados de entrada e saída. |
| `src/main/java/com/example/Stimenow/Services` | Regras de negócio e transações. |
| `src/main/java/com/example/Stimenow/Entities`, `Repositories` e `Enums` | Modelo persistido, consultas e perfis de acesso. |
| `src/main/java/com/example/Stimenow/Seed` | Dados iniciais e contas e convites do perfil `demo`. |
| `src/main/resources/static` e `db` | Interfaces web e SQL dos índices de vínculo de equipe. |
| `src/test/java/com/example/Stimenow` | Testes de inicialização, autorização e fluxos das equipes. |

No ingresso em uma equipe, o controller obtém a identidade pela sessão e o service verifica o perfil, o vínculo atual e o convite dentro de uma transação. O service bloqueia a linha do colaborador durante ingresso e saída. Um índice único parcial no PostgreSQL também impede que a mesma pessoa tenha dois vínculos com `data_termino` vazia.

## Executar localmente

Na pasta que contém `pom.xml`, use o JDK 17 e deixe o Docker com Compose disponível. O Maven Wrapper baixa a distribuição do Maven e as dependências na primeira execução.

**Windows (PowerShell)**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

**Linux ou macOS**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

O Spring Boot usa o PostgreSQL definido no [compose.yaml](compose.yaml), publicado na porta `5433`. O Hibernate cria ou atualiza as tabelas, e o script `db/cb01-indexes.sql` aplica os índices da CB.01.

| Tela | Endereço local |
| --- | --- |
| Área familiar | `http://127.0.0.1:8080/` |
| Área de equipes | `http://127.0.0.1:8080/equipe.html` |

### Usar um PostgreSQL já disponível

Crie uma base vazia para o projeto e forneça os dados da conexão pelas variáveis abaixo. Execute o mesmo comando de inicialização no terminal em que configurou as variáveis.

| Variável | Exemplo |
| --- | --- |
| `SPRING_DOCKER_COMPOSE_ENABLED` | `false` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://127.0.0.1:5432/stime_db` |
| `SPRING_DATASOURCE_USERNAME` | `stime_user` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do usuário da base local |

## Demonstrar os fluxos

O perfil `demo` cadastra as contas e os códigos abaixo. Use duas sessões do navegador, como uma janela normal e uma privada, para acompanhar o membro e o painel ao mesmo tempo.

| Área | Conta e senha de demonstração | Códigos |
| --- | --- | --- |
| Família Oliveira | `oliveira` / `AulaF01-2026` | `CASA-724` |
| Família Lima | `lima` / `AulaF01-2026` | `LIMA-285` |
| Equipes Plataforma e Produto | `cb01-gerente` e `cb01-colaborador`, ambas com `AulaCB01-2026` | `TIME-101` para Plataforma e `TIME-202` para Produto |

- **Família.** Na tela do filho, informe um nome e `CASA-724`. Na outra sessão, entre como `oliveira` para ver o membro. Use `ANTIGO-1` em um navegador ainda sem vínculo para demonstrar um convite expirado.
- **Equipes.** Entre como gerente e deixe o painel aberto. Na outra sessão, entre como colaborador, tente `TIME-REVOGADO` e depois use `TIME-101`. O painel consulta a lista ativa a cada segundo. Cancele uma saída, confirme a seguinte e use `TIME-202` para ingressar em Produto.

## Executar os testes

Configure as variáveis de conexão acima apontando para uma **base PostgreSQL de teste** e mantenha `SPRING_DOCKER_COMPOSE_ENABLED=false`. Rode `.\mvnw.cmd test` no Windows ou `./mvnw test` no Linux e no macOS.

Os testes cobrem a inicialização, as permissões do painel familiar e os fluxos de equipe. A suíte da CB.01 verifica também dois ingressos simultâneos e a restrição de vínculo ativo diretamente no banco.

## Documentação da API

A API local usa o endereço base `http://127.0.0.1:8080`. Envie `Content-Type: application/json` nos `POST`. Para logout, envie `{}`. Uma resposta `204` vem sem corpo. Nos erros de negócio tratados pelos controllers, o corpo costuma conter `{"mensagem":"..."}`. Erros do próprio Spring, como JSON malformado, podem vir em outro formato.

Os logins usam o cookie de sessão `JSESSIONID`. Clientes HTTP devem guardar os cookies retornados e reenviá-los nas próximas requisições. O fluxo do filho usa também `stime_dispositivo`, emitido ao consultar o vínculo. Use a mesma sessão HTTP no `GET` e no `POST` desse fluxo.

### Família

| Método e rota | Acesso e corpo | Respostas |
| --- | --- | --- |
| `GET /api/vinculo` | Público. Emite `stime_dispositivo` se o cookie ainda não existir. | `200` com o vínculo familiar ou `null` quando o dispositivo ainda estiver sem vínculo. |
| `POST /api/vinculo` | Exige `stime_dispositivo`. Corpo `{"codigo":"CASA-724","nome":"Lia"}`. Código até 32 caracteres e nome até 50, ambos obrigatórios. | `201` com o vínculo, `400` para entrada inválida ou cookie ausente, `409` para dispositivo já vinculado ou nome em uso na família, `422` para código inexistente ou expirado. |
| `POST /api/responsavel/login` | Corpo `{"usuario":"oliveira","senha":"AulaF01-2026"}`. Campos obrigatórios, com até 100 e 72 caracteres, respectivamente. | `204` com abertura de sessão, `400` para entrada inválida ou `401` para credenciais incorretas. |
| `GET /api/responsavel/painel` | Exige sessão de responsável. | `200` com a família da conta e os nomes dos filhos, `401` sem login ou `403` se o acesso for identificado apenas como perfil de filho. |
| `POST /api/responsavel/logout` | Corpo `{}`. Invalida a sessão HTTP atual, se existir. | `204`. |

O ingresso retorna um vínculo familiar neste formato.

```json
{
  "id": "c8792061-35d0-4bb7-b7dd-57c3fa0db0a1",
  "nome": "Lia",
  "familia": "Família Oliveira",
  "perfil": "FILHO"
}
```

O painel retorna `{"familia":"Família Oliveira","membros":["Lia"]}`. Quando a família estiver vazia, `membros` será `[]`.

### Equipes

As rotas de equipe usam a identidade corporativa guardada no servidor. Para futuras integrações, o controller lê o UUID autenticado do atributo de sessão `EquipeController.CONTA` (`contaCorporativaId`).

| Método e rota | Perfil e corpo | Respostas |
| --- | --- | --- |
| `GET /api/equipes/vinculo` | `COLABORADOR`. | `200` com o próprio vínculo ativo ou `204` se estiver sem vínculo. |
| `POST /api/equipes/vinculo` | `COLABORADOR`. Corpo `{"codigo":"TIME-101"}`. O código é obrigatório e tem até 64 caracteres. | `201` com o vínculo criado, `400` para entrada inválida ou código inexistente ou revogado, `409` se já houver vínculo ativo. |
| `POST /api/equipes/vinculo/{id}/saida` | `COLABORADOR`. Use o UUID do vínculo. Corpo `{"confirmar":true}` para sair ou `{"confirmar":false}` para cancelar. | `200` com o vínculo, `400` para parâmetro ou corpo inválido, `409` se o vínculo informado não for o vínculo ativo da conta. |
| `GET /api/equipes/painel` | `GERENTE`. | `200` com a lista de equipes do gerente e seus membros ativos. |

As quatro rotas devolvem `401` quando falta uma sessão corporativa válida e `403` quando a conta tem um perfil diferente do exigido.

Um vínculo ativo de equipe tem o seguinte formato.

```json
{
  "id": "f79cdb52-f45e-46ae-96d9-6191650ccdf2",
  "equipeId": "4a991934-7138-409f-b475-b4dbcc23cdb3",
  "equipe": "Plataforma",
  "dataInicio": "2026-12-02T18:30:00Z",
  "dataTermino": null
}
```

Ao confirmar a saída, `dataTermino` passa a conter o instante do encerramento. O painel do gerente devolve uma lista de objetos com `id` da equipe, `equipe` e `membros`. Cada membro contém `id` do colaborador, `nome` e `dataInicio`. Equipes sem membros ativos têm `membros: []`. Gerentes sem equipes recebem `[]`.

### Login de equipes no perfil `demo`

| Método e rota | Corpo | Respostas |
| --- | --- | --- |
| `POST /api/equipes/demo/login` | `{"usuario":"cb01-colaborador","senha":"AulaCB01-2026"}`. Usuário e senha são obrigatórios, com até 100 e 72 caracteres, respectivamente. | `200` com abertura de sessão e `{"perfil":"COLABORADOR"}` ou `{"perfil":"GERENTE"}`, `400` para entrada inválida, `401` para credenciais incorretas. |
| `POST /api/equipes/demo/logout` | `{}`. Remove o acesso corporativo da sessão atual, se existir. | `204`. |