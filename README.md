unzip springboot-mvc-demo-mysql-docker.zip
cd springboot-mvc-demo

# สร้างและรันทุกบริการ
docker compose up --build
แอป: http://localhost:8080

ฐานข้อมูล: localhost:3306

DB: mvcdemo

User/Pass: mvcdemo / mvcdemo

Root pass: root

โปรไฟล์ & คอนฟิก
รันธรรมดา (dev, H2):

bash
คัดลอก
แก้ไข
mvn spring-boot:run
รันกับ MySQL (นอก Docker):
ตั้งค่า env แล้วเปิดโปรไฟล์ mysql

bash
คัดลอก
แก้ไข
export SPRING_PROFILES_ACTIVE=mysql
export DB_HOST=127.0.0.1
export DB_PORT=3306
export DB_NAME=mvcdemo
export DB_USER=mvcdemo
export DB_PASS=mvcdemo
mvn spring-boot:run
application-mysql.yml จะอ่านค่าจาก ENV:

yaml
คัดลอก
แก้ไข
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:mysql}:${DB_PORT:3306}/${DB_NAME:mvcdemo}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Bangkok&characterEncoding=utf8&useUnicode=true
    username: ${DB_USER:mvcdemo}
    password: ${DB_PASS:mvcdemo}
