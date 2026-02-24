# Guia de Comandos e Configurações do Kafka

Este documento centraliza os principais comandos e a descrição das configurações utilizadas neste projeto de estudo.

## 1. Comandos Essenciais

Todos os comandos `kafka-*` são executados dentro do container para garantir a compatibilidade de versões.

---

### Gerenciamento do Ambiente (Docker)

*   **Subir o ambiente:**
    ```sh
    docker compose up -d
    ```
    *(Inicia o container do Kafka em segundo plano)*

*   **Derrubar o ambiente:**
    ```sh
    docker compose down
    ```
    *(Para e remove o container e a rede associada)*

*   **Reiniciar o Kafka:**
    ```sh
    docker compose restart kafka
    ```
    *(Forma recomendada para reiniciar o serviço do Kafka)*

*   **Parar o serviço Kafka (dentro do container):**
    ```sh
    docker compose exec kafka kafka-server-stop
    ```
    *(Envia um sinal para o processo do Kafka parar, o que consequentemente desliga o container)*

---

### Gerenciamento de Tópicos

*   **Listar tópicos:**
    ```sh
    docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
    ```

*   **Criar um tópico:**
    ```sh
    docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --create --topic meu-topico --partitions 1 --replication-factor 1
    ```

*   **Deletar um tópico:**
    ```sh
    docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --delete --topic meu-topico
    ```

---

### Produzir e Consumir Mensagens

*   **Abrir um produtor via console:**
    ```sh
    docker compose exec kafka kafka-console-producer --bootstrap-server localhost:9092 --topic meu-topico
    ```
    *(Após executar, digite as mensagens e pressione Enter. Use `Ctrl+C` para sair)*

*   **Abrir um consumidor via console:**
    ```sh
    docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic meu-topico --from-beginning
    ```
    *(Lê todas as mensagens do tópico desde o início. Use `Ctrl+C` para sair)*

---

### Tópicos Avançados de Console

#### Trabalhando com Grupos de Consumidores

Um grupo de consumidores (`consumer group`) permite que múltiplos processos de consumidores dividam o trabalho de ler as partições de um tópico, garantindo que cada mensagem seja processada por apenas um consumidor dentro do grupo.

*   **Iniciar um consumidor em um grupo específico:**
    ```sh
    docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic meu-topico --group meu-grupo-de-consumidores
    ```
    *(Para simular múltiplos consumidores, abra um segundo terminal e execute o mesmo comando. O Kafka distribuirá as partições entre eles.)*

*   **Listar todos os grupos de consumidores ativos:**
    ```sh
    docker compose exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --list
    ```

*   **Excluir um grupo de consumidores:**
    *Atenção: O grupo não pode ter nenhum consumidor ativo para ser excluído.*
    ```sh
    docker compose exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --delete --group meu-grupo-de-consumidores
    ```

#### Enviando Mensagens com Chave e Valor

O Kafka usa um sistema de chave-valor para organizar as mensagens. A chave é usada para garantir que todas as mensagens com a mesma chave sejam enviadas para a mesma partição.

*   **Produzir mensagens com chave e valor:**
    *Usamos a propriedade `parse.key=true` e definimos um separador, como `:`.*
    ```sh
    docker compose exec kafka kafka-console-producer --bootstrap-server localhost:9092 --topic meu-topico --property "parse.key=true" --property "key.separator=:"
    ```
    *Exemplo de entrada no console:*
    ```
    >chave-1:primeira mensagem
    >chave-2:segunda mensagem
    >chave-1:terceira mensagem com a mesma chave
    ```

*   **Consumir e exibir mensagens com chave e valor:**
    *Usamos a propriedade `print.key=true` para que a chave seja exibida.*
    ```sh
    docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic meu-topico --from-beginning --property "print.key=true" --property "key.separator=:"
    ```
    *Exemplo de saída no console:*
    ```
    chave-1:primeira mensagem
    chave-2:segunda mensagem
    chave-1:terceira mensagem com a mesma chave
    ```

## 2. Descrição das Configurações (`docker-compose.yml`)

A seguir, uma explicação de cada variável de ambiente usada para configurar o Kafka em modo KRaft.

*   `KAFKA_NODE_ID: 1`
    *   **O quê:** Um identificador numérico único para este nó (broker) no cluster.

*   `KAFKA_PROCESS_ROLES: broker,controller`
    *   **O quê:** Define os papéis que este nó desempenhará. No modo KRaft, um nó pode ser `broker` (armazena dados), `controller` (gerencia metadados, o antigo papel do ZooKeeper), ou ambos.

*   `KAFKA_CONTROLLER_QUORUM_VOTERS: 1@kafka:29093`
    *   **O quê:** Lista os nós que participam do consenso (eleição do líder do cluster). O formato é `node.id@host:port`. Como temos um nó só, ele vota em si mesmo.

*   `KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092,PLAINTEXT_HOST://localhost:29092`
    *   **O quê:** Endereços que o Kafka "anuncia" para os clientes se conectarem. `kafka:9092` é para comunicação interna (dentro do Docker) e `localhost:29092` é para comunicação externa (da sua máquina).

*   `KAFKA_LISTENERS: PLAINTEXT://0.0.0.0:9092,PLAINTEXT_HOST://0.0.0.0:29092,CONTROLLER://0.0.0.0:29093`
    *   **O quê:** Define em quais interfaces de rede e portas o Kafka de fato "escuta" por conexões. `0.0.0.0` significa "todas as interfaces de rede disponíveis" dentro do container.

*   `KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT,CONTROLLER:PLAINTEXT`
    *   **O quê:** Mapeia cada nome de listener (`PLAINTEXT`, `PLAINTEXT_HOST`, `CONTROLLER`) para um protocolo de segurança. Aqui, todos usam `PLAINTEXT` (sem criptografia).

*   `KAFKA_CONTROLLER_LISTENER_NAMES: CONTROLLER`
    *   **O quê:** Informa qual dos listeners definidos deve ser usado para a comunicação do quorum de controllers.

*   `KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT`
    *   **O quê:** Informa qual listener os brokers devem usar para se comunicar entre si.

*   `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1`
    *   **O quê:** Fator de replicação para o tópico interno `__consumer_offsets`, que armazena o progresso dos grupos de consumidores. Como só temos 1 broker, o valor deve ser 1.

*   `KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS: 0`
    *   **O quê:** Atraso em milissegundos antes de iniciar o primeiro rebalanceamento de um grupo de consumidores. `0` é ideal para desenvolvimento, pois acelera o startup de consumidores.

*   `KAFKA_TRANSACTION_STATE_LOG_...`:
    *   **O quê:** Configurações para o tópico interno que gerencia transações. Com 1 broker, o fator de replicação e o mínimo de réplicas sincronizadas (`min.isr`) devem ser 1.

*   `CLUSTER_ID: 'MkU3OEVBNTcwNTJENDM2Qk'`
    *   **O quê:** Um ID único para o cluster. No modo KRaft, o diretório de logs precisa ser formatado com este ID. Definir a variável aqui faz com que a imagem Docker formate o volume automaticamente na primeira inicialização, evitando um passo manual.