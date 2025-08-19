# E-commerce Application

Este é um projeto de exemplo para um sistema de e-commerce desenvolvido com **Java**, **Spring Boot**, **Postgres** e **RabbitMQ**.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.4**
  - Spring Web
  - Spring Data JPA
  - Spring for RabbitMQ
  - Spring Batch
- **PostgreSQL**
- **RabbitMQ**
- **Maven**

## Configuração do RabbitMQ

O projeto utiliza o RabbitMQ para comunicação assíncrona. A configuração inclui:

- **Filas**:
  - `order.queue`: Fila principal para pedidos.
  - `order.queue.retry`: Fila de retry com TTL configurado.
  - `order.queue.dlq`: Fila de Dead Letter (DLQ).

- **Exchanges**:
  - `order.exchange`: Exchange principal.
  - `order.exchange.retry`: Exchange para mensagens em retry.
  - `order.exchange.dlq`: Exchange para mensagens na DLQ.

- **Bindings**:
  - As filas estão vinculadas às exchanges com suas respectivas routing keys.

## Como Executar o Projeto

1. Certifique-se de ter o **Java 17** e o **Maven** instalados.
2. Configure o **PostgreSQL**:
3. Configure e inicie o servidor RabbitMQ.
4. Clone o repositório:
   ```bash
   git clone https://github.com/profdinho/ecommerce.git
    ```
5. Navegue até o diretório do projeto:
   ```bash
   cd ecommerce
   ```
6. Execute o projeto:
   ```bash
   ./mvnw spring-boot:run
   ```
7. Acesse a aplicação em `http://localhost:8080`.
8. Para testar a funcionalidade de pedidos, envie uma requisição POST para `http://localhost:8080/orders` com o corpo JSON apropriado.
9. Verifique o status dos pedidos e as mensagens nas filas do RabbitMQ usando a interface de gerenciamento do RabbitMQ em `http://localhost:15672`.
10. Para visualizar os logs, acesse o console do terminal onde o projeto está sendo executado.
11. Para parar a aplicação, pressione `Ctrl+C` no terminal.
12. Para limpar as filas e reiniciar o processo, você pode usar o comando:
    ```bash
    ./mvnw clean
    ```
## Como executar o projeto utilizando o Docker Compose
Para executar o projeto utilizando o Docker Compose, siga os passos abaixo:
1. Certifique-se de ter o **Docker** e o **Docker Compose** instalados.
2. Navegue até o diretório do projeto:
   ```bash
   cd ecommerce
   ```
3. Execute o comando para iniciar os serviços:
   ```bash
   docker-compose up --build
   ```
4. Acesse a aplicação em `http://localhost:8080`.
5. Acesse a interface de gerenciamento do RabbitMQ em `http://localhost:15672` (usuário: `guest`, senha: `guest`).
6. Para parar os serviços, execute:
   ```bash
   docker-compose down
   ```
