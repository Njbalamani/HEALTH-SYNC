FROM node:20-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
ARG VITE_API_URL=http://localhost:8080/api/v1
RUN printf 'VITE_API_URL=%s\n' "$VITE_API_URL" > .env.production
RUN npm run build

FROM nginx:1.27-alpine
COPY --from=nginx /nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
HEALTHCHECK --interval=15s --timeout=5s --retries=10 CMD wget -q --spider http://localhost/healthz || exit 1
