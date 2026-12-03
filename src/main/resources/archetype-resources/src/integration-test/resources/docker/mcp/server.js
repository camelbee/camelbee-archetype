/**
 * Minimal deterministic MCP (Model Context Protocol) server test double.
 *
 * Backs the LANGCHAIN4JAGENT backend's optional MCP tool-calling flag in integration and
 * black-box tests. Implements just enough of the MCP Streamable HTTP transport
 * (single POST endpoint, JSON responses) to serve the initialize -> tools/list -> tools/call
 * handshake that the agent's McpClient performs.
 *
 * This is deliberately NOT the application's own MCP interface (which HOSTS an MCP server for
 * inbound requests) — this container stands in for a REMOTE MCP server that the agent CALLS.
 *
 * Zero npm dependencies — plain Node http module, so the Docker build needs no network access.
 */
const http = require('http');

const PORT = process.env.PORT || 3001;

const TOOLS = [
  {
    name: 'getOrderDiscount',
    description: 'Returns the discount percentage that applies to an order for a given sales channel.',
    inputSchema: {
      type: 'object',
      properties: {
        salesChannel: {
          type: 'string',
          description: 'The sales channel of the order, e.g. ONLINE or STORE.'
        }
      },
      required: []
    }
  }
];

function jsonRpcResult(id, result) {
  return JSON.stringify({ jsonrpc: '2.0', id: id, result: result });
}

function jsonRpcError(id, code, message) {
  return JSON.stringify({ jsonrpc: '2.0', id: id, error: { code: code, message: message } });
}

function handleMessage(message) {
  switch (message.method) {
    case 'initialize':
      return jsonRpcResult(message.id, {
        protocolVersion: (message.params && message.params.protocolVersion) || '2025-03-26',
        capabilities: { tools: {} },
        serverInfo: { name: 'camelbee-mcp-mock', version: '1.0.0' }
      });
    case 'ping':
      return jsonRpcResult(message.id, {});
    case 'tools/list':
      return jsonRpcResult(message.id, { tools: TOOLS });
    case 'tools/call': {
      const toolName = message.params && message.params.name;
      if (toolName !== 'getOrderDiscount') {
        return jsonRpcError(message.id, -32602, 'Unknown tool: ' + toolName);
      }
      // Deterministic response so tests can assert the tool-call loop end to end
      return jsonRpcResult(message.id, {
        content: [{ type: 'text', text: '{"discountPercent": 10}' }],
        isError: false
      });
    }
    default:
      return jsonRpcError(message.id, -32601, 'Method not found: ' + message.method);
  }
}

const server = http.createServer((req, res) => {
  if (req.method === 'GET' && req.url === '/health') {
    res.writeHead(200, { 'Content-Type': 'text/plain' });
    res.end('ok');
    return;
  }

  if (req.url !== '/mcp' && !req.url.startsWith('/mcp?')) {
    res.writeHead(404, { 'Content-Type': 'text/plain' });
    res.end('not found');
    return;
  }

  if (req.method === 'GET') {
    // This server does not offer a standalone SSE stream — 405 per the Streamable HTTP spec
    res.writeHead(405, { 'Content-Type': 'text/plain' });
    res.end('method not allowed');
    return;
  }

  if (req.method === 'DELETE') {
    // Session termination — stateless server, nothing to do
    res.writeHead(200);
    res.end();
    return;
  }

  if (req.method !== 'POST') {
    res.writeHead(405, { 'Content-Type': 'text/plain' });
    res.end('method not allowed');
    return;
  }

  let body = '';
  req.on('data', (chunk) => { body += chunk; });
  req.on('end', () => {
    let message;
    try {
      message = JSON.parse(body);
    } catch (e) {
      res.writeHead(400, { 'Content-Type': 'application/json' });
      res.end(jsonRpcError(null, -32700, 'Parse error'));
      return;
    }

    console.log('MCP <- ' + (message.method || 'response') + (message.id !== undefined ? ' (id=' + message.id + ')' : ''));

    // Notifications (no id) get 202 Accepted with no body
    if (message.id === undefined || message.id === null) {
      res.writeHead(202);
      res.end();
      return;
    }

    const response = handleMessage(message);
    console.log('MCP -> ' + response);
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(response);
  });
});

server.listen(PORT, () => {
  console.log('CamelBee MCP mock server listening on port ' + PORT);
  console.log('MCP_MOCK_READY');
});
