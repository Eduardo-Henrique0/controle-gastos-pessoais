# Controle de Gastos Pessoais

Aplicação desktop em Java para controle de gastos pessoais com salvamento em banco de dados SQLite.

**Autor:** Eduardo Henrique Dos Santos  
**Disciplina:** Programação de Sistemas Distribuídos  
**Ferramenta IA utilizada:** Claude (Anthropic)

---

## Funcionalidades

- Cadastrar gastos com descrição, valor, categoria e data
- Editar e deletar gastos existentes
- Filtrar por categoria, mês e ano
- Visualizar total dos gastos filtrados
- Salvamento automático em banco SQLite local

## Tecnologias

| Componente | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Interface | Swing |
| Banco de dados | SQLite (sqlite-jdbc) |
| Build | Maven 3.9 |
| Testes | JUnit 5 |
| CI/CD | Jenkins (Jenkinsfile) |

## Como rodar

### Pré-requisitos
- Java 17+
- Maven 3.9+

### Compilar e executar

```bash
mvn clean package
java -jar target/controle-gastos.jar
```

### Rodar testes

```bash
mvn test
```

## Gerar instalador manualmente

```bash
mvn clean package
mkdir instalador
cp target/controle-gastos.jar instalador/
zip -r controle-gastos-instalador.zip instalador/
```

## Pipeline Jenkins

O `Jenkinsfile` na raiz do projeto define a pipeline com os estágios:

1. **Checkout** — clona o repositório
2. **Build** — compila o projeto
3. **Testes** — executa os testes JUnit
4. **Empacotar JAR** — gera o JAR executável
5. **Gerar Instalador** — cria o ZIP com o JAR e scripts de execução
6. **Arquivar Artefatos** — disponibiliza o instalador no Jenkins

## Estrutura do projeto

```
controle-gastos/
├── src/
│   ├── main/java/com/eduardo/gastos/
│   │   ├── model/Gasto.java
│   │   ├── dao/GastoDAO.java
│   │   ├── util/DatabaseConnection.java
│   │   └── ui/MainFrame.java
│   └── test/java/com/eduardo/gastos/
│       └── GastoDAOTest.java
├── Jenkinsfile
├── pom.xml
└── README.md
```
