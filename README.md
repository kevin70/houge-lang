# Houge Lang

Houge Lang 是公司内部 Java 项目可复用的基础类型与工具库。它独立构建，不依赖 Kiao 的构建配置，也不要求应用使用特定的 Web、数据库或依赖注入框架。

## 要求

- Java 27 或更高版本。
- 使用项目自带的 Gradle Wrapper 构建。
- 编译时由 Gradle 配置 Lombok 注解处理器；使用发布产物不需要 Lombok 运行时依赖。

## 构建

```bash
./gradlew --no-daemon build
./gradlew --no-daemon publishToMavenLocal
```

发布到本地 Maven 仓库后，可使用 `cool.houge:houge-lang:0.1.0-SNAPSHOT`。所有类型都在同一个 JAR 中。使用 `WebSupport` 时需要 `io.helidon.webserver:helidon-webserver:27.0.2`；使用 `HBeanRepository` 时需要 `io.ebean:ebean-api:19.6.0` 和 `io.ebean:ebean-querybean:19.6.0`。这些框架依赖在 Maven POM 中标记为可选，不会自动传递给使用者；Gradle 使用者也需要显式引入所需框架。远程仓库地址和凭据由发布环境配置，不保存在项目中。

例如只使用 Helidon 适配时，Gradle 应用添加：

```groovy
implementation 'cool.houge:houge-lang:0.1.0-SNAPSHOT'
implementation 'io.helidon.webserver:helidon-webserver:27.0.2'
```

不使用框架适配类时，只需引入 `cool.houge:houge-lang`。
Helidon 控制器实现 `cool.houge.lang.helidon.WebSupport` 后，可直接调用 `page(request)`、`dateRange(request)`、`queryInt(request, "count")` 等方法；原 `HelidonPageParameters` 已移除。

应用可以直接创建分页和日期区间，而不需要引入 HTTP 或数据库依赖：

```java
import cool.houge.lang.page.Page;
import cool.houge.lang.page.Sort;
import cool.houge.lang.time.DateRange;
import java.time.ZoneId;

var page = Page.of(2, 50, false, Sort.builder().desc("createdAt").build());
var range = DateRange.ofNullable("2026-04-12", "2026-04-13");
long offset = page.offset();
var start = range.from(ZoneId.of("Asia/Shanghai")).orElseThrow();
```

## 模块内容

| 包 | 内容 |
| --- | --- |
| `cool.houge.lang.time` | 多格式时间解析、每日时间边界、日期区间。 |
| `cool.houge.lang.page` | 分页、排序、字段白名单及基于 Sqids 的游标。 |
| `cool.houge.lang.error` | 业务错误码、扩展错误码及业务异常。 |
| `cool.houge.lang` | 环境、权限动作、OSS 引用、展示枚举、Base58、URI 与文本工具，以及请求/操作元数据接口。 |

日期区间的两端均包含在内。转换为时间点时建议显式传入 `ZoneId`；不传时使用运行机器的默认时区。`Page`、`Sort` 与 `SortFields` 均不依赖框架；同一 JAR 中的 `WebSupport` 和 `HBeanRepository` 提供可选的框架适配。仓储子类可使用 `HBeanRepository.sortFields` 从 Ebean 查询属性创建排序白名单。`Metadata` 的 User-Agent 等字段由应用实现，本库不规定 HTTP 请求头或客户端格式。

## 约定与来源

本项目从 `kiao-base` 的通用能力提炼而来，代码及测试独立维护，不修改或依赖 Kiao 工程。`BizCodes` 保留原有数字编码；权限动作仅定义动作，不包含应用权限目录。`Env.current()` 首次调用时依次读取 `HOUGE_ENV` 环境变量、`houge.env` 系统属性，未配置时返回 `DEV`；结果在进程中缓存，不读取其他环境配置键。`OssRef` 仅表示对象引用，访问 URL 生成和权限校验由使用方负责。

Sqids 使用官方 `org.sqids:sqids:0.1.0`（MIT），不复制 `org.sqids` 源码。`Base58` 源自 bitcoinj（Apache 2.0），原版权声明与许可文本随源码和 JAR 提供；详情见 `META-INF/NOTICE`。`Sort` 在本项目中独立实现，不复制原文件。游标和 Base58 是可逆编码，不可用于隐藏敏感数据。

## CI 与 Maven Central 发布

GitHub Actions 在分支推送和 Pull Request 时使用 JDK 27 与 Gradle 9.9.3 执行 `gradle --no-daemon build`。CI 安装 Gradle 后直接调用 `gradle`，不使用项目的 Gradle Wrapper。

Axion Release 根据 Git 标签计算构建版本：没有发布标签的提交使用 `-SNAPSHOT` 版本，标签 `v1.2.3` 对应正式版本 `1.2.3`。推送该格式的标签会构建、签名并自动发布到 Maven Central；普通推送不触发发布。发布前必须在 [Central Portal](https://central.sonatype.com/) 验证 `cool.houge` 命名空间，准备可公开查询的 GPG 公钥，并在 GitHub Actions 中配置以下仓库 secrets：

运行 `gradle --no-daemon currentVersion -Prelease.quiet` 可查看当前版本。`gradle release` 会创建并推送 Git 标签，从而触发正式发布；只有在已配置 Git 远端且准备发布时才运行。

| Secret | 用途 |
| --- | --- |
| `MAVEN_CENTRAL_USERNAME` | Central Portal 生成的发布 token 用户名。 |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal 生成的发布 token 密码。 |
| `SIGNING_IN_MEMORY_KEY` | ASCII-armored GPG 私钥全文。 |

仓库地址为 `https://github.com/kevin70/houge-lang`。Maven Central 是公开仓库，发布后任何人都可以下载制品。本地构建仍可使用项目自带的 `./gradlew`。
