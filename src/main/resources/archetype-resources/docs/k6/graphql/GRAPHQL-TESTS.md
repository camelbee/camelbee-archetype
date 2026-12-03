# GraphQL Performance Test

## Overview

Tests the maximum throughput of CamelBee's GraphQL endpoint.

## Test File

**`graphql-throughput-test.js`**

## What It Tests

- **Maximum request/sec capacity** - How fast can the service process GraphQL mutations?
- **Latency under load** - Response time at peak throughput
- **Error rate** - Percentage of requests with GraphQL errors

## Configuration

```javascript
VUs: 200 virtual users
Iterations: 150 per VU
Total Requests: 200 × 150 × 100 = 3,000,000 requests
Duration: ~2 minutes (maxDuration)
```

## Endpoint

- **URL**: `http://localhost:8080/graphql`
- **Method**: POST
- **Content-Type**: application/json

## Test Data

Uses GraphQL mutation from:
```
../../../src/integration-test/resources/data/inttest/api/graphql/createorder/createorder-success-request.json
```

Contains:
- `query`: CreateOrder mutation definition
- `variables`: Order input with customer, items, delivery info

## GraphQL Mutation

```graphql
mutation CreateOrder($input: OrderInput!) {
  createOrder(input: $input) {
    id
    orderNumber
    status
    totalAmount
  }
}
```

## Run Test

```bash
k6 run graphql-throughput-test.js
```

## Expected Results

**With 1GB RAM / 1 CPU:**
- Throughput: 1,200-1,600 req/s
- Latency p95: 80-100ms

**With 2GB RAM / 2 CPU:**
- Throughput: 3,500-4,500 req/s
- Latency p95: 40-60ms

## Success Criteria

✅ **Good Results:**
- Throughput > 1,200 req/s
- p95 latency < 100ms
- No GraphQL errors
- Success rate > 99%

⚠️ **Needs Investigation:**
- Throughput < 900 req/s
- p95 latency > 200ms
- GraphQL errors present
- Success rate < 95%

## Sample Output

```
✓ status is 200
✓ no errors

     checks.........................: 100.00%
     http_req_duration..............: avg=48ms  p(95)=88ms
     http_req_failed................: 0.00%
     
     requests_sent..................: 175000
     requests_received..............: 174650
     request_latency................: avg=46ms  p(95)=85ms

Throughput: 1,485 req/s
```

## GraphQL Error Detection

Test validates:
```javascript
'no errors': (r) => {
  const body = JSON.parse(r.body);
  return !body.errors;
}
```

GraphQL errors array indicates:
```json
{
  "errors": [
    {
      "message": "Field validation failed",
      "path": ["createOrder", "input", "items"],
      "extensions": {
        "code": "BAD_USER_INPUT"
      }
    }
  ]
}
```

## GraphQL vs REST Performance

**Similarities:**
- Both use JSON over HTTP
- Similar payload sizes
- Comparable parsing overhead
- Nearly identical throughput

**GraphQL Advantages:**
- Request exactly what you need (no over-fetching)
- Single endpoint for all operations
- Strong typing via schema
- Better frontend developer experience

**GraphQL Disadvantages:**
- Slightly more complex to cache
- Query complexity can vary widely
- Potential for expensive queries
- Learning curve for backend devs

## Throughput Comparison

```bash
k6 run rest-throughput-test.js      # ~1,500 req/s
k6 run graphql-throughput-test.js   # ~1,485 req/s (essentially the same)
```

Performance is nearly identical because:
- Both use JSON serialization
- Same HTTP transport
- Similar processing logic
- Payload sizes comparable

## When to Use GraphQL

✅ **Use GraphQL when:**
- Multiple clients need different data shapes
- Mobile apps need precise data control
- Frontend teams want flexibility
- You need real-time subscriptions
- Complex nested relationships exist

❌ **Use REST when:**
- Simple CRUD operations
- Fixed data requirements
- Easier caching requirements
- Team unfamiliar with GraphQL
- Public API (REST is more standard)

## Troubleshooting

### GraphQL Schema Errors
```json
{
  "errors": [{
    "message": "Cannot query field 'xyz' on type 'Order'"
  }]
}
```
**Fix**: Verify schema matches test mutation

### Variable Validation Errors
```json
{
  "errors": [{
    "message": "Variable '$input' expected value of type 'OrderInput!'"
  }]
}
```
**Fix**: Check variables structure in test data file

### Low Throughput
- Profile GraphQL resolver performance
- Check for N+1 query problems
- Use DataLoader for batching
- Optimize database queries

## Notes

- This test uses mutations (writes), not queries (reads)
- Query performance may differ based on complexity
- GraphQL queries can request minimal or maximal data
- Use GraphQL subscriptions for WebSocket-like real-time features
