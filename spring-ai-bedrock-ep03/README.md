# Spring AI + Amazon Bedrock — Episode 3: RAG with Embeddings and PgVector

The banking assistant from Episodes 1 and 2 learns to answer from **your own documents**. We turn the documents of CNX Bank, a fictional bank, into embeddings with Amazon Titan Text Embeddings V2, store them in PgVector, and let Spring AI's `QuestionAnswerAdvisor` add the right chunks to every prompt.

Part of the **Spring AI + Amazon Bedrock** course on [CloudNexusTech](https://www.youtube.com/@cloudnexustech).

## Stack

- Java 21, Maven 3.9+, Docker
- Spring Boot 4.2.x, Spring AI 2.1.0
- Amazon Bedrock in `ap-south-1` (Mumbai): Amazon Nova Lite for chat, Amazon Titan Text Embeddings V2 for embeddings
- PgVector (Postgres with the `vector` extension) in Docker

## What's new since Episode 2

| Endpoint | What it does |
|---|---|
| `GET /embed?text=` | Text in, vector out: the vector size (1024) and its first five numbers |
| `GET /similarity?a=&b=` | How close two sentences are in meaning (cosine similarity) |
| `POST /ingest` | Reads `src/main/resources/docs/*.md`, splits them into chunks, embeds and stores them |
| `GET /search?q=` | The chunks that best match a question, with their scores. No model call |
| `GET /chat?message=` | The model alone, without our documents (the "before") |
| `GET /rag?message=` | The answer from our documents, the sources it used, tokens and cost (the "after") |

The documents in `docs/` are made up for this course. CNX Bank is not a real bank.

## Prerequisites

1. Everything from Episode 2, including the AWS CLI profile `cloudnexus-demo`.
2. Docker Desktop.
3. IAM: add Titan Text Embeddings V2 to your policy. Embeddings use the model directly in the region, not an inference profile:

```json
{
  "Version": "2012-10-17",
  "Statement": [{
    "Effect": "Allow",
    "Action": ["bedrock:InvokeModel", "bedrock:InvokeModelWithResponseStream"],
    "Resource": [
      "arn:aws:bedrock:ap-south-1:<ACCOUNT_ID>:inference-profile/apac.amazon.nova-lite-v1:0",
      "arn:aws:bedrock:*::foundation-model/amazon.nova-lite-v1:0",
      "arn:aws:bedrock:ap-south-1::foundation-model/amazon.titan-embed-text-v2:0"
    ]
  }]
}
```

## Run

```bash
cd spring-ai-bedrock-ep03
docker compose up -d          # starts Postgres + pgvector on localhost:5432
mvn spring-boot:run
```

On the first start, Spring AI creates the `vector_store` table (`initialize-schema: true`).

## Try it

```bash
# 1. Embeddings
curl -G localhost:8080/embed --data-urlencode "text=fixed deposit"
curl -G localhost:8080/similarity --data-urlencode "a=How do I break my FD early?" --data-urlencode "b=premature withdrawal of a fixed deposit"

# 2. Load the documents (run once, or again after you change them)
curl -X POST localhost:8080/ingest

# 3. What does the search find?
curl -G localhost:8080/search --data-urlencode "q=penalty for closing FD early"

# 4. Before and after
curl -G localhost:8080/chat --data-urlencode "message=What is the penalty for breaking a fixed deposit early at CNX Bank?"
curl -G localhost:8080/rag  --data-urlencode "message=What is the penalty for breaking a fixed deposit early at CNX Bank?"

# 5. Not in the documents: it should say "I don't know"
curl -G localhost:8080/rag  --data-urlencode "message=What is the home loan interest rate at CNX Bank?"
```

## Tune it (Lesson 7)

In `application.yml` under `rag`:

- `chunk-size`: tokens per chunk. Change it, restart and `POST /ingest` again.
- `top-k`: how many chunks go into the prompt. More chunks, more input tokens, higher cost.
- `similarity-threshold`: chunks below this score are dropped. Too high and good chunks are missed; too low and noise gets in.

Watch `inputTokens` and `costUsd` in the `/rag` response as you change them.

## Look inside the database

```bash
docker exec -it ep03-pgvector psql -U rag -d ragdb -c "SELECT metadata->>'file' AS file, left(content, 60) FROM vector_store;"
```

## Prices

The prices in `application.yml` are US East on-demand list prices from December 2026. Prices differ by region and change over time: check the [Amazon Bedrock pricing page](https://aws.amazon.com/bedrock/pricing/) for your region.
