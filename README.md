# 网上景点门票预订系统（环境验证骨架）

技术栈：Spring Boot 3.5.16 + Java 21 + Thymeleaf + 原生 JDBC + MySQL 8 + Maven。

## 目录

```
pom.xml
src/main/java/com/example/demo
  ├── DemoApplication.java
  ├── entity/ScenicSpot.java     实体（手写 getter/setter，无 Lombok）
  ├── dao/ScenicDao.java         原生 JDBC 查询
  ├── service/ScenicService.java
  └── controller/HomeController.java
src/main/resources
  ├── application.yml            数据源、sql 初始化、thymeleaf
  ├── schema.sql                 建表（IF NOT EXISTS）
  ├── data.sql                   初始化 3 条景点（INSERT IGNORE）
  ├── templates/index.html       景点列表页
  └── static/css/style.css
src/test/java/com/example/demo/DemoApplicationTests.java
```

## 启动前确认

1. MySQL80 服务已启动（`Get-Service MySQL80` 为 Running）。
2. JDK 21 位于 `D:\JDK21`，`.vscode/settings.json` 已锁定 JavaSE-21。
3. 无需手工建库：连接串带 `createDatabaseIfNotExist=true`，首次启动自动建 `ticket_db`，并执行 `schema.sql` / `data.sql`。

## 三种运行方式

- VS Code：打开 `DemoApplication.java`，点 `main` 上方的 Run；或在 Spring Boot Dashboard 里启动 `ticket-demo`。
- 终端（项目根目录）：`.\mvnw.cmd spring-boot:run`
- 打包后运行：`.\mvnw.cmd -DskipTests package` 然后 `java -jar target\ticket-demo-0.0.1-SNAPSHOT.jar`

## 验证点

- 浏览器打开 <http://localhost:8080/>：表格显示 3 条景点（长白山景区 / 哈尔滨冰雪大世界 / 沈阳故宫）。
- 浏览器打开 <http://localhost:8080/api/scenics>：返回 JSON 数组。
- 数据库核对：`SELECT * FROM ticket_db.scenic_spot;`
- 单元测试：`.\mvnw.cmd test`（Spring 上下文 + 数据源加载）。
