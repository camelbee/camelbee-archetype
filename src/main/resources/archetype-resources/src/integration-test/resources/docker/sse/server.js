const express = require('express');
const bodyParser = require('body-parser');
const cors = require('cors');

const app = express();
const port = 8081;

app.use(bodyParser.json());
app.use(cors());

let clients = [];
let messages = [];

// Function to send SSE event to all clients
function sendEventsToAll(message) {
    clients.forEach(client => client.res.write(`data: ${JSON.stringify(message)}\n\n`));
}

// SSE endpoint for clients to listen to events
app.get('/events', (req, res) => {
    res.setHeader('Content-Type', 'text/event-stream');
    res.setHeader('Cache-Control', 'no-cache');
    res.setHeader('Connection', 'keep-alive');
    res.flushHeaders(); // flush the headers to establish SSE connection

    // Send existing messages to new client
    messages.forEach(message => res.write(`data: ${JSON.stringify(message)}\n\n`));

    const clientId = Date.now();
    const newClient = { id: clientId, res };
    clients.push(newClient);

    req.on('close', () => {
        clients = clients.filter(client => client.id !== clientId);
    });
});

// REST endpoint to send a message as an SSE event
app.post('/send', (req, res) => {
    const newMessage = {
        text: req.body.message,
        timestamp: new Date()
    };

    messages.push(newMessage);

    // Broadcast message to all SSE clients
    sendEventsToAll(newMessage);

    res.status(200).json({ message: 'Message sent via SSE' });
});

app.listen(port, () => {
    console.log(`SSE server running at http://localhost:${port}`);
});
