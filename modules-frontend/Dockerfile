FROM node:18-alpine as build

WORKDIR /app

# Copia dependências
COPY package.json package-lock.json ./
RUN npm install

# Copia código fonte
COPY . .

# Gera a pasta /dist com o bundle
RUN npm run build

# --- Stage 2: Production (Serve com Nginx) ---
FROM nginx:alpine

# Remove config default e aplica a nossa configuração SPA
RUN rm /etc/nginx/conf.d/default.conf
COPY nginx-frontend.conf /etc/nginx/conf.d/default.conf

# Copia os ficheiros gerados no Stage 1
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]