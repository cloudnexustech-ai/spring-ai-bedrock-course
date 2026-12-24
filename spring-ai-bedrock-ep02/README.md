# Spring AI + Amazon Bedrock — Episode 2: Models, Pricing and No Surprise Bills

Episode 1's app, now telling you what every request costs: token counts from Spring AI, a cost per request in US dollars, and a one-line switch between Amazon Nova models.

Part of the **Spring AI + Amazon Bedrock** course on [CloudNexusTech](https://www.youtube.com/@cloudnexustech).

## Stack

- Java 21, Maven 3.9+
- Spring Boot 4.2.x, Spring AI 2.1.0
- Amazon Bedrock Converse API in `ap-south-1` (Mumbai): Amazon Nova Lite, and Nova Micro to compare

## What's new since Episode 1

- `GET /chat/usage` returns a `ChatAnswer`: the answer, input tokens, output tokens, the cost of this request in USD, and the cost of 1,000 such requests.
- The model's prices live in `application.yml` under `pricing`, next to the model, so the cost always matches the model.
- `/chat` and `/chat/stream` from Episode 1 still work.

## Prerequisites

1. An AWS account with Amazon Nova Lite and Nova Micro available in your region.
2. An IAM user or role with only these permissions. Compared with Episode 1, this adds Nova Micro:

```json
{
  "Version": "2012-10-17",
  "Statement": [{
    "Effect": "Allow",
    "Action": ["bedrock:InvokeModel", "bedrock:InvokeModelWithResponseStream"],
    "Resource": [
      "arn:aws:bedrock:ap-south-1:<ACCOUNT_ID>:inference-profile/apac.amazon.nova-lite-v1:0",
      "arn:aws:bedrock:*::foundation-model/amazon.nova-lite-v1:0",
      "arn:aws:bedrock:ap-south-1:<ACCOUNT_ID>:inference-profile/apac.amazon.nova-micro-v1:0",
      "arn:aws:bedrock:*::foundation-model/amazon.nova-micro-v1:0"
    ]
  }]
}
```

Without the two Nova Micro lines, switching models gives `AccessDenied`. That is least privilege doing its job.

3. The AWS CLI profile from Episode 1: `aws configure --profile cloudnexus-demo`

## Run

From the repository root:

```powershell
mvn -f spring-ai-bedrock-ep02/pom.xml spring-boot:run
```

Or, from this episode's folder:

```bash
mvn spring-boot:run
```

## Try it

```bash
# Answer plus tokens and cost
curl -G localhost:8080/chat/usage --data-urlencode "message=What is a fixed deposit?"
```

Example response (your numbers will differ):

```json
{ "answer": "A fixed deposit is…", "inputTokens": 63, "outputTokens": 47, "costUsd": "0.00001506", "costPer1000RequestsUsd": "0.0151" }
```

## Compare models

1. In `application.yml`, set `model: apac.amazon.nova-micro-v1:0`, `input-per-million: 0.035` and `output-per-million: 0.14`.
2. Restart and ask the same question.
3. Compare `costUsd`, and read both answers. A cheaper model only wins if the answer is still right.

## Prices

The prices in `application.yml` are US East on-demand list prices from December 2026. Prices differ by region and change over time: check the [Amazon Bedrock pricing page](https://aws.amazon.com/bedrock/pricing/) for your region.

## Avoid surprise bills

Before you deploy anything, create an AWS Budgets alert (Billing and Cost Management → Budgets → Create budget → Monthly cost budget). Bedrock also publishes `InputTokenCount` and `OutputTokenCount` metrics in CloudWatch.
