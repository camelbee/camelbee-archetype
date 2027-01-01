#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
/**
 * WebSocket Chat Load Test
 * Pattern: Each VU sends at most 1 message every 5 seconds
 * Arrival: Gradual ramp-up (realistic user behavior)
 */

import ws from 'k6/ws';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const messagesSent = new Counter('messages_sent');
const messagesReceived = new Counter('messages_received');
const messageLatency = new Trend('message_latency');

const testData = JSON.parse(
  open('../../../src/integration-test/resources/data/inttest/api/json/orderevents/createorder/createorder-success-request.json')
);
const testDataString = JSON.stringify(testData);

// Chat behavior
const MESSAGE_INTERVAL_MS = 5000; // max 1 msg / 5 sec

export const options = {
  scenarios: {
    chat_test: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '1m', target: 500 },
        { duration: '1m', target: 1000 },
        { duration: '1m', target: 1500 },
        { duration: '2m', target: 2000 },
      ],
      gracefulRampDown: '30s',
    },
  },
  thresholds: {
    ws_connecting: ['p(95)<2500'],
    message_latency: ['p(95)<2000'],
  },
};

export default function () {

#if( $framework.contains("SPRINGBOOT"))
  const url = 'ws://localhost:8299/camelbee';
#elseif( $framework.equals("QUARKUS"))
  const url = 'ws://localhost:8080/camelbee';
#end

  let lastSendTime = 0;

#if($interfaceWebsocketDetails.contains("OAUTH"))
  // k6 run -e TOKEN=<access token>: the token has to last longer than the test
  const res = ws.connect(url, { headers: { Authorization: 'Bearer ' + __ENV.TOKEN } }, function (socket) {
#else
  const res = ws.connect(url, function (socket) {
#end
    socket.on('open', function () {
      lastSendTime = Date.now();
    });

    socket.on('message', function () {
      messagesReceived.add(1);

      const latency = Date.now() - lastSendTime;
      messageLatency.add(latency);
    });

    socket.on('error', function (e) {
      console.error(`VU ${__VU} socket error: ${e.error()}`);
    });

    socket.setInterval(function () {
      const now = Date.now();
      if (now - lastSendTime >= MESSAGE_INTERVAL_MS) {
        socket.send(testDataString);
        messagesSent.add(1);
        lastSendTime = now;
      }
    }, 200);
  });

  check(res, { connected: (r) => r && r.status === 101 });

  // Keep VU alive while the scenario runs
  sleep(300);
}
