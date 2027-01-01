#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
/**
 * WebSocket Persistent Connections Test (Ramping)
 * Tests: Gradually ramp up to 300 connections, hold, then ramp down
 * Fixed: Increased gracefulStop to prevent message loss during ramp-down
 */

import ws from 'k6/ws';
import { check } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const messagesSent = new Counter('messages_sent');
const messagesReceived = new Counter('messages_received');
const messageLatency = new Trend('message_latency');

const testData = JSON.parse(open('../../../src/integration-test/resources/data/inttest/api/json/orderevents/createorder/createorder-success-request.json'));
const testDataString = JSON.stringify(testData);

export const options = {
  scenarios: {
    persistent_ramping: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '10s', target: 300 },   // Ramp up to 300
        { duration: '2m', target: 300 },    // Hold at 300 for 2 minutes
        { duration: '10s', target: 0 },     // Ramp down to 0
      ],
      gracefulStop: '60s',  // Increased from 30s - gives VUs more time to receive final responses
    },
  },
  thresholds: {
    'ws_connecting': ['p(95)<1000'],
    'message_latency': ['p(95)<1000', 'p(99)<2000'],
  },
};

export default function () {

#if( $framework.contains("SPRINGBOOT"))
  const url = 'ws://localhost:8299/camelbee';
#elseif( $framework.equals("QUARKUS"))
  const url = 'ws://localhost:8080/camelbee';
#end

  let sentCount = 0;
  let receivedCount = 0;
  let startTime = Date.now();
  let lastSendTime = 0;
  let connectionSuccessful = false;

#if($interfaceWebsocketDetails.contains("OAUTH"))
  // k6 run -e TOKEN=<access token>: the token has to last longer than the test
  const response = ws.connect(url, { headers: { Authorization: 'Bearer ' + __ENV.TOKEN } }, function (socket) {
#else
  const response = ws.connect(url, function (socket) {
#end
    socket.on('open', function () {
      connectionSuccessful = true;
      startTime = Date.now();
      console.log(`VU ${__VU}: Connected (current active VUs: ${__VU})`);

      // Send first message
      socket.send(testDataString);
      messagesSent.add(1);
      sentCount++;
      lastSendTime = Date.now();
    });

    socket.on('message', function (data) {
      check(data, { 'message received': (m) => m !== null });
      messagesReceived.add(1);
      receivedCount++;

      // Record latency
      const latency = Date.now() - lastSendTime;
      messageLatency.add(latency);

      // Continue sending (request-reply pattern: wait for response before next send)
      socket.send(testDataString);
      messagesSent.add(1);
      sentCount++;
      lastSendTime = Date.now();
    });

    socket.on('close', function () {
      const elapsed = (Date.now() - startTime) / 1000;
      const loss = sentCount > 0 ? ((sentCount - receivedCount) / sentCount * 100).toFixed(2) : 0;
      console.log(`VU ${__VU}: Closed after ${elapsed.toFixed(1)}s. Sent=${sentCount}, Received=${receivedCount}, Loss=${loss}%`);
    });

    socket.on('error', function (e) {
      console.error(`VU ${__VU}: WebSocket error:`, e);
    });
  });

  check(connectionSuccessful, {
    'connection established': (success) => success === true
  });
}
