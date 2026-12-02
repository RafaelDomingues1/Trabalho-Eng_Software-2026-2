# Trabalho-Eng_Software-2026-2

## CB.01 — Entrar na equipe por código

Para demonstrar localmente com Java 17 e Docker em execução, rode na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

O Spring Boot usa o PostgreSQL do `compose.yaml`. Para usar uma instância PostgreSQL já disponível, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` e defina `SPRING_DOCKER_COMPOSE_ENABLED=false`.

1. Abra `http://127.0.0.1:8080/equipe.html` em dois perfis de navegador ou em uma janela normal e outra privada. Na primeira, entre como `cb01-gerente` e deixe o painel aberto. Na segunda, entre como `cb01-colaborador`. A senha de ambas as contas é `AulaCB01-2026`.
2. Como colaborador, tente `TIME-REVOGADO` para ver a rejeição e use `TIME-101` para ingressar na equipe Plataforma. O painel do gerente consulta a lista a cada segundo e mostra o ingresso sem recarregar a página.
3. Clique em **Sair da equipe** e em **Cancelar** para manter o vínculo. Repita e confirme a saída para remover o colaborador da lista ativa. Use `TIME-202` para ingressar na equipe Produto.

### API e integração

| Requisição | Corpo | Resultado |
| --- | --- | --- |
| `GET /api/equipes/vinculo` | | Vínculo ativo do colaborador ou `204` |
| `POST /api/equipes/vinculo` | `{"codigo":"TIME-101"}` | `201` com equipe e data de início, `400` para código inválido ou revogado, `409` para vínculo ativo |
| `POST /api/equipes/vinculo/{id}/saida` | `{"confirmar":true}` ou `{"confirmar":false}` | `200` com o vínculo. A confirmação preenche `dataTermino`. O ID vem do vínculo consultado ou criado |
| `GET /api/equipes/painel` | | Equipes do gerente autenticado e seus membros ativos |

O controller lê o UUID da sessão do servidor em `EquipeController.CONTA` e envia os dados ao `VinculoEquipeService`. O service verifica o perfil em `ColaboradorRepository` e usa os repositórios de equipe, código e vínculo. Ingresso e saída travam o registro do colaborador durante a transação. A saída mantém a linha de vínculo e preenche a data de término. O Spring inicializa o índice único parcial definido em `db/cb01-indexes.sql` após criar ou atualizar as tabelas. O índice cobre apenas os vínculos ativos.

A tela e a autenticação de demonstração usam os dados de `EquipeDemoSeed`. A integração com o login corporativo do grupo deve gravar o UUID autenticado no atributo de sessão `EquipeController.CONTA` e conectar o login e o logout da tela ao fluxo real. A API devolve `401` sem sessão corporativa e `403` quando o perfil não permite a operação. Equipes e convites fora da demonstração devem ser provisionados pelo fluxo de gestão do grupo.

Para executar os testes, suba um PostgreSQL separado e configure as variáveis de conexão acima apontando para a base de teste, com `SPRING_DOCKER_COMPOSE_ENABLED=false`. Rode `./mvnw test` ou `.\mvnw.cmd test` no Windows. `EquipeControllerTests` cadastra equipes e códigos antes de cada cenário e verifica também a concorrência pela API e o índice diretamente pelo repositório.
