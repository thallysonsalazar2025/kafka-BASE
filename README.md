# Projeto de Estudo: Base de Conhecimento em Kafka

## Objetivo

Este projeto tem como principal objetivo criar um ambiente de estudos prático e documentado para o Apache Kafka.

Através de um ambiente Docker com Kafka em modo KRaft (sem ZooKeeper), exploramos os principais comandos, conceitos e configurações, construindo uma base de conhecimento sólida sobre a plataforma.

## Fluxo de Mensageria com Java

Este projeto contém exemplos práticos de Produtor e Consumidor implementados em Java para demonstrar a comunicação com o cluster.

### 1. Envio de Mensagens (`EnvioKafka.java`)

A classe `EnvioKafka` atua como o **Producer** (Produtor).

*   **Conexão:** Configurada para conectar ao bootstrap server `kafka:9092` (endereço interno da rede Docker).
*   **Serialização:** Utiliza `StringSerializer` para transformar as chaves e valores de texto em bytes.
*   **Fluxo:**
    1.  Cria as propriedades de configuração (`Properties`).
    2.  Instancia um `KafkaProducer`.
    3.  Cria um `ProducerRecord` direcionado ao tópico `topicTesteSegunda` com a mensagem "Valor de teste".
    4.  Envia a mensagem de forma assíncrona (`producer.send`).

### 2. Consumo de Mensagens (`ConsumerKafka.java`)

A classe `ConsumerKafka` atua como o **Consumer** (Consumidor).

*   **Conexão:** Também aponta para `kafka:9092`.
*   **Grupo de Consumo:** Define o `group.id` como `grupo1`. Isso é crucial para que o Kafka gerencie o offset (ponteiro de leitura) e permita escalar o consumo se necessário.
*   **Fluxo:**
    1.  Inscreve-se (`subscribe`) no tópico `topicTesteSegunda`.
    2.  Entra em um loop (ou chamada única no exemplo) executando o `poll` para buscar novos registros.
    3.  Processa e imprime os valores recebidos.

---

## Comandos Úteis para Desenvolvimento (Cheatsheet)

Estes são os comandos mais utilizados para verificar se suas aplicações Java estão funcionando corretamente e para monitorar o estado do cluster.

### 🔍 Verificar se a mensagem chegou (Consumer de Console)
Se você rodou o `EnvioKafka` e quer ter certeza que a mensagem está no tópico:
```sh
docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic topicTesteSegunda --from-beginning
```

### 📊 Verificar Status do Consumo (LAG)
Para saber se o seu `ConsumerKafka` (grupo `grupo1`) está processando as mensagens ou se está atrasado:
```sh
docker compose exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --describe --group grupo1
```
*   **LAG:** Se for `0`, o consumidor está em dia. Se for maior que `0`, existem mensagens na fila aguardando processamento.

### 📋 Listar Tópicos Existentes
Para confirmar se o tópico foi criado automaticamente ou manualmente:
```sh
docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### ℹ️ Detalhes do Tópico
Para ver partições, réplicas e configurações do tópico:
```sh
docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic topicTesteSegunda
```