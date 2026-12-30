# leyou

乐优商城（B2C）微服务后端项目，基于 Spring Boot + Spring Cloud 搭建。

## 技术栈

- Java + Maven 多模块（含 Maven Wrapper）
- Spring Boot / Spring Cloud
- MyBatis / 通用 Mapper / PageHelper
- MySQL（`mysql-connector-java`）
- FastDFS 客户端（`fastdfs-client`）
- Apache Commons Lang3

## 模块结构

```text
.
├── ly-registry/           # 注册中心服务
├── ly-api-gateway/        # API 网关服务
├── ly-common/             # 公共工具、异常与通用模型
├── ly-item/               # 商品服务模块
│   ├── ly-item-interface/ # 对外接口与实体
│   └── ly-item-service/   # 商品业务实现
├── ly-upload/             # 文件/图片上传服务
├── mvnw / mvnw.cmd        # Maven Wrapper
└── pom.xml                # 父级 POM 与依赖版本管理
```

## 构建

```bash
./mvnw clean package -DskipTests
```
