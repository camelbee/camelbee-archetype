/**
 * SOAP Throughput Test - Max Speed
 * Tests: How fast can you process SOAP requests?
 */

import http from 'k6/http';
import { check } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const requestsSent = new Counter('requests_sent');
const requestsReceived = new Counter('requests_received');
const requestLatency = new Trend('request_latency');

const testData = open('../../../src/integration-test/resources/data/inttest/api/soap/createorder/createorder-success-request.xml');

export const options = {
  scenarios: {
    throughput_test: {
      executor: 'per-vu-iterations',
      vus: 200,
      iterations: 150,
      maxDuration: '2m',
    },
  },
  thresholds: {
    'http_req_duration': ['p(95)<1000'],
  },
};

export default function () {
  const url = 'http://localhost:8080/soap/order-soap-service/v1';
  const params = {
    headers: {
      'Content-Type': 'application/xml',
      'SOAPAction': '""',  // Empty SOAPAction (standard for document/literal)
    },
  };

  const requestsToSend = 100;
  let sentCount = 0;
  let receivedCount = 0;

  for (let i = 0; i < requestsToSend; i++) {
    const startTime = Date.now();
    const response = http.post(url, testData, params);
    
    requestsSent.add(1);
    sentCount++;
    
    const success = check(response, {
      'status is 200': (r) => r.status === 200,
      'no soap fault': (r) => r.body && !r.body.includes('soap:Fault') && !r.body.includes('soapenv:Fault'),
    });
    
    if (success) {
      requestsReceived.add(1);
      receivedCount++;
      requestLatency.add(Date.now() - startTime);
    }
  }
  
  console.log(`VU ${__VU}: Sent=${sentCount}, Received=${receivedCount}`);
}
