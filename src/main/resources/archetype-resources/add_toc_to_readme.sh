#!/bin/bash
# This script adds a Table of Contents to the Spring Boot README.md.vm template
# Usage: ./add_toc_to_readme.sh input_template.vm output_template.vm

INPUT_FILE="$1"
OUTPUT_FILE="$2"

# Create TOC content
TOC=$(cat <<'TOCEOF'

## Table of Contents

- [Overview](#overview)
- [Dependency Management](#dependency-management)
- [Quick Start](#quick-start)
  - [Prerequisites](#prerequisites)
  - [Run](#run)
  - [Verify](#verify)
- [CamelBee Observability](#camelbee-observability)
#if($interfaces.contains("REST"))
- [REST API Reference](#rest-api-reference)
  - [Endpoints](#endpoints)
  - [Content Types](#content-types)
  - [Example Request](#example-request)
  - [Error Codes](#error-codes)
#end
#if($interfaces.contains("GRPC"))
- [gRPC Reference](#grpc-reference)
  - [Available Operations](#available-operations)
  - [Test with grpcurl](#test-with-grpcurl)
#end
#if($interfaces.contains("GRAPHQL"))
- [GraphQL Reference](#graphql-reference)
  - [Available Operations](#available-operations-1)
  - [Example Query](#example-query)
#end
#if($interfaces.contains("SOAP"))
- [SOAP Reference](#soap-reference)
  - [Available Operations](#available-operations-2)
#end
#if($interfaces.contains("KAFKA"))
- [Kafka Consumer Reference](#kafka-consumer-reference)
  - [Topics](#topics)
#end
#if($interfaces.contains("JMS"))
- [JMS Reference](#jms-reference)
  - [Queues](#queues)
#end
#if($interfaces.contains("AMQP"))
- [AMQP Reference](#amqp-reference)
  - [Queues](#queues-1)
#end
#if($interfaces.contains("RABBITMQ"))
- [RabbitMQ Reference](#rabbitmq-reference)
  - [Queues](#queues-2)
#end
#if($interfaces.contains("MQTT"))
- [MQTT Reference](#mqtt-reference)
  - [Topics](#topics-1)
#end
#if($interfaces.contains("AWSSQS"))
- [AWS SQS Reference](#aws-sqs-reference)
  - [Queues](#queues-3)
#end
#if($interfaces.contains("AWSSNS"))
- [AWS SNS Reference](#aws-sns-reference)
#end
#if($interfaces.contains("WEBSOCKET"))
- [WebSocket Reference](#websocket-reference)
  - [Endpoints](#endpoints-1)
  - [Message Format](#message-format)
#end
#if($interfaces.contains("SSE"))
- [SSE Reference](#sse-reference)
#end
#if($interfaces.contains("MCP"))
- [MCP Reference](#mcp-reference)
  - [Available Tools](#available-tools)
#end
#if($interfaces.contains("FILE"))
- [File Consumer Reference](#file-consumer-reference)
#end
#if($hasFtpInterface)
- [FTP Reference](#ftp-reference)
#end
#if($interfaces.contains("AWSS3"))
- [AWS S3 Reference](#aws-s3-reference)
#end
#if($interfaces.contains("EMAIL"))
- [Email Consumer Reference](#email-consumer-reference)
#end
#if($interfaces.contains("SCHEDULAR"))
- [Scheduler Reference](#scheduler-reference)
#end
#if($interfaces.contains("SQL"))
- [SQL Consumer Reference](#sql-consumer-reference)
  - [SQL Scripts](#sql-scripts)
#end
#if($interfaces.contains("JPA"))
- [JPA Consumer Reference](#jpa-consumer-reference)
  - [Entity Model](#entity-model)
  - [Operations](#operations)
#end
#if($backends.contains("REST"))
- [REST Backend Reference](#rest-backend-reference)
  - [Message Format](#message-format-1)
#end
#if($backends.contains("GRPC"))
- [gRPC Backend Reference](#grpc-backend-reference)
  - [Operations](#operations-1)
#end
#if($backends.contains("KAFKA"))
- [Kafka Producer Reference](#kafka-producer-reference)
  - [Message Format](#message-format-2)
  - [Topics](#topics-2)
#end
#if($backends.contains("JMS"))
- [JMS Producer Reference](#jms-producer-reference)
  - [Message Format](#message-format-3)
  - [Queues](#queues-4)
#end
#if($backends.contains("AMQP"))
- [AMQP Producer Reference](#amqp-producer-reference)
  - [Message Format](#message-format-4)
  - [Queues](#queues-5)
#end
#if($backends.contains("RABBITMQ"))
- [RabbitMQ Producer Reference](#rabbitmq-producer-reference)
  - [Message Format](#message-format-5)
  - [Queues](#queues-6)
#end
#if($backends.contains("MQTT"))
- [MQTT Producer Reference](#mqtt-producer-reference)
  - [Message Format](#message-format-6)
  - [Topics](#topics-3)
#end
#if($backends.contains("AWSSQS"))
- [AWS SQS Producer Reference](#aws-sqs-producer-reference)
  - [Message Format](#message-format-7)
  - [Queues](#queues-7)
#end
#if($backends.contains("AWSSNS"))
- [AWS SNS Producer Reference](#aws-sns-producer-reference)
  - [Message Format](#message-format-8)
#end
#if($backends.contains("SQL"))
- [SQL Backend Reference](#sql-backend-reference)
  - [SQL Scripts](#sql-scripts-1)
#end
#if($backends.contains("JPA"))
- [JPA Backend Reference](#jpa-backend-reference)
  - [Operations](#operations-2)
#end
#if($backends.contains("CASSANDRA"))
- [Cassandra Backend Reference](#cassandra-backend-reference)
#end
#if($backends.contains("MONGODB"))
- [MongoDB Backend Reference](#mongodb-backend-reference)
#end
#if($backends.contains("FILE"))
- [File Backend Reference](#file-backend-reference)
#end
#if($hasFtpBackend)
- [FTP Backend Reference](#ftp-backend-reference)
#end
#if($backends.contains("AWSS3"))
- [AWS S3 Backend Reference](#aws-s3-backend-reference)
#end
#if($backends.contains("EMAIL"))
- [Email Backend Reference](#email-backend-reference)
#end
#if($backends.contains("MOCK"))
- [Mock Backend Reference](#mock-backend-reference)
#end
- [Configuration](#configuration)
  - [Key Environment Variables](#key-environment-variables)
  - [Profiles](#profiles)
- [Logging](#logging)
- [Project Structure](#project-structure)
- [Development](#development)
  - [Build](#build)
  - [Run Packaged Application](#run-packaged-application)
  - [Test](#test)
- [Testing](#testing)
  - [Unit Tests](#unit-tests)
  - [Integration Tests](#integration-tests)
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
  - [WireMock Stubs](#wiremock-stubs)
#end
  - [Running Integration Tests](#running-integration-tests)
  - [Test Coverage](#test-coverage)
  - [Quality Checks](#quality-checks)
- [Deployment](#deployment)
  - [Docker](#docker)
  - [Kubernetes](#kubernetes)
- [Monitoring](#monitoring)
  - [Health Checks](#health-checks)
  - [Metrics](#metrics)
  - [CamelBee Debugger](#camelbee-debugger)
  - [Dev UI](#dev-ui)
- [Troubleshooting](#troubleshooting)
- [Links](#links)

TOCEOF
)

# Find the line number where we need to insert the TOC
# (right after the License badge line)
LINE_NUM=$(grep -n "!\[License\]" "$INPUT_FILE" | cut -d: -f1)

if [ -z "$LINE_NUM" ]; then
    echo "Error: Could not find License badge line in input file"
    exit 1
fi

# Split the file and insert TOC
head -n "$LINE_NUM" "$INPUT_FILE" > "$OUTPUT_FILE"
echo "$TOC" >> "$OUTPUT_FILE"
tail -n +$((LINE_NUM + 1)) "$INPUT_FILE" >> "$OUTPUT_FILE"

echo "Table of Contents added successfully!"
echo "Output written to: $OUTPUT_FILE"
