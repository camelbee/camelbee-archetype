# SOAP Performance Test

## Overview

Tests the maximum throughput of CamelBee's SOAP web service endpoint.

## Test File

**`soap-throughput-test.js`**

## What It Tests

- **Maximum request/sec capacity** - How fast can the service process SOAP requests?
- **Latency under load** - Response time at peak throughput
- **Success rate** - Percentage of requests without SOAP faults

## Configuration

```javascript
VUs: 200 virtual users
Iterations: 150 per VU
Total Requests: 200 × 150 × 100 = 3,000,000 requests
Duration: ~2 minutes (maxDuration)
```

## Endpoint

- **URL**: `http://localhost:8080/soap/order-soap-service/v1`
- **Protocol**: SOAP 1.1
- **Content-Type**: application/xml
- **SOAPAction**: `""` (empty string for document/literal)

## Test Data

Uses SOAP envelope from:
```
../../../src/integration-test/resources/data/inttest/api/soap/createorder/createorder-success-request.xml
```

Contains:
- SOAP 1.1 envelope with namespaces
- CreateOrder operation
- Order with 10 line items
- Full XML structure

## Run Test

```bash
k6 run soap-throughput-test.js
```

## Expected Results

**With 1GB RAM / 1 CPU:**
- Throughput: 800-1,200 req/s
- Latency p95: 100-150ms

**With 2GB RAM / 2 CPU:**
- Throughput: 2,500-3,500 req/s
- Latency p95: 50-80ms

## Success Criteria

✅ **Good Results:**
- Throughput > 800 req/s
- p95 latency < 150ms
- No SOAP faults
- Success rate > 99%

⚠️ **Needs Investigation:**
- Throughput < 600 req/s
- p95 latency > 250ms
- SOAP faults present
- Success rate < 95%

## Sample Output

```
✓ status is 200
✓ no soap fault

     checks.........................: 100.00%
     http_req_duration..............: avg=55ms  p(95)=125ms
     http_req_failed................: 0.00%
     
     requests_sent..................: 150000
     requests_received..............: 149700
     request_latency................: avg=53ms  p(95)=120ms

Throughput: 945 req/s
```

## SOAP Fault Detection

Test validates:
```javascript
'no soap fault': (r) => 
  r.body && 
  !r.body.includes('soap:Fault') && 
  !r.body.includes('soapenv:Fault')
```

Common SOAP faults indicate:
- `soap:Server` - Server-side error
- `soap:Client` - Invalid request
- `soap:VersionMismatch` - Wrong SOAP version

## Why SOAP is Slower Than REST

- **XML Overhead**: 3-5x larger than JSON
- **Parsing Cost**: XML parsing is slower
- **Verbosity**: More data to serialize/deserialize
- **Complexity**: SOAP envelope wrapping

**Payload comparison for same order:**
```
JSON (REST):    2.5 KB
Protobuf (gRPC): 1.2 KB
XML (SOAP):     6.8 KB  ← 2.7x larger than JSON
```

## When to Use SOAP

✅ **Use SOAP when:**
- Integrating with legacy systems
- Formal contracts required (WSDL)
- Enterprise B2B integrations
- WS-Security needed
- Transactional reliability required

❌ **Avoid SOAP for:**
- New APIs (use REST or gRPC)
- Mobile apps (too heavy)
- High-throughput systems
- Modern microservices

## Troubleshooting

### SOAP Faults
Check response body for fault details:
```xml
<soap:Fault>
  <faultcode>soap:Server</faultcode>
  <faultstring>Error message</faultstring>
</soap:Fault>
```

### SOAPAction Issues
If getting 500 errors, try setting specific SOAPAction:
```javascript
'SOAPAction': '"http://www.camelbee.io/orders/CreateOrder"'
```

### Namespace Problems
Verify WSDL matches test data namespaces

## Compare All Protocols

```bash
k6 run grpc-throughput-test.js      # ~2,000 req/s (fastest)
k6 run rest-throughput-test.js      # ~1,500 req/s
k6 run graphql-throughput-test.js   # ~1,400 req/s
k6 run mcp-throughput-test.js       # ~1,400 req/s
k6 run soap-throughput-test.js      # ~900 req/s (slowest)
```

## Notes

- SOAP performance is still competitive for legacy integration
- Apache CXF (used by Camel) has excellent SOAP optimization
- Consider REST or gRPC for new services
- SOAP remains relevant for enterprise B2B scenarios
