# Spring AI + Amazon Bedrock for Java Developers

Code for the **Spring AI + Amazon Bedrock** course on the [CloudNexusTech YouTube channel](https://www.youtube.com/@cloudnexustech).

The course builds AI applications the way Java teams ship them at work: Spring Boot, Spring AI and Amazon Bedrock, with least-privilege IAM, a clear region choice and guardrails from day one.

## Episodes

| Episode | Topic | Code |
|---|---|---|
| 1 | Your first Java AI app: Spring AI ChatClient, Amazon Nova Lite, system-prompt guardrail, streaming | [`spring-ai-bedrock-ep01`](https://github.com/cloudnexustech-ai/spring-ai-bedrock-course/tree/ep01-first-chat/spring-ai-bedrock-ep01) |
| 2 | Amazon Bedrock models, pricing and no surprise bills: token usage, cost per request, switching models | [`spring-ai-bedrock-ep02`](https://github.com/cloudnexustech-ai/spring-ai-bedrock-course/tree/ep02-models-pricing/spring-ai-bedrock-ep02) |
| 3 | RAG: answer from your own documents with Amazon Titan embeddings, PgVector and `QuestionAnswerAdvisor` | [`spring-ai-bedrock-ep03`](spring-ai-bedrock-ep03) |

Each episode lives in its own folder and has its own README with setup steps. Each episode is also tagged (for example `ep01-first-chat`), so the code always matches the video even as the course moves on.

## Run an episode

The repository root is not a Maven project. Run an episode by pointing Maven at that episode's `pom.xml`:

```powershell
# Episode 1
mvn -f spring-ai-bedrock-ep01/pom.xml spring-boot:run

# Episode 2
mvn -f spring-ai-bedrock-ep02/pom.xml spring-boot:run

# Episode 3 (start the database first: docker compose -f spring-ai-bedrock-ep03/docker-compose.yml up -d)
mvn -f spring-ai-bedrock-ep03/pom.xml spring-boot:run
```

Alternatively, change into the episode folder first, then run `mvn spring-boot:run`.

## Stack

- Java 21, Maven 3.9+
- Spring Boot 4.2.x, Spring AI 2.1.0
- Amazon Bedrock (Converse API), region `ap-south-1` (Mumbai)
- From Episode 3: Docker, for PgVector

## Before you run any episode

- You need your own AWS account with Amazon Bedrock model access. Calls to Bedrock are billed to that account.
- Use a dedicated IAM user or role with only the permissions the episode's README lists.
- Keep credentials in an AWS CLI profile. Never commit access keys to Git.

## Questions

Ask in the comments under the video, or open an issue in this repository.

## License

[MIT](LICENSE)
