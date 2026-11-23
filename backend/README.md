# 后端适配补丁

本目录保存 SmartCanteen Spring Boot 后端为移动端提供的适配补丁。现有后端仍是独立服务，本目录不重复搭建完整工程，只保存可合入原工程的配置文件与脚本。

## CORS 配置

`src/main/java/com/smartcanteen/config/CorsConfig.java` 提供全局 `CorsConfigurationSource`。

使用时将文件复制到原后端工程，并确认 Spring Security 配置启用了 CORS：

```java
http.cors(cors -> cors.configurationSource(corsConfigurationSource()));
```

可通过 `application.yml` 覆盖允许的来源：

```yaml
app:
  cors:
    allowed-origins: http://localhost:5173,http://127.0.0.1:5173,http://10.0.2.2
```

若原后端包名不是 `com.smartcanteen.config`，复制时同步修改 `package` 声明。
