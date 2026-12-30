# 常见问题 Q&A

> 项目：网上景点门票预订系统（环境验证骨架）
> 环境：Windows 11 + VS Code + JDK 21（`D:\JDK21`）+ Maven Wrapper 3.9.9 + MySQL 8.0.45
> 记录时间：2026-12-29

---

## Q1：`mvnw.cmd` 是做什么用的？是自带的还是别人做的？

**A：** 它是 **Maven Wrapper 的 Windows 启动脚本**，不是 JDK 或 VS Code 自带的，也不是手写代码，而是用 Apache Maven 官方 Wrapper 插件生成的。项目最初只有 `HelloWorld.java`，没有它；2026-12-29 11:06 用下面的命令生成：

```
mvn -N wrapper:wrapper -Dmaven=3.9.9
```

生成的文件是一套三个：

| 文件 | 作用 |
| --- | --- |
| `mvnw.cmd`（57,856 字节） | Windows 下用 `.\mvnw.cmd ...` 启动，标准批处理脚本 |
| `mvnw`（57,875 字节） | Linux / macOS / Git Bash 用的 shell 版 |
| `.mvn/wrapper/maven-wrapper.properties` | 配置：Maven 3.9.9、下载地址指向阿里云镜像、`distributionType=only-script` |

工作流程：先读 `maven-wrapper.properties`，检查本机 `~/.m2/wrapper` 里有没有该版本 Maven；没有就下载，有就直接把后面的参数（`clean package` 等）交给 Maven 执行。

作用：组里三个人只要有 JDK，不用各自安装 Maven，也保证全组用同一版 3.9.9。脚本体积大只是因为它包含下载与校验逻辑，平时不需要读它。

---

## Q2：jar 包是什么？

**A：** JAR = Java ARchive，本质是 **zip 压缩包**（可用 7-Zip / WinRAR 打开查看）。里面按目录存放：

- 编译好的 `.class` 字节码；
- `src/main/resources` 下的资源（`application.yml`、`index.html`、`style.css`、`schema.sql`、`data.sql`）；
- `META-INF/MANIFEST.MF` 清单文件（记录启动类等信息）。

本项目 `package` 生成的是**可执行 fat jar**（`target\ticket-demo-0.0.1-SNAPSHOT.jar`，约 28.9 MB）：

- 普通 jar 只装自己的类，运行时要用 `java -cp "A.jar;B.jar;..."` 手动指定全部依赖；
- 我们的 jar 由 `spring-boot-maven-plugin` 把 Spring Boot、Thymeleaf、HikariCP、MySQL 驱动等依赖一并打进 `BOOT-INF/lib/`，并在清单里写好启动类，所以 `java -jar` 一条命令就能运行，拷到别的电脑也不用重新配依赖。自己的业务代码只有几十 KB，其余都是依赖。

源码与 jar 的区别：`src/` 是给人看、可修改的源码；jar 是给 JVM 运行的成品，可以由源码重新生成。`target/` 已写入 `.gitignore`，不提交到 Git。

---

## Q3：为什么要删上次的构建产物？每次运行都要删吗？

**A：不用每次删。** `clean` 只是删除 `target/` 目录。Maven 默认增量编译：改了哪个类就只重编哪个，`target/classes` 里的旧 class 不会碍事。

日常开发直接运行即可，不需要 `clean`：

```powershell
.\mvnw.cmd spring-boot:run
```

或者点 VS Code 里的 Run 按钮，它们都不删 `target/`。

只有以下情况才执行 `clean`（通常就是 `.\mvnw.cmd clean package`）：

1. 删除或改名过类、资源，`target/classes` 残留旧 `.class`，出现“代码改了还报旧错”或旧页面仍能访问；
2. 修改 `pom.xml`（依赖、插件）后出现奇怪的解析问题；
3. 切换分支 / 拉取别人代码后，想干净地完整验证一次；
4. 要交付或打最终 jar 时，避免压缩包里混入旧文件。

---

## Q4：`C:\Users\Lenovo\.m2\wrapper` 里缓存的 Maven 3.9.9 是怎么来的？Maven 是什么？

**A：**

**怎么来的：** 不是手工放的。生成 wrapper 后执行了一次 `.\mvnw.cmd -v`，脚本发现本机没有 Maven 3.9.9，就按 `maven-wrapper.properties` 里的阿里云地址下载 `apache-maven-3.9.9-bin.zip` 并解压到：

```
C:\Users\Lenovo\.m2\wrapper\dists\apache-maven-3.9.9\937e263b\
```

里面有完整的一套 Maven：`bin`、`boot`、`lib`、`conf`、`LICENSE`、`NOTICE`、`README.txt` 等。下载一次，之后一直复用。

**Maven 是什么：** Java 的**构建与依赖管理工具**，相当于 Java 界的 npm + 构建脚本。在本项目里负责四件事：

1. **依赖管理**：`pom.xml` 里写 `spring-boot-starter-web`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-jdbc`、`mysql-connector-j` 等坐标，Maven 自动把对应的 jar 及传递依赖下载到本地仓库 `C:\Users\Lenovo\.m2\repository`（当前约 171 MB）。
2. **固定构建流程**：`compile`（编译）、`test`（跑 JUnit）、`package`（打 jar）等标准阶段，不需要自己拼 `javac` 命令。
3. **统一目录约定**：`src/main/java` 放 Java 源码，`src/main/resources` 放配置与页面，`src/test/java` 放测试，`target/` 放构建产物。
4. **插件机制**：编译用 compiler 插件、打包用 jar 插件、生成可执行 jar 用 `spring-boot-maven-plugin`、`spring-boot:run` 也由插件提供。

整条链路：`mvnw.cmd`（找到 Maven）→ Maven 3.9.9（读 `pom.xml`，管理依赖，驱动编译、测试、打包）→ 产出 `target\ticket-demo-0.0.1-SNAPSHOT.jar`。

## Q5：Claude Code 的 Git 安全防护怎么配？为什么分三层？

三层，按“离危险最近 → 最远”排：

| 层 | 在哪生效 | 作用 |
| --- | --- | --- |
| 1. 权限规则 | 本机 Claude Code（`.claude/settings.json`，提交后全组共享） | 按命令前缀决定放行 / 弹确认 / 直接拒绝 |
| 2. 分支保护 | GitHub 服务端（网页 Settings → Branches） | 即使有人（或 Agent）绕过了第 1 层，force push 和直推 `main` 也上不去 |
| 3. 可恢复性 | 本地 git + VS Code | 真被改了也能找回来（reflog / Timeline） |

### 第 1 层：权限规则（已写入 `.claude/settings.json`）

- **allow（直接跑，不问）**：`git status / diff / log / show / add / commit / switch / fetch / pull / remote -v / rev-parse`，以及 `branch` 的只读形式（`-a`、`-v`、`-vv`、`--list`、`--show-current`）、`checkout -b`、`worktree list`。
- **ask（弹确认）**：`git push`、`merge`、`rebase`、`cherry-pick`、`revert`、`stash`、`tag`、`branch -d`。
- **deny（硬拒）**：`push --force / -f / --force-with-lease`、`reset --hard`、`reset --keep`、`clean`、`branch -D`、`checkout .`、`checkout -- <file>`、`restore`、`rm`、`gc`、`reflog expire`、`update-ref -d`、`filter-branch / filter-repo`。

规则优先级 `deny > ask > allow`；`deny` 和 `ask` 保存后立即生效，`allow` 需要每人在 VS Code 里点一次“信任此文件夹”后才生效；若规则文件语法错，Claude Code 启动时会直接报 Settings Error，用 `/status` 可确认已加载。

已知局限：这是**字符串前缀匹配**，不是语义解析。例如 `git push origin main --force`（把 `--force` 放后面）绕得过前缀为 `git push --force` 的 deny 条目——所以第 2 层不能省。

### 第 2 层：GitHub 分支保护（需仓库管理员在网页手动配）

GitHub 仓库 → Settings → Branches → Add branch protection rule：

1. Branch name pattern 填 `main`
2. 勾 Require a pull request before merging
3. 勾 Do not allow bypassing the above settings
4. 勾 Block force pushes（部分旧界面叫 Force pushes）
5. Create

这一步 Claude 没法代做（本机连 `gh` 都没装），且对全组生效。

### 第 3 层：误操作后怎么找回

```powershell
git reflog                      # 看最近操作历史，找回被 reset --hard / branch -D 抹掉的 commit 哈希
git switch -c rescue <哈希>     # 以找回的提交新建分支
git cherry-pick <哈希>          # 或把它摘回当前分支
```

- 已提交的 commit：`reset --hard`、`branch -D` 删掉的基本都在 `reflog` 里（默认保留 90 天）。
- 未提交的改动：git 救不了，用 VS Code 资源管理器右键文件 → **Open Timeline** → 选之前的版本 Restore（Local History）。
- 习惯：每次让 Claude 干活前先开 `feat/xxx` 分支，不在 `main` 上直接改；小步 commit，别攒一大坨。

---

## 附：本文涉及的常用命令与路径

```powershell
# 项目根目录下
.\mvnw.cmd -v                 # 查看 Maven 版本与使用的 JDK
.\mvnw.cmd compile            # 只编译
.\mvnw.cmd test               # 跑测试（会连 MySQL）
.\mvnw.cmd clean package      # 清理 + 测试 + 打包
.\mvnw.cmd spring-boot:run    # 从源码启动
java -jar target\ticket-demo-0.0.1-SNAPSHOT.jar   # 运行打包产物
```

| 路径 | 内容 |
| --- | --- |
| `C:\Users\Lenovo\.m2\wrapper\dists\apache-maven-3.9.9\937e263b` | Maven 3.9.9 程序本体 |
| `C:\Users\Lenovo\.m2\repository` | Maven 本地仓库（所有依赖 jar） |
| `C:\Users\Lenovo\.m2\settings.xml` | Maven 用户配置（阿里云镜像、UTF-8） |
| `C:\Users\Lenovo\Desktop\软件课设\target` | 构建产物（编译输出、可执行 jar），不入 Git |
