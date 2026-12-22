# Sistema Financeiro

Aplicação desktop para controle financeiro pessoal, desenvolvida em **Java**, com interface gráfica **Java Swing** e banco de dados **SQLite**. O projeto utiliza **Maven** para gerenciamento de dependências e organização da compilação.

> Projeto acadêmico e pessoal, em desenvolvimento. Algumas melhorias e ajustes ainda podem ser realizados.

## Funcionalidades

- **Dashboard:** visualização do saldo total, receitas e despesas do mês, resultado mensal, saldos por conta e movimentações recentes.
- **Contas:** cadastro, edição, consulta de saldo e exclusão, respeitando os vínculos existentes no banco.
- **Categorias:** gerenciamento de categorias de receitas e despesas.
- **Movimentações:** cadastro e gerenciamento de receitas e despesas, com descrição, valor, data, status, conta e categoria.
- **Transferências:** movimentação de valores entre contas.
- **Relatórios:** resumo mensal, despesas por categoria e evolução dos últimos seis meses.

## Tecnologias utilizadas

- Java 25
- Java Swing
- Maven
- SQLite
- SQLite JDBC (`sqlite-jdbc 3.54.1.0`)
- JFreeChart (`1.5.6`)
- JUnit (`4.13.2`, dependência de teste)

## Organização do projeto

```text
sistema-financeiro/
├── src/
│   ├── main/java/br/com/financeiro/
│   │   ├── dao/        # Operações de acesso ao banco de dados
│   │   ├── model/      # Classes que representam as entidades
│   │   ├── service/    # Validações e regras de negócio
│   │   ├── util/       # Conexão com o SQLite
│   │   ├── view/       # Interface gráfica e componentes Swing
│   │   └── App.java    # Ponto de entrada da aplicação
│   └── test/java/br/com/financeiro/
│       └── AppTeste.java # Teste geral de integração executável pelo VS Code
├── pom.xml
├── README.md
└── .gitignore
```

## Requisitos

- JDK 25 instalado.
- Maven instalado ou suporte Maven habilitado no ambiente de desenvolvimento.
- Visual Studio Code com as extensões **Extension Pack for Java** e **Maven for Java**, caso utilize o VS Code.

## Configuração do banco de dados

O projeto utiliza um arquivo local SQLite. **O arquivo do banco (`.db`) não é incluído no repositório.**

Antes de executar, abra:

`src/main/java/br/com/financeiro/util/Conexao.java`

Configure a constante `URL` para apontar para o local do seu arquivo `financeiro.db`. Exemplo no Windows:

```java
private static final String URL =
        "jdbc:sqlite:C:/caminho/da/pasta/financeiro.db";
```

O banco precisa conter as tabelas utilizadas pela aplicação: `contas`, `categorias`, `movimentacoes` e `transferencias`. Não compartilhe dados financeiros pessoais no repositório.

## Como executar

1. Clone ou baixe este repositório.
2. Abra a pasta `sistema-financeiro` no VS Code.
3. Configure o caminho do banco em `Conexao.java`.
4. Aguarde o Maven carregar as dependências.
5. Abra `src/main/java/br/com/financeiro/App.java`.
6. Execute o método `main` usando a opção **Run** do VS Code.

## Teste geral do backend

O arquivo `src/test/java/br/com/financeiro/AppTeste.java` contém um teste geral de integração que verifica a conexão e as operações principais de contas, categorias, movimentações, transferências e cálculo de saldos.

Para executá-lo no VS Code, abra `AppTeste.java` e execute seu método `main`. O teste utiliza registros temporários e tenta removê-los ao final. Recomenda-se fazer uma cópia de segurança do banco antes de executar testes.

## Observações

- Apenas movimentações com status `pago` entram no cálculo do saldo.
- A categoria de uma movimentação deve corresponder ao seu tipo (receita ou despesa).
- Transferências debitam a conta de origem e creditam a conta de destino; não são contabilizadas como receitas ou despesas.
- Contas e categorias vinculadas a registros existentes não devem ser excluídas enquanto houver referências.

## Estado do projeto

A aplicação já possui backend e interface gráfica funcional. O projeto continua em evolução, com ajustes e melhorias planejados.
