# Golden Raspberry Awards
Aplicação **Spring Boot**, que processa dados de filmes (`movielist.csv`) e calcula os **produtores com o maior e o menor intervalo entre dois prêmios consecutivos**.

## Tecnologias Utilizadas
- Java 17+
- Spring Boot 3+
- Spring Data JPA
- H2 Database
- Maven
- JUnit

## Estrutura do Projeto
```
├── README.md
├── mvnw / mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java
    │   │   └── com
    │   │       └── awards
    │   │           └── awards
    │   │               ├── AwardsApplication.java
    │   │               ├── config
    │   │               │   └── DataLoader.java
    │   │               ├── controller
    │   │               │   └── AwardController.java
    │   │               ├── dto
    │   │               │   ├── IntervalResponse.java
    │   │               │   └── ProducerInterval.java
    │   │               ├── model
    │   │               │   └── Movie.java
    │   │               ├── repository
    │   │               │   └── MovieRepository.java
    │   │               └── service
    │   │                   └── AwardService.java
    │   └── resources
    │       ├── application.properties
    │       ├── movielist.csv
    │       ├── static
    │       └── templates
    └── test
        └── java
            └── com
                └── awards
                    └── awards
                        ├── config
                        │   └── DataLoaderTest.java
                        ├── integration
                        │   └── AwardIntegrationTest.java
                        └── service
                            └── AwardServiceTest.java
```

## Configuração do Banco de Dados (H2)
O projeto usa um banco **H2 em memória**, criado automaticamente na inicialização. O arquivo `movielist.csv` é carregado pela classe `DataLoader.java` ao subir a aplicação. Se o CSV estiver malformado, a aplicação falha no startup com a linha do erro.

Para usar outro CSV (mesmo formato, separado por `;`):
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--awards.csv.location=file:/caminho/movielist.csv
```

**Console do H2 (opcional):**
Se quiser visualizar o banco em tempo real:
- Acesse: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- JDBC URL: `jdbc:h2:mem:moviesdb`
- Usuário: `campos`
- Senha: *mantenha em branco*

---

## Como Executar o Projeto

### 1. Pré-requisitos
- Java 17+ instalado (`JAVA_HOME` apontando para ele)
- Git
- Maven não é necessário: use o Maven Wrapper (`./mvnw`, ou `mvnw.cmd` no Windows)

### 2. Clonar o repositório
```bash
git clone https://github.com/brunocampos01/GoldenRaspberryAwards.git
cd GoldenRaspberryAwards
```

### 3. Rodar a aplicação
```bash
./mvnw spring-boot:run
```

### 4. Acessar a API
GET [http://localhost:8080/awards/intervals](http://localhost:8080/awards/intervals)

Resposta esperada com o `movielist.csv` padrão:
```json
{
  "min": [{ "producer": "Joel Silver", "interval": 1, "previousWin": 1990, "followingWin": 1991 }],
  "max": [{ "producer": "Matthew Vaughn", "interval": 13, "previousWin": 2002, "followingWin": 2015 }]
}
```

## Como Rodar os Testes
- `AwardIntegrationTest`: sobe a aplicação com o `movielist.csv` padrão e compara a resposta de `GET /awards/intervals` com o JSON exato acima.
- `AwardServiceTest`: testa a separação de produtores (`A, B and C`, `A, B, and C`), os empates em `min`/`max` e o caso sem intervalos.
- `DataLoaderTest`: testa o parser do CSV (BOM, CRLF, `winner` vazio) e o fail-fast em linhas inválidas.

Execute os testes com:
```bash
./mvnw test
```

## Notes
- O banco de dados H2 é recriado a cada inicialização, garantindo isolamento nos testes.
- Todos os cálculos são baseados apenas nos filmes com campo winner = yes.
- Produtores separados por `,`, `and` ou `, and` são tratados individualmente.
- Em caso de empate, todos os produtores com o mesmo intervalo são retornados, ordenados por nome.
- Campos vazios no CSV são tratados como winner = no automaticamente.

---

<p  align="center">
	<br/>
	<a href="mailto:brunocampos01@gmail.com" target="_blank"><img src="https://github.com/brunocampos01/brunocampos01/blob/main/images/email.png" width="30">
	</a>
	<a href="https://stackoverflow.com/users/8329698/bruno-campos" target="_blank"><img src="https://github.com/brunocampos01/brunocampos01/blob/main/images/stackoverflow.png" width="30">
	</a>
	<a href="https://www.linkedin.com/in/brunocampos01" target="_blank"><img src="https://github.com/brunocampos01/brunocampos01/blob/main/images/linkedin.png" width="30">
	</a>
