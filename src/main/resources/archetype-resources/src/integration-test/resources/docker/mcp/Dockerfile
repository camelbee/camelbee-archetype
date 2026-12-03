FROM node:20-alpine

WORKDIR /app

# Zero npm dependencies — plain Node http module, no npm install needed
COPY package.json server.js /app/

EXPOSE 3001

CMD ["node", "server.js"]
