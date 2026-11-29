FROM node:20 AS frontend-build
WORKDIR /app/findit-frontend
COPY findit-frontend/package*.json ./
RUN npm install
COPY findit-frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /app
COPY findit-backend/ ./findit-backend/
COPY --from=frontend-build /app/findit-frontend/dist ./findit-backend/src/main/resources/static/
WORKDIR /app/findit-backend
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend-build /app/findit-backend/target/*.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
