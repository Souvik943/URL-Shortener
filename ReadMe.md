Scalable-URL-Shortener

1. A high-performance URL Shortener API built with Java Spring Boot and Redis. 
2. This project implements the Write-Behind Caching pattern to optimize write throughput, decoupling the user-facing ingestion from the database persistence layer.

Key Features :

    1. High-Throughput Ingestion: Uses Redis as the primary ingestion buffer for sub-millisecond write latency.

    2. Write-Behind Persistence: Asynchronous synchronization from Redis to PostgreSQL using a custom Spring Scheduler.

    3. Smart Caching: Implements Cache-Aside for reads to minimize database load.

    4. Dockerized Infrastructure: Redis runs in a Docker container for consistent local development.

    5. Resilience: Handles cache misses and eventual consistency automatically.

Design Decisions : 

    1. Redis Set vs List for Sync Queue:

       -  We utilize a Redis Set for the synchronization queue to handle idempotency. If a user updates a URL multiple times before the sync runs, the scheduler processes the ID once and fetches the latest value from the "Hot Cache", reducing redundant DB writes.

    2. Scheduler vs. Message Queue:

        - For this scale, a scheduled batch job reduces the operational complexity of managing a separate Kafka/RabbitMQ cluster while still achieving eventual consistency.

    3. TTL Strategy:

        - Hot keys are given a 7-days TTL to optimize RAM usage, relying on the "Cache-Aside" logic to reload rarely accessed URLs from the DB.

Flow :

    Write Path (Write-Behind):

        User Request → Application → Redis (Store KV + Add ID to Sync Set).

        Response is returned immediately to the user.

        Scheduler (Background): Reads from Redis Sync Set → Batch Writes to PostgreSQL → Acknowledges/Removes from Redis.

    Read Path (Cache-Aside):

        User Request → Check Redis.

        Hit: Return URL.

        Miss: Fetch from DB → Populate Redis (with TTL) → Return URL.