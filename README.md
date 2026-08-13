# Fraud Detection Engine

A real-time transaction risk-scoring engine that produces an **explainable** decision — not just a score, but exactly which rules fired and why. That's not a UX nicety: under **GDPR Article 22**, a person subject to a solely automated decision with legal or similarly significant effects (a declined payment qualifies) has the right to obtain human intervention and meaningful information about the logic involved. A model that outputs "72" with no breakdown cannot satisfy that. This one always returns the full rule-by-rule reasoning behind every decision, which is exactly what a bank in Madrid or a payments company in the US both need for very different reasons — GDPR compliance in one case, model governance and dispute handling in the other.

## What it evaluates

Four independent, composable rules run against every transaction and each contributes points toward a 0-100 score:

- **Velocity** — too many transactions from the same account within a configurable time window
- **Amount threshold** — a single transaction above a configurable limit
- **Impossible travel** — the transaction's country differs from the account's last known country in less time than physically possible to travel between them
- **New device** — the device has never been seen on this account before

Score bands (configurable) map to `APPROVE` / `REVIEW` / `DECLINE`. Every rule's contribution — triggered or not, and why — is returned with the decision and persisted for audit.

## Design choices worth explaining

**Rules are a Strategy pattern, not an if/else chain.** Each rule is an independent `Rule` implementation; adding a new one means writing a class, not touching existing logic. Spring auto-collects all `Rule` beans into the engine — no registry to maintain by hand.

**The sliding window is a real one, not a cheat.** `AccountActivity` tracks a genuine time-windowed deque of recent transaction timestamps with eviction on read, synchronized for concurrent access per account — this is the same category of problem as a rate limiter, solved correctly rather than approximated with a simple counter that never resets.

**Rules read state, they never mutate it.** `RiskEngine.assess()` is a pure function of the current `AccountActivity` snapshot; the transaction is only recorded into that state afterward, by the caller. This makes the scoring logic trivially unit-testable without any risk of a test polluting the fixture it's asserting against.

**Configurable without a redeploy.** Thresholds and per-rule scores live in a database table, not in code — a real fraud team tunes these constantly as fraud patterns shift, and shipping a new binary for every threshold change isn't how this actually works in production.

## Running it

```bash
docker compose up --build
```

## Testing

```bash
mvn verify
```

`RiskEngineTest` covers each rule triggering and not triggering. `AccountActivityTest` proves the sliding window only counts transactions genuinely inside the configured lookback, including a restore-from-persistence round trip. `FraudDetectionServiceTest` verifies the orchestration: score, persist activity, audit the decision.

## What would change for production

- The sliding window here lives in one JVM's memory, hydrated from Postgres on first access per account — fine for a portfolio, but a production version handling real volume would move this to Redis with `ZADD`/`ZREMRANGEBYSCORE` for genuinely shared, low-latency state across instances.
- Rule scores here are simple additive weights; a production system would typically layer in a trained model (gradient boosting is standard for this) alongside the deterministic rules, with the rules acting as an explainable, auditable floor under a less-explainable model score.
