# Sistema de Matrículas

Laboratório 03 da disciplina de Desenvolvimento e Integração de Aplicações Web (DIAW) — Engenharia de Software, PUC Minas.

Sistema de matrículas para uma universidade: a secretaria monta o currículo de cada semestre, os alunos se matriculam durante o período de matrículas, os professores consultam seus alunos e o sistema de cobranças recebe o valor devido por cada aluno.

## Stack

| Camada         | Tecnologia                                                             |
| -------------- | ---------------------------------------------------------------------- |
| Linguagem      | Java (JDK 25)                                                          |
| Back-end       | Spring Boot 4.0.x, Spring Security (JWT), Spring Data MongoDB          |
| Build          | Apache Maven                                                           |
| Front-end      | React + Vite                                                           |
| Banco de dados | MongoDB Atlas                                                          |
| Autenticação | Login e senha obrigatórios (senhas com BCrypt, sessão por token JWT) |

## Como executar

### 1. Banco de dados (MongoDB Atlas)

1. Crie um cluster gratuito no [MongoDB Atlas](https://www.mongodb.com/atlas), um usuário de banco e libere o seu IP em *Network Access*.
2. Copie a string de conexão (`mongodb+srv://usuario:senha@cluster.../matriculas`). Inclua o nome do banco (`matriculas`) no final.

### 2. Back-end

```bash
cd backend
export MONGODB_URI="mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas"
export JWT_SEGREDO="um-segredo-aleatorio-com-pelo-menos-32-caracteres"
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução, com o banco vazio, são criados dados de exemplo (veja abaixo). Para desligar isso, use `app.seed.ativo=false`.

> Nunca grave a string de conexão nem o segredo do JWT no repositório. Use variáveis de ambiente.

### 3. Front-end

```bash
cd frontend
cp .env.example .env   # ajuste VITE_API_URL se necessário
npm install
npm run dev
```

Acesse `http://localhost:5173`.

### Usuários de exemplo

| Perfil     | Usuário       | Senha             |
| ---------- | -------------- | ----------------- |
| Secretaria | `secretaria` | `secretaria123` |
| Professor  | `professor`  | `professor123`  |
| Aluno      | `aluno`      | `aluno123`      |

Troque essas senhas antes de publicar o sistema em qualquer ambiente real.

## Modelo de análise

### Atores

- **Aluno**: consulta as disciplinas do seu curso, se matricula, cancela matrículas e vê a cobrança do semestre.
- **Professor**: consulta os alunos matriculados nas suas disciplinas.
- **Secretaria**: mantém cursos, semestres, disciplinas, professores e alunos, e encerra o período de matrículas.
- **Sistema de cobranças** (ator externo): recebe o que cada aluno deve pagar no semestre.

### Diagrama de casos de uso

```mermaid
flowchart LR
    aluno([Aluno])
    prof([Professor])
    sec([Secretaria])
    cob([Sistema de Cobranças])

    subgraph Sistema de Matrículas
        uc1(Autenticar-se)
        uc2(Matricular-se em disciplina)
        uc3(Cancelar matrícula)
        uc4(Consultar cobrança do semestre)
        uc5(Consultar alunos da disciplina)
        uc6(Gerenciar cursos)
        uc7(Gerenciar semestres e período de matrículas)
        uc8(Gerenciar disciplinas)
        uc9(Gerenciar professores)
        uc10(Gerenciar alunos)
        uc11(Encerrar matrículas do semestre)
        uc12(Notificar cobrança)
    end

    aluno --- uc1
    aluno --- uc2
    aluno --- uc3
    aluno --- uc4
    prof --- uc1
    prof --- uc5
    sec --- uc1
    sec --- uc6
    sec --- uc7
    sec --- uc8
    sec --- uc9
    sec --- uc10
    sec --- uc11
    sec --- uc5
    uc2 -. inclui .-> uc12
    uc3 -. inclui .-> uc12
    uc11 -. inclui .-> uc12
    uc12 --- cob
```

### Histórias de usuário

**Autenticação**

- **US01** — Como usuário (aluno, professor ou secretaria), quero entrar com meu login e senha para acessar apenas as funções do meu perfil.
  - Critérios: senha incorreta ou usuário inexistente exibe "Usuário ou senha inválidos"; cada perfil só acessa as telas e rotas do próprio perfil.

**Aluno**

- **US02** — Como aluno, quero ver as disciplinas ofertadas no semestre para o meu curso, com professor e vagas ocupadas, para escolher onde me matricular.
- **US03** — Como aluno, quero me matricular em até 4 disciplinas obrigatórias e até 2 optativas por semestre.
  - Critérios: só é possível dentro do período de matrículas; não é possível se matricular duas vezes na mesma disciplina; ao passar do limite do tipo, o sistema recusa e informa o motivo.
- **US04** — Como aluno, quero cancelar uma matrícula feita anteriormente enquanto o período de matrículas estiver aberto.
- **US05** — Como aluno, quero ver o valor que serei cobrado no semestre, calculado pelos créditos das disciplinas em que estou matriculado.
  - Critérios: disciplinas canceladas por falta de alunos não entram no valor; o valor é recalculado a cada matrícula, cancelamento ou encerramento do período.

**Professor**

- **US06** — Como professor, quero ver a lista de alunos matriculados em cada uma das minhas disciplinas.
  - Critérios: só vejo disciplinas em que sou o professor responsável.

**Secretaria**

- **US07** — Como secretaria, quero cadastrar, editar e excluir cursos (nome e número de créditos).
- **US08** — Como secretaria, quero criar o semestre e definir as datas de início e fim do período de matrículas.
- **US09** — Como secretaria, quero cadastrar as disciplinas de cada semestre, vinculando curso e professor.
- **US10** — Como secretaria, quero cadastrar, editar e excluir professores e alunos, definindo login e senha iniciais.
- **US11** — Como secretaria, quero encerrar o período de matrículas de um semestre.
  - Critérios: disciplinas com pelo menos 3 alunos ficam **ativas**; as demais ficam **canceladas**; a cobrança dos alunos afetados é recalculada.

**Regras de negócio**

| Código | Regra                                                                                                        |
| ------- | ------------------------------------------------------------------------------------------------------------ |
| RN01    | Cada aluno pode ter até 4 matrículas obrigatórias e até 2 optativas por semestre.                        |
| RN02    | Matrículas e cancelamentos só ocorrem dentro do período definido para o semestre.                         |
| RN03    | Uma disciplina aceita no máximo 60 alunos; ao atingir esse número, as matrículas nela se encerram.        |
| RN04    | Ao fim do período, a disciplina só é ativada se tiver pelo menos 3 alunos; caso contrário, é cancelada. |
| RN05    | A cada alteração nas matrículas do aluno, o registro de cobrança do semestre é atualizado.              |
| RN06    | Todo usuário possui senha, validada no login. Senhas são armazenadas com hash BCrypt.                      |

## Projeto estrutural

### Diagrama de classes

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senhaHash
        -Perfil perfil
        -boolean ativo
    }
    class Aluno {
        -String numeroMatricula
        -String cursoId
    }
    class Professor {
        -String departamento
    }
    class Secretaria
    class Curso {
        -String id
        -String nome
        -int creditos
    }
    class Semestre {
        -String id
        -String rotulo
        -LocalDate inicioMatricula
        -LocalDate fimMatricula
        -boolean matriculasEncerradas
        +periodoAberto(LocalDate) boolean
    }
    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -StatusDisciplina status
        +inscricoesEncerradas(long) boolean
        +atingiuMinimo(long) boolean
    }
    class Matricula {
        -String id
        -TipoMatricula tipo
        -StatusMatricula status
        -Instant dataHora
        -String motivoCancelamento
        +estaAtiva() boolean
        +cancelar(String) void
    }
    class Cobranca {
        -String id
        -List~String~ disciplinaIds
        -int totalCreditos
        -BigDecimal valorTotal
        -Instant atualizadoEm
    }
    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }
    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Curso "1" --> "*" Aluno : cursoId
    Curso "1" --> "*" Disciplina : cursoId
    Semestre "1" --> "*" Disciplina : semestreId
    Professor "1" --> "*" Disciplina : professorId
    Aluno "1" --> "*" Matricula : alunoId
    Disciplina "1" --> "*" Matricula : disciplinaId
    Aluno "1" --> "*" Cobranca : alunoId
    Semestre "1" --> "*" Cobranca : semestreId
```

As associações são guardadas por identificador (`cursoId`, `semestreId` etc.), que é o jeito natural de relacionar documentos no MongoDB. As entidades de usuário compartilham a coleção `usuarios`.

### Arquitetura

```
frontend (React + Vite)  ──HTTP/JSON + JWT──▶  backend (Spring Boot)  ──▶  MongoDB Atlas
                                                 controller → service → repository
```

| Pacote (`br.pucminas.matriculas`) | Responsabilidade                                                                                                                                                                  |
| ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `model`                           | Entidades e enums do domínio, com as regras que dependem só do próprio objeto.                                                                                                 |
| `repository`                      | Interfaces Spring Data MongoDB.                                                                                                                                                   |
| `service`                         | Regras de negócio: `MatriculaService` (RN01–RN03), `SemestreService` (RN04), `CobrancaService` (RN05), `AuthService` (RN06), `DisciplinaService`, `UsuarioService`. |
| `controller`                      | API REST separada por perfil: `/api/aluno`, `/api/professor`, `/api/secretaria`, `/api/auth`.                                                                             |
| `dto`                             | Objetos de entrada e saída da API.                                                                                                                                               |
| `config`                          | Segurança (JWT, CORS), relógio e carga inicial de dados.                                                                                                                        |
| `exception`                       | Exceções de domínio e tratamento global de erros.                                                                                                                              |

### Principais endpoints

| Método | Rota                                                                  | Perfil     | Descrição                             |
| ------- | --------------------------------------------------------------------- | ---------- | --------------------------------------- |
| POST    | `/api/auth/login`                                                   | público   | Autentica e devolve o token.            |
| GET     | `/api/aluno/disciplinas?semestreId=`                                | aluno      | Disciplinas do curso do aluno.          |
| POST    | `/api/aluno/matriculas`                                             | aluno      | Matricula (`disciplinaId`, `tipo`). |
| DELETE  | `/api/aluno/matriculas/{id}`                                        | aluno      | Cancela matrícula.                     |
| GET     | `/api/aluno/cobranca?semestreId=`                                   | aluno      | Valor devido no semestre.               |
| GET     | `/api/professor/disciplinas/{id}/alunos`                            | professor  | Alunos da disciplina.                   |
| POST    | `/api/secretaria/semestres/{id}/encerrar`                           | secretaria | Ativa ou cancela as disciplinas.        |
| CRUD    | `/api/secretaria/{cursos,semestres,disciplinas,professores,alunos}` | secretaria | Cadastros.                              |

## Integração com o sistema de cobranças

O requisito diz que o sistema de cobranças é notificado quando o aluno se inscreve. Neste protótipo, a notificação é representada pela coleção `cobrancas`: a cada matrícula, cancelamento ou encerramento do período, o `CobrancaService` recalcula o registro do aluno (disciplinas válidas, total de créditos e valor, a `matriculas.valor-por-credito` por crédito). Um sistema de cobranças real consumiria essa coleção ou receberia o mesmo registro por chamada HTTP; essa troca fica isolada no `CobrancaService`.

## Histórico dos modelos

Os diagramas ficam neste README e evoluem junto com o código. Alterações feitas no modelo durante o desenvolvimento devem ser registradas aqui:

| Versão | Mudança                                                                    |
| ------- | --------------------------------------------------------------------------- |
| 1.0     | Modelo inicial: casos de uso, histórias de usuário e diagrama de classes. |
