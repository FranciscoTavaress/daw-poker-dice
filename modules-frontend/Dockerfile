# Usa uma imagem leve do Node.js
FROM node:18-alpine

# Define a pasta de trabalho dentro do contentor
WORKDIR /app

# Copia os ficheiros de dependências primeiro (para cache eficiente)
COPY package.json package-lock.json ./

# Instala as dependências
RUN npm install

# Copia o resto do código
COPY . .

# Expõe a porta 5173 (padrão do Vite)
EXPOSE 5173

# O comando para arrancar (--host é OBRIGATÓRIO no Docker)
CMD ["npm", "run", "dev", "--", "--host"]