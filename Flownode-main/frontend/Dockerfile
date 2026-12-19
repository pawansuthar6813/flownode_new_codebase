# Build Stage
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Production Stage
FROM nginx:alpine
# Copy the built assets to Nginx's default HTML folder
COPY --from=builder /app/dist /usr/share/nginx/html
# Copy custom Nginx configuration to handle React Router (SPA) routing
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose standard HTTP port
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
