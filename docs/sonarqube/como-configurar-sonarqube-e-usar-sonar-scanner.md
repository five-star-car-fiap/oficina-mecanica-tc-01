# Análise de código (SonarQube)

O SonarScanner CLI envia a análise para o [SonarQube local](http://localhost:9000).
Execute os comandos na raiz do projeto com JDK 21, Maven 3.9 e Docker Compose v2.
Os testes usam H2 e podem rodar com a aplicação e o MySQL desligados.

## Como usar

**Instalar o SonarScanner CLI**

Baixe o ZIP do [SonarScanner CLI](https://docs.sonarsource.com/sonarqube-community-build/analyzing-source-code/scanners/sonarscanner)
para seu sistema e arquitetura.

**Linux / macOS**

Extraia a pasta que contém `bin/` e `conf/` em `/opt/sonar-scanner`.
Adicione a linha abaixo ao `~/.bashrc` ou `~/.zshrc`.

```sh
export PATH="$PATH:/opt/sonar-scanner/bin"
```

Abra um novo terminal e confira a instalação.

```sh
sonar-scanner --version
```

**Windows (PowerShell)**

Inicie o [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/)
com suporte a containers Linux. Se usar WSL 2, confira a instalação com `wsl --status`.

1. Em um PC x64, escolha **Windows x64**. Extraia o ZIP e renomeie a pasta
   que contém `bin` e `conf` para `sonar-scanner`.
2. Mova essa pasta para o seu diretório de usuário. Confira se existe
   `%USERPROFILE%\sonar-scanner\bin\sonar-scanner.bat`.
3. No menu Iniciar, procure **Editar as variáveis de ambiente da sua conta**.
   Em **Variáveis de usuário**, selecione **Path → Editar → Novo** e adicione
   `%USERPROFILE%\sonar-scanner\bin`. Mantenha as entradas existentes.
4. Feche e reabra o terminal ou a IDE. Confira o caminho e a versão.

```powershell
Get-Command sonar-scanner.bat
sonar-scanner.bat --version
```

Se o comando não for encontrado, teste o caminho diretamente.

```powershell
& "$HOME\sonar-scanner\bin\sonar-scanner.bat" --version
```

**Iniciar o SonarQube**

Para iniciar o SonarQube, o PostgreSQL, a aplicação e o MySQL, use o profile `sonar`.

```sh
docker compose --profile sonar up -d
```

Para iniciar apenas o SonarQube e o PostgreSQL, use o comando abaixo.

```sh
docker compose up -d sonarqube
```

Confira o estado dos serviços.

```sh
docker compose --profile sonar ps
```

Aguarde o status `UP` em [api/system/status](http://localhost:9000/api/system/status).
Em seguida, abra o SonarQube em [http://localhost:9000](http://localhost:9000).

**Criar o projeto e gerar um token**

1. Acesse [o painel local](http://localhost:9000). Em uma instalação nova,
   entre com usuário `admin` e senha `admin` e troque a senha quando solicitado.
2. Em **Projects**, escolha a criação de um projeto local. Use a chave
   `order-service-test` e a branch principal `main`. Se o projeto já existir,
   reutilize a chave cadastrada.
3. Em **My Account → Security**, gere um **Project Analysis Token** para
   esse projeto. Copie o valor antes de fechar a tela.

**Compilar e gerar a cobertura**

```sh
mvn clean test '-Dtest=*Test,*Tests,*IT'
```

Aguarde `BUILD SUCCESS`. O filtro inclui os testes de integração com sufixo `IT`.
O [sonar-project.properties](../../sonar-project.properties) indica onde o scanner
encontra as classes e o relatório do JaCoCo.

## Exemplos

Os comandos abaixo usam um token fictício.

**Linux / macOS**

```sh
sonar-scanner \
  -Dsonar.projectKey=order-service-test \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=sqp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

**Windows (PowerShell)**

```powershell
sonar-scanner.bat "-Dsonar.projectKey=order-service-test" "-Dsonar.host.url=http://localhost:9000" "-Dsonar.token=sqp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"
```

**Arquivos gerados**

```text
target/
├── classes/
├── test-classes/
├── site/jacoco/
│   ├── index.html
│   └── jacoco.xml
└── sonar-cli/
    └── report-task.txt
```

Abra `target/site/jacoco/index.html` para consultar a cobertura local e
`target/sonar-cli/report-task.txt` para identificar a tarefa enviada.
Confira o Quality Gate no [painel do projeto](http://localhost:9000/dashboard?id=order-service-test)
ou acrescente `-Dsonar.qualitygate.wait=true` ao comando do scanner.

**Parar os serviços**

Para parar e remover os containers de todos os serviços do projeto, incluindo
a aplicação e o MySQL, use o comando abaixo. Os volumes nomeados são preservados.

```sh
docker compose --profile sonar down
```

Para parar apenas o SonarQube e o PostgreSQL sem remover os containers, execute o comando abaixo.

```sh
docker compose stop sonarqube postgres
```

## Regras

* Não salve tokens no repositório. Revogue tokens expostos em **My Account → Security**.
* Execute os testes antes de cada análise e mantenha a pasta `target` até terminar o envio.
* Para verificar também o mínimo de 80% de cobertura definido no [pom.xml](../../pom.xml), use `mvn clean verify '-Dtest=*Test,*Tests,*IT'`.
* Para manter o histórico, preserve os volumes do Docker. O parâmetro `-v` de `docker compose down` remove os volumes do projeto.

## Diagnóstico

| Sintoma | O que verificar |
| --- | --- |
| Conexão recusada na porta 9000 | Confira `docker compose --profile sonar ps` e `docker compose logs --tail=100 postgres sonarqube`. |
| Falha de autenticação | Confira a chave, a validade do token e a permissão de análise no projeto. |
| Cobertura ausente | Confira se os testes passaram e se `target/site/jacoco/jacoco.xml` existe antes do envio. |
| Quality Gate reprovado | Abra o painel do projeto e consulte as condições que falharam. A análise pode ter sido publicada mesmo com falha na verificação do Quality Gate. |
| Espaço insuficiente | Use `docker system df` e confira o disco com `Get-PSDrive -PSProvider FileSystem` no PowerShell ou `df -h` no Linux e macOS. |
