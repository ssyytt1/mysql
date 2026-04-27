# 留言墙 (Message Wall)

一个基于 Spring Boot + MySQL 的在线留言墙应用。用户可以在网页上发布留言，系统随机展示一条留言，每次刷新不会与上一条重复。

## 功能

- 发布留言：输入内容点击按钮即可提交
- 随机展示：页面随机显示一条已有留言
- 不重复：连续刷新不会显示同一条留言
- 换一条：点击按钮刷新随机留言

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.4 + Spring Data JPA |
| 前端 | Thymeleaf + CSS 动画 |
| 数据库 | MySQL 8.x |
| 构建 | Maven |

## 项目结构

```
message-wall/
├── pom.xml                                        # Maven 依赖配置
├── src/main/java/com/example/messagewall/
│   ├── MessageWallApplication.java                # 启动类
│   ├── Message.java                               # 留言实体，映射 message 表
│   ├── MessageRepository.java                     # JPA 数据访问层
│   └── MessageController.java                     # 控制器：路由与业务逻辑
└── src/main/resources/
    ├── application.properties                     # 数据库连接等配置
    └── templates/
        └── index.html                             # 前端页面
```

## 本地运行

### 前置条件

- JDK 17+
- Maven 3.6+
- MySQL 8.x

### 启动步骤

1. 启动 MySQL 并创建数据库：

```bash
mysql -u root -e "CREATE DATABASE IF NOT EXISTS messages_db;"
```

2. 启动应用：

```bash
cd message-wall
mvn spring-boot:run
```

3. 浏览器访问 http://localhost:8080/

### 配置说明

数据库连接配置在 `src/main/resources/application.properties`，默认使用 root 无密码连接本地 MySQL：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/messages_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
```

如需修改，可直接编辑该文件，或通过启动参数覆盖：

```bash
mvn spring-boot:run \
  --spring.datasource.url=jdbc:mysql://localhost:3306/messages_db \
  --spring.datasource.username=your_user \
  --spring.datasource.password=your_password
```

## 部署到服务器

1. 打包：

```bash
mvn clean package -DskipTests
```

2. 上传 `target/message-wall-1.0.0.jar` 到服务器

3. 在服务器上安装 JDK + MySQL，创建 `messages_db` 数据库

4. 运行：

```bash
java -jar message-wall-1.0.0.jar \
  --spring.datasource.password=你的密码
```

5. 用 systemd 管理进程（可选），创建 `/etc/systemd/system/message-wall.service`：

```ini
[Unit]
Description=Message Wall App
After=network.target mysql.service

[Service]
ExecStart=/usr/bin/java -jar /opt/message-wall/message-wall-1.0.0.jar \
  --spring.datasource.password=你的密码
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable message-wall
sudo systemctl start message-wall
```

6. Nginx 反向代理（可选）：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    location / {
        proxy_pass http://127.0.0.1:8080;
    }
}
```

## 数据库表结构

```sql
CREATE TABLE message (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    content    VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```
