# Estágio 1: build do React (Vite) -> arquivos estáticos em /app/dist
FROM node:22-alpine AS build
WORKDIR /app

# Dependências primeiro, para aproveitar o cache do Docker
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# Estágio 2: nginx servindo o build
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
