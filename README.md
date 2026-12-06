# Biblioteca API

API REST do Sistema de Empréstimos da Biblioteca do Campus, desenvolvida como mini-projeto final de Tópicos Especiais II (Java + Spring Boot).

A API gerencia **categorias**, **autores**, **livros**, **leitores** (alunos e professores) e **empréstimos**. Os dados ficam em um banco H2 em arquivo, com o schema versionado por migrations do Flyway e o acesso feito com Spring Data JPA.

## Integrantes

- Alexandre Venturini

## Tecnologias

- Java 21
- Spring Boot 4.1.2 (Spring Web MVC, Validation e Data JPA)
- Hibernate ORM 7
- H2 Database (modo arquivo) e H2 Console
- Flyway
- Lombok
- Maven (com Maven Wrapper)

## Como executar

Pré-requisito: JDK 21 instalado (a variável `JAVA_HOME` deve apontar para ele). Não é necessário ter o Maven instalado.

```bash
./mvnw spring-boot:run
```

No Windows (Prompt de Comando ou PowerShell):

```bash
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`.

Na primeira execução o Flyway cria o banco em `./data/biblioteca.mv.db` e aplica as migrations. Nas execuções seguintes os dados continuam lá. Para voltar ao estado inicial, pare a aplicação e apague a pasta `data/`, que está no `.gitignore`.

## Banco de dados

### H2 Console

Com a aplicação rodando, acesse `http://localhost:8080/h2-console` e use:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/biblioteca` |
| User Name | `sa` |
| Password | (vazio) |

### Migrations

O schema é criado **somente** pelo Flyway. O Hibernate roda com `ddl-auto: validate`, ou seja, só confere se as entidades batem com as tabelas e nunca altera o banco.

| Versão | Arquivo | Conteúdo |
|---|---|---|
| V1 | `V1__criar_tabelas.sql` | tabelas `categoria`, `autor`, `livro`, `livro_autor`, `leitor` e `emprestimo`, com PKs, FKs, UNIQUE, CHECK e índices nomeados |
| V2 | `V2__dados_iniciais.sql` | dados iniciais (abaixo) |
| V3 | `V3__adicionar_telefone_leitor.sql` | `ALTER TABLE leitor ADD COLUMN telefone`, refletido na entidade `Leitor` e nos DTOs |

### Dados iniciais (V2)

| Recurso | Dados |
|---|---|
| Categorias | Programação, Engenharia de Software, Algoritmos |
| Autores | Robert C. Martin, Martin Fowler, Eric Evans, Kent Beck, Aditya Y. Bhargava |
| Livros | 1 - Código Limpo, 2 - Domain-Driven Design, 3 - Refatoração, 4 - Arquitetura Limpa, 5 - Entendendo Algoritmos, 6 - TDD |
| Leitores | 1 - Carlos Pereira (PROFESSOR), 2 - Ana Souza (ALUNO), 3 - Mariana Lima (PROFESSOR), 4 - João Oliveira (ALUNO) |
| Empréstimos | 1 - Refatoração para Carlos, **ativo e atrasado**; 2 - Código Limpo para Ana, devolvido com multa; 3 - Entendendo Algoritmos para João, ativo no prazo; 4 - Código Limpo para Mariana, devolvido sem multa |

As datas dos empréstimos são relativas a `CURRENT_DATE`, então o empréstimo do Carlos continua atrasado em qualquer dia em que o banco for criado. Isso permite testar o bloqueio por atraso, a multa e o relatório de atrasados sem esperar dias.

## Endpoints

### Categorias e autores

| Método | URI | Descrição | Sucesso |
|---|---|---|---|
| POST | /categorias | cadastra uma categoria | 201 + Location |
| GET | /categorias | lista categorias (paginado) | 200 |
| DELETE | /categorias/{id} | remove uma categoria sem livros | 204 |
| POST | /autores | cadastra um autor | 201 + Location |
| GET | /autores | lista autores (paginado); filtro opcional `?nome=` | 200 |

### Livros

| Método | URI | Descrição | Sucesso |
|---|---|---|---|
| POST | /livros | cadastra um livro com categoria e autores | 201 + Location |
| GET | /livros | lista livros (paginado); filtros opcionais `?titulo=`, `?autor=`, `?categoriaId=` e `?disponivel=` | 200 |
| GET | /livros/{id} | detalha um livro com categoria e autores | 200 |
| PUT | /livros/{id} | atualiza um livro | 200 |
| DELETE | /livros/{id} | remove um livro | 204 |

### Leitores

| Método | URI | Descrição | Sucesso |
|---|---|---|---|
| POST | /leitores | cadastra um leitor com endereço | 201 + Location |
| GET | /leitores | lista leitores (paginado); filtros opcionais `?nome=` e `?tipo=` | 200 |
| GET | /leitores/{id} | busca um leitor | 200 |
| PUT | /leitores/{id} | atualiza um leitor | 200 |
| DELETE | /leitores/{id} | remove um leitor | 204 |

### Empréstimos e relatório

| Método | URI | Descrição | Sucesso |
|---|---|---|---|
| POST | /emprestimos | realiza um empréstimo | 201 + Location |
| GET | /emprestimos | lista empréstimos (paginado); filtros opcionais `?leitorId=` e `?status=` (`ATIVO` ou `DEVOLVIDO`) | 200 |
| GET | /emprestimos/{id} | busca um empréstimo | 200 |
| POST | /emprestimos/{id}/devolucao | registra a devolução e calcula a multa | 200 |
| GET | /emprestimos/atrasados | lista os empréstimos ativos com prazo vencido (paginado) | 200 |
| GET | /relatorios/livros-mais-emprestados | ranking dos livros mais emprestados; `?limite=` de 1 a 50, padrão 5 | 200 |

### Paginação e ordenação

Toda listagem aceita `?page=`, `?size=` e `?sort=campo,asc|desc`. O tamanho padrão é 10 e o máximo é 50 (`spring.data.web.pageable.max-page-size`): um `?size=100` é reduzido para 50. Ordenar por um campo que não existe responde 400.

| Listagem | Ordenação padrão |
|---|---|
| /categorias, /autores, /leitores | `nome` |
| /livros | `titulo` |
| /emprestimos | `dataEmprestimo` desc |
| /emprestimos/atrasados | `dataPrevistaDevolucao` |

As listagens devolvem um `PagedModel`:

```http
GET /livros?categoriaId=2&disponivel=true&size=2
```

```json
{
  "content": [
    {
      "id": 4,
      "titulo": "Arquitetura Limpa",
      "isbn": "9788550804606",
      "categoria": "Engenharia de Software",
      "autores": ["Robert C. Martin"],
      "quantidadeTotal": 1,
      "quantidadeDisponivel": 1
    },
    {
      "id": 2,
      "titulo": "Domain-Driven Design",
      "isbn": "9788550800653",
      "categoria": "Engenharia de Software",
      "autores": ["Eric Evans"],
      "quantidadeTotal": 2,
      "quantidadeDisponivel": 2
    }
  ],
  "page": { "size": 2, "number": 0, "totalElements": 2, "totalPages": 1 }
}
```

### Exemplo de empréstimo

```http
POST /emprestimos
Content-Type: application/json

{ "livroId": 4, "leitorId": 2 }
```

```http
HTTP/1.1 201
Location: http://localhost:8080/emprestimos/5

{
  "id": 5,
  "livroId": 4,
  "titulo": "Arquitetura Limpa",
  "leitorId": 2,
  "leitor": "Ana Souza",
  "dataEmprestimo": "2026-12-06",
  "dataPrevistaDevolucao": "2026-12-13",
  "dataDevolucao": null,
  "multa": 0.00,
  "status": "ATIVO"
}
```

## Regras de negócio

| Código | Regra | Se violada |
|---|---|---|
| RN01 | O ISBN não pode se repetir entre livros | 409 |
| RN02 | O e-mail não pode se repetir entre leitores (sem diferenciar maiúsculas) | 409 |
| RN03 | Só há empréstimo se o livro tiver exemplar disponível | 409 |
| RN04 | Limite de empréstimos ativos por leitor: ALUNO 3, PROFESSOR 5 | 409 |
| RN05 | Leitor com algum empréstimo atrasado não pode fazer novo empréstimo | 409 |
| RN06 | Prazo de devolução: ALUNO 7 dias, PROFESSOR 14 dias | — |
| RN07 | Multa na devolução = dias de atraso × valor diário (ALUNO R$ 1,00; PROFESSOR R$ 0,50) | — |
| RN08 | Um empréstimo já devolvido não pode ser devolvido de novo | 409 |
| RN09 | Livro ou leitor com empréstimo ativo não pode ser removido | 409 |
| RN10 | Recurso inexistente (categoria, autor, livro, leitor ou empréstimo) | 404 |
| RN11 | O nome da categoria não se repete; categoria com livros não pode ser removida | 409 |
| RN12 | Livro precisa de categoria e de pelo menos um autor (400), e ambos precisam existir (404) | 400 / 404 |
| RN13 | A nova `quantidadeTotal` de um livro não pode ser menor que os exemplares emprestados no momento | 409 |
| RN14 | Dois empréstimos simultâneos do último exemplar: só um é gravado, graças ao `@Version` do livro | 409 |

Os valores de prazo, limite e multa ficam no `application.yml` e podem ser sobrescritos por variáveis de ambiente:

```yaml
biblioteca:
  politicas:
    aluno:
      prazo-dias: ${POLITICA_ALUNO_PRAZO_DIAS:7}
      limite-emprestimos: ${POLITICA_ALUNO_LIMITE_EMPRESTIMOS:3}
      multa-diaria: ${POLITICA_ALUNO_MULTA_DIARIA:1.00}
    professor:
      prazo-dias: ${POLITICA_PROFESSOR_PRAZO_DIAS:14}
      limite-emprestimos: ${POLITICA_PROFESSOR_LIMITE_EMPRESTIMOS:5}
      multa-diaria: ${POLITICA_PROFESSOR_MULTA_DIARIA:0.50}
  relatorios:
    limite-padrao: ${RELATORIO_LIMITE_PADRAO:5}
```

## Respostas de erro

Todos os erros seguem o formato `ProblemDetail` (RFC 9457), com `Content-Type: application/problem+json`, e são tratados por um único `@RestControllerAdvice` que estende `ResponseEntityExceptionHandler`.

| Situação | Status | Título |
|---|---|---|
| Campo do corpo inválido | 400 | Erro de validação (com o mapa `erros`) |
| Parâmetro inválido (`?limite=0`, `?status=PERDIDO`) | 400 | Erro de validação |
| Valor que não converte (`/livros/abc`) | 400 | Parâmetro inválido |
| Ordenação por campo inexistente | 400 | Ordenação inválida |
| Recurso não encontrado | 404 | Not Found |
| Regra de negócio violada | 409 | Conflict |
| `DataIntegrityViolationException` (constraint do banco) | 409 | Conflito de dados, com mensagem genérica |
| `ObjectOptimisticLockingFailureException` (`@Version`) | 409 | Conflito de concorrência |

```json
{
  "title": "Erro de validação",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos",
  "instance": "/livros",
  "erros": {
    "isbn": "O ISBN deve ter 13 dígitos",
    "quantidadeTotal": "A quantidade deve ser maior que zero"
  }
}
```

## Collection do Postman

O arquivo `postman/biblioteca.postman_collection.json` traz requisições de sucesso, de paginação e filtros e de erro (400, 404 e 409), cada uma com um teste do status esperado.

Para usar: no Postman, **Import** → selecione o arquivo. A variável `baseUrl` já vem como `http://localhost:8080`. Apague a pasta `data/`, suba a aplicação e execute as requisições na ordem (ou pelo **Run collection**), pois elas partem dos dados da V2.

## Estrutura do projeto

```
src/main/java/com/example/biblioteca_api/
├── config/        bean Clock
├── controller/    endpoints REST
├── dto/           records de entrada (Request), saída (Response), filtros e projeção do relatório
├── exception/     exceções de domínio e tratador global de erros
├── model/         entidades JPA, Endereco (@Embeddable) e enums
├── repository/    interfaces Spring Data JPA e Specifications
└── service/       regras de negócio
    └── politica/  políticas de empréstimo por tipo de leitor (Strategy)
src/main/resources/
├── application.yml
└── db/migration/  migrations V1, V2 e V3 do Flyway
```

## Principais decisões de projeto

- **Camadas:** Controller → Service → Repository. Os controllers só traduzem HTTP e delegam; as regras de negócio ficam nos services, que também montam os DTOs. As entidades nunca são expostas na API.
- **Schema só pelo Flyway:** `ddl-auto: validate` garante que as entidades batem com o banco sem que o Hibernate altere nada. Toda mudança de schema vira uma nova migration, como a V3.
- **Constraints no banco:** além das validações da API, o banco tem UNIQUE (ISBN, e-mail, nome da categoria), FKs e CHECKs (quantidade disponível entre 0 e o total, multa não negativa, status e tipo válidos). Se algo escapar da validação, o banco recusa, e o advice responde 409 com mensagem genérica.
- **Entidades:** `@Getter`, `@Setter` e `@NoArgsConstructor` do Lombok, sem `@Data`, para não gerar `equals`, `hashCode` e `toString` que percorrem relacionamentos LAZY.
- **Relacionamentos todos LAZY:** `Livro` → `Categoria` (`@ManyToOne`), `Livro` ↔ `Autor` (`@ManyToMany` com a tabela `livro_autor`), `Emprestimo` → `Livro` e `Leitor` (`@ManyToOne`). Nada é carregado sem necessidade.
- **Sem N+1:**
  - a listagem de empréstimos usa `@EntityGraph(attributePaths = {"livro", "leitor"})` e sai em **uma** query com JOIN;
  - a listagem de livros usa `@EntityGraph` para a categoria e `hibernate.default_batch_fetch_size` para os autores, que vêm em uma única query com `IN`. Isso evita o `JOIN FETCH` de coleção, que faria o Hibernate paginar em memória.
- **Endereço como `@Embeddable`:** `Endereco` não tem tabela nem id próprios; suas colunas ficam na tabela `leitor`.
- **Enums com `EnumType.STRING`:** `TipoLeitor` e `StatusEmprestimo` são gravados pelo nome, então reordenar o enum não corrompe os dados.
- **Status do empréstimo:** o banco guarda só `ATIVO` ou `DEVOLVIDO`. O atraso é calculado na hora, comparando a data prevista com a data atual, para nunca ficar desatualizado.
- **Estoque com `@Version`:** `quantidadeDisponivel` é gravada no livro. O empréstimo baixa e a devolução repõe o exemplar na mesma transação, por dirty checking. O `@Version` faz o `UPDATE` sair com `where id=? and versao=?`. Em dois empréstimos simultâneos do último exemplar, o segundo falha com `ObjectOptimisticLockingFailureException` e sofre rollback (RN14).
- **Transações:** cada service tem `@Transactional(readOnly = true)` na classe e `@Transactional` nos métodos de escrita. `open-in-view: false`, então nenhuma consulta acontece fora do service.
- **Filtros com Specifications:** livros, leitores e empréstimos montam uma lista só com os filtros informados e juntam com `Specification.allOf`. Um filtro vazio não entra na consulta.
- **Paginação:** todas as listagens recebem `Pageable` com `@PageableDefault` e devolvem `PagedModel`, que tem formato JSON estável. O tamanho máximo de página é limitado por configuração.
- **Relatório com JPQL:** `@Query` com `select new ...LivroRanking(l.id, l.titulo, count(e))`, `group by` e `order by count(e) desc`. A projeção vai direto para o DTO, sem carregar entidades, e o `limite` vira um `PageRequest`.
- **Strategy por tipo de leitor:** a interface `PoliticaEmprestimo` tem uma implementação para ALUNO e outra para PROFESSOR. O Spring injeta todas em uma lista, que o `EmprestimoService` transforma em um `Map<TipoLeitor, PoliticaEmprestimo>`. Não há `if` nem `switch` sobre o tipo do leitor; um novo tipo exige apenas uma nova classe.
- **Sem números mágicos:** limites e valores vêm de constantes nomeadas ou do `application.yml`, sempre com `${VARIAVEL:padrao}` para poderem ser trocados por variável de ambiente.
- **Datas com `Clock`:** um bean `Clock` (fuso `America/Sao_Paulo`) é injetado onde há datas; o código nunca chama `LocalDate.now()` sem argumento.
- **Multa com `BigDecimal`:** valores monetários com duas casas decimais, sem erros de arredondamento de `double`.
