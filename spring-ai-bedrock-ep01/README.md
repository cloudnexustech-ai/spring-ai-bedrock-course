# Spring AI + Amazon Bedrock — Episode 1: Your First Java AI App

A Spring Boot REST API that calls Amazon Nova Lite on Amazon Bedrock through Spring AI's `ChatClient`, with a system prompt and a streaming endpoint.

Part of the **Spring AI + Amazon Bedrock** course on [CloudNexusTech](https://www.youtube.com/@cloudnexustech).

## Stack

- Java 21, Maven 3.9+
- Spring Boot 4.2.x, Spring AI 2.1.0
- Amazon Bedrock Converse API, model `apac.amazon.nova-lite-v1:0` in `ap-south-1` (Mumbai)

## Prerequisites

1. An AWS account with Amazon Nova Lite available in your region (check the Bedrock model catalog).
2. An IAM user or role with only these permissions:

```json
{
  "Version": "2012-10-17",
  "Statement": [{
    "Effect": "Allow",
    "Action": ["bedrock:InvokeModel", "bedrock:InvokeModelWithResponseStream"],
    "Resource": [
      "arn:aws:bedrock:ap-south-1:<ACCOUNT_ID>:inference-profile/apac.amazon.nova-lite-v1:0",
      "arn:aws:bedrock:*::foundation-model/amazon.nova-lite-v1:0"
    ]
  }]
}
```

The foundation-model ARN uses `*` for the region because the `apac.` inference profile can route a request to any APAC region.

3. A named AWS CLI profile for that identity:

```bash
aws configure --profile cloudnexus-demo
# region: ap-south-1
```

## Run

From the repository root:

```powershell
mvn -f spring-ai-bedrock-ep01/pom.xml spring-boot:run
```

Or, from this episode's folder:

```bash
mvn spring-boot:run
```

## Try it

```bash
# First call
curl -G localhost:8080/chat --data-urlencode "message=What is a fixed deposit?"

# Guardrail check: should answer "I don't know"
curl -G localhost:8080/chat --data-urlencode "message=Who won the cricket match yesterday?"

# Streaming (-N turns off curl buffering)
curl -N -G localhost:8080/chat/stream --data-urlencode "message=Explain EMI in simple terms"
```

## Using another region or model

Change two lines in `src/main/resources/application.yml`:

| Region | `model` value |
| --- | --- |
| ap-south-1 (Mumbai) | `apac.amazon.nova-lite-v1:0` |
| us-east-1 (N. Virginia) | `us.amazon.nova-lite-v1:0` |

Update the IAM policy's inference-profile ARN to match.

## Troubleshooting

| Error | Usual cause | Fix |
| --- | --- | --- |
| `AccessDeniedException` | Policy missing an action or resource, or wrong profile | `aws sts get-caller-identity --profile cloudnexus-demo`, then check the policy |
| `ValidationException` on the model ID | Plain model ID used where an inference profile is required, or wrong region | Use the inference profile ID for your region |
| No `ChatModel` bean | Starter missing | Confirm `spring-ai-starter-model-bedrock-converse` is in `pom.xml` |
| Answer cut off mid-sentence | `max-tokens` too low | Raise it to 800 |

## Next episode

Amazon Bedrock for Java developers: choosing models, understanding pricing, and avoiding surprise bills.
