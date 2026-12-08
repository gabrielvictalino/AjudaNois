# Imagem do AjudaNois para o Render: o frontend é compilado e entregue pelo próprio backend.

FROM node:24-alpine AS frontend
WORKDIR /frontend
COPY ui-frontend/src/main/react/package.json ui-frontend/src/main/react/package-lock.json ./
RUN npm ci
COPY ui-frontend/src/main/react/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-25 AS backend
WORKDIR /app
COPY . .
COPY --from=frontend /frontend/dist ui-backend/src/main/resources/static
RUN mvn -B -q -pl ui-backend -am package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=backend /app/ui-backend/target/ajudanois-ui-backend-*.jar app.jar
# O servidor do Render usa o horário UTC; as datas e horas do sistema são as de Brasília.
# O plano do Render tem 512 MB: os limites abaixo deixam o Java inteiro caber nisso, com folga.
ENV JAVA_TOOL_OPTIONS="-Xmx192m -XX:+UseSerialGC -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=48m -XX:TieredStopAtLevel=1 -Xss512k -Duser.timezone=America/Sao_Paulo"
EXPOSE 8080
# Os links dos e-mails usam o endereço que o Render dá ao serviço, se AJUDANOIS_SITE não vier definida.
CMD ["sh", "-c", "if [ -z \"$AJUDANOIS_SITE\" ] && [ -n \"$RENDER_EXTERNAL_URL\" ]; then export AJUDANOIS_SITE=\"$RENDER_EXTERNAL_URL\"; fi; exec java -Dserver.port=${PORT:-8080} -jar app.jar"]
