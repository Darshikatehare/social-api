<<<<<<< HEAD
# social-api
=======
# Social API Microservice

A production-grade, stateless Spring Boot 3.x microservice built to manage social interactions with advanced bot guardrails, virality tracking, and an automated notification engine.

## Tech Stack
- Java 17+
- Spring Boot 3.x
- PostgreSQL
- Redis
- Docker & docker-compose

## How to Run

1. Start exactly the backing services (PostgreSQL and Redis):
```bash
docker-compose up -d
```

2. Run the Spring Boot application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`.

## Atomicity logic for Horizontal Cap

To guarantee thread safety under a massively loaded concurrent environment, this application does not use `ConcurrentHashMap` or pure Java memory checks for horizontal constraints.
It directly uses a Redis **Lua Script** combined with `RedisTemplate.execute()` to atomically execute a read-check-increment payload in the Redis instance:

```lua
local current = redis.call('GET', KEYS[1])
if current and tonumber(current) >= tonumber(ARGV[1]) then
  return -1
else
  return redis.call('INCR', KEYS[1])
end
```
Because Redis acts as a single-threaded execution context for Lua scripts, this inherently guarantees complete atomicity, avoiding race conditions and ensuring that we strictly cap bot comments at explicitly 100 without over-incrementing. 

## Maintaining Statelessness

This application achieves complete statelessness across requests:
- Counters are held in Redis (`ViralityScore`, `BotCount`), avoiding internal state.
- Cooldown tracking leverages `Redis` TTL expiration natively (`opsForValue().setIfAbsent(key, val, TTL)`).
- Pending notifications use Redis Lists.
- No `HashMap`/`Set` exists physically at the class level in the Java layer; all persistence lives within Redis or Postgres.
Deployments can linearly spin out 1..N pods sharing just the backing persistent layers.

## Testing with Postman
A `postman_collection.json` is exported into the project root.
Import it into Postman to issue payloads testing Virality, Redis atomic counters, standard creation routes, and simulating Bot Rate Limits using the `Runner` feature to generate overlapping loops of the Endpoint #5.

## API Endpoints

- **POST /api/posts** -> Create a post.
- **POST /api/posts/{postId}/comments** -> Adds a comment to a specific post and runs guardrails for bots.
- **POST /api/posts/{postId}/like** -> Increments likes + Virality Score without needing an HTTP interaction trace.
>>>>>>> cec83a4 (initial commit)
