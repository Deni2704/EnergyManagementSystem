
FROM node:20-alpine AS frontend_builder

WORKDIR /app

COPY package.json package-lock.json ./

RUN npm install

COPY . .

RUN npm run build



FROM nginx:stable-alpine

RUN rm /etc/nginx/conf.d/default.conf


COPY --from=frontend_builder /app/build /usr/share/nginx/html

COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]