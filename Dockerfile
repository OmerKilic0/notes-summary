# 1️⃣ Temel imaj olarak OpenJDK 17 kullan
FROM openjdk:17-jdk-slim

# 2️⃣ Çalışma dizinini ayarla
WORKDIR /app

# 3️⃣ Maven Wrapper ve bağımlılık dosyalarını kopyala
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# 4️⃣ Maven bağımlılıklarını indir (önbelleğe alır)
RUN chmod +x mvnw
RUN ./mvnw dependency:resolve

# 5️⃣ Uygulama kaynaklarını kopyala
COPY src ./src

# 6️⃣ Uygulamayı build et
RUN ./mvnw clean package -DskipTests

# 7️⃣ Container çalıştırıldığında jar'ı çalıştır
CMD ["java", "-jar", "target/demo-0.0.1-SNAPSHOT.jar"]