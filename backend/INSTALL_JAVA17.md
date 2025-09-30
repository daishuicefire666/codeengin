# 安装 Java 17 指南

要解决 "Fatal error compiling: 错误: release version 17 not supported" 错误，您需要安装 Java 17。

## Windows 系统安装 Java 17

### 方法 1：使用官方 JDK

1. 访问 Oracle 官方网站下载 JDK 17：https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
   - 注意：需要 Oracle 账号登录
   - 选择适合您 Windows 系统的安装包（如 Windows x64 Installer）

2. 下载后运行安装程序，按照向导完成安装

3. 设置环境变量：
   - 右键点击"此电脑"，选择"属性"
   - 点击"高级系统设置"
   - 点击"环境变量"
   - 在"系统变量"部分，新建或编辑 `JAVA_HOME` 变量，设置为 JDK 安装路径（例如 `C:\Program Files\Java\jdk-17`）
   - 编辑 `Path` 变量，添加 `%JAVA_HOME%\bin`
   - 点击"确定"保存所有更改

### 方法 2：使用 OpenJDK

1. 访问 Adoptium 网站下载 OpenJDK 17：https://adoptium.net/
   - 选择 Java 17 版本
   - 选择适合您系统的安装包

2. 下载后运行安装程序，按照向导完成安装
   - 安装过程中确保选择"设置 JAVA_HOME 环境变量"选项

### 方法 3：使用 SDKMAN（适用于 WSL 或 Git Bash）

如果您使用 WSL 或 Git Bash：

```bash
# 安装 SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# 安装 Java 17
sdk install java 17.0.7-tem
```

## 验证安装

安装完成后，打开新的命令提示符或 PowerShell 窗口，运行：

```bash
java -version
```

应该显示类似以下内容：

```
openjdk version "17.0.7" 2023-04-18
OpenJDK Runtime Environment Temurin-17.0.7+7 (build 17.0.7+7)
OpenJDK 64-Bit Server VM Temurin-17.0.7+7 (build 17.0.7+7, mixed mode, sharing)
```

## 在 IntelliJ IDEA 或其他 IDE 中配置 Java 17

如果您使用 IDE 开发：

1. 打开项目设置/首选项
2. 找到 Java/JDK 配置部分
3. 添加或选择 Java 17 作为项目 SDK
4. 应用更改并重启 IDE

## 多版本 Java 管理

如果您需要在系统中维护多个 Java 版本，可以考虑使用：

- Windows: 使用 [jEnv for Windows](https://github.com/FelixSelter/JEnv-for-Windows)
- WSL/Git Bash: 使用 SDKMAN 