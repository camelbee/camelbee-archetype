FROM node:18-alpine

# Set the working directory
WORKDIR /app

# Copy the package.json and install dependencies
COPY package.json /app/
RUN npm install

# Copy the rest of the application
COPY . /app

# Expose the port
EXPOSE 8081

# Start the server
CMD ["node", "server.js"]
