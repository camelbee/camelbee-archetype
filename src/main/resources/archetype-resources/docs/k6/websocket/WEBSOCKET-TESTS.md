# WebSocket Performance Tests

## Overview

Two tests for WebSocket performance: throughput and chat capacity.

## Test Files

1. **`websocket-throughput-test.js`** - Maximum message throughput
2. **`websocket-chat-capacity-test.js`** - Realistic chat user capacity

---

## Test 1: Throughput Test

### What It Tests

- **Maximum msg/sec capacity** - How fast can the service process WebSocket messages?
- **Connection stability** - Can connections stay open under load?
- **Message loss** - Are all messages received?

### Configuration

```javascript
Connections: 300
Pattern: Request-reply (wait for response before next send)
Duration: 2 minutes hold + ramp up/down
```

### Endpoint

- **URL**: `ws://localhost:8080/camelbee` (Spring Boot: port 8299)
- **Protocol**: WebSocket (ws://)

### Run Test

```bash
k6 run websocket-throughput-test.js
# when the service has a login, with a token that lasts longer than the test:
k6 run -e TOKEN=<access token> websocket-throughput-test.js
```

### Expected Results

**With 1GB RAM / 1 CPU:**
- Throughput: 700-950 msg/s total
- Per-connection: ~2.5-3 msg/s
- Latency p95: 180-200ms

**With 2GB RAM / 2 CPU:**
- Throughput: 2,500-3,500 msg/s total
- Per-connection: ~8-12 msg/s
- Latency p95: 80-120ms

### Sample Output

```
✓ message received
✓ connection established

     ws_connecting..................: avg=245ms p(95)=890ms
     message_latency................: avg=102ms p(95)=175ms
     
     messages_sent..................: 124850
     messages_received..............: 124850
     Message Loss...................: 0.00%

Throughput: 937 msg/s
```

---

## Test 2: Chat Capacity Test

### What It Tests

- **User capacity** - How many chat users can the service support?
- **Realistic behavior** - 1 message per 5 seconds (typical chat pattern)
- **Scaling** - Does performance degrade as users ramp up?

### Configuration

```javascript
Pattern: 1 message per 5 seconds per user
Ramp-up stages:
  - 500 users   (1 min)
  - 1,000 users (1 min)
  - 1,500 users (1 min)
  - 2,000 users (2 min)
Total duration: 5 minutes
```

### Run Test

```bash
k6 run websocket-chat-capacity-test.js
```

### Expected Results

**With 1GB RAM / 1 CPU:**
- Max users: 1,500-2,000
- Total msg/s: ~300-400 (users × 0.2 msg/s)
- Latency p95: <2s

**With 2GB RAM / 2 CPU:**
- Max users: 3,000-4,000
- Total msg/s: ~600-800
- Latency p95: <1.5s

### Sample Output

```
✓ connected

     ws_connecting..................: avg=1.2s  p(95)=2.1s
     message_latency................: avg=850ms p(95)=1.8s
     
     messages_sent..................: 24000
     messages_received..............: 24000
     Peak connections...............: 2000

Chat capacity: 2,000 concurrent users
```

---

## Comparison: Throughput vs Chat

| Metric | Throughput Test | Chat Test |
|--------|----------------|-----------|
| **Goal** | Max speed | Max users |
| **Pattern** | Continuous sending | 1 msg/5s |
| **Connections** | 300 | 2,000 |
| **Msg/sec** | 937 | 400 |
| **Use case** | Trading, gaming | Chat, notifications |

---

## Success Criteria

### Throughput Test
✅ **Good:**
- Throughput > 700 msg/s
- p95 latency < 200ms
- 0% message loss
- All 300 connections stable

### Chat Test
✅ **Good:**
- Handles 2,000+ users
- p95 latency < 2s
- Connection success > 95%
- No disconnections during hold

---

## Troubleshooting

### Message Loss
```
Sent=1000, Received=950, Loss=5%
```
**Causes:**
- Graceful shutdown issues → Increase `gracefulStop` to 90s
- Buffer overflow → Increase WebSocket buffer size
- Network issues → Check for retransmits

**Fix:**
```javascript
gracefulStop: '90s',  // Give more time for pending messages
```

### Connection Failures
```
❌ VU 1250: Failed to connect (status=503)
```
**Causes:**
- Max connections limit reached
- Thread pool exhausted
- Resource limits (file descriptors)

**Fix:**
```bash
# Increase OS limits
ulimit -n 10000

# Increase app config
server.tomcat.max-connections=5000
```

### High Latency
```
p95 latency: 5,200ms
```
**Causes:**
- CPU overload
- GC pauses
- Blocking operations in message handler

**Fix:**
- Increase CPU cores
- Tune GC settings
- Make message handling async

---

## WebSocket vs REST/gRPC

**When to use WebSocket:**
- ✅ Real-time bidirectional communication
- ✅ Chat applications
- ✅ Live notifications
- ✅ Collaborative editing
- ✅ Gaming, trading platforms

**When to use REST/gRPC:**
- ✅ Request-response patterns
- ✅ CRUD operations
- ✅ Simpler infrastructure
- ✅ Better caching
- ✅ Standard HTTP benefits

---

## Notes

- WebSocket connections are stateful (unlike REST)
- Each connection consumes memory (~50-100KB)
- Plan capacity: 1GB RAM ≈ 2,000-3,000 connections max
- Use load balancer with sticky sessions for scaling
- Monitor connection count and memory usage

---

## Advanced Testing

For stress testing (finding breaking point):
```bash
k6 run websocket-stress-test.js
```

This will ramp up until the service fails, showing exact capacity limits.
