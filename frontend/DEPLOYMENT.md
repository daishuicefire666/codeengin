# 部署指南

本指南将帮助您将前端应用程序部署到生产环境，并正确处理跨域请求和 Cookie 共享问题。

## 构建应用

要构建用于生产环境的应用程序，请运行以下命令：

```bash
# 安装依赖
npm install

# 构建生产版本
npm run build
```

构建完成后，所有静态文件将位于 `dist` 目录中。

## 部署方法

### 方法一：使用 Nginx 反向代理（推荐）

这是处理跨域问题的最佳方案，因为它可以在服务器端处理所有跨域请求。

1. 将 `dist` 目录中的所有文件复制到您的 web 服务器。
2. 使用项目中提供的 `nginx.conf.example` 作为 Nginx 配置的基础。
3. 根据您的实际情况修改 Nginx 配置文件：
   - 更改 `server_name` 为您的实际域名
   - 更新 `root` 指向您的应用程序文件的实际路径
   - 如果需要，配置 SSL 证书

关键配置是 `/dolphinscheduler/` 位置块，它将请求代理到 DolphinScheduler 服务器，并正确处理 Cookie 转发：

```nginx
location /dolphinscheduler/ {
    proxy_pass http://dolphinscheduler.5gfusion.com/dolphinscheduler/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    
    # 启用 cookie 传递
    proxy_cookie_domain dolphinscheduler.5gfusion.com $host;
    proxy_cookie_path /dolphinscheduler /dolphinscheduler;
    
    # 处理跨域预检请求
    if ($request_method = 'OPTIONS') {
        add_header 'Access-Control-Allow-Origin' '*';
        add_header 'Access-Control-Allow-Methods' 'GET, POST, OPTIONS, PUT, DELETE';
        add_header 'Access-Control-Allow-Headers' 'DNT,X-CustomHeader,Keep-Alive,User-Agent,X-Requested-With,If-Modified-Since,Cache-Control,Content-Type,Authorization';
        add_header 'Access-Control-Allow-Credentials' 'true';
        add_header 'Access-Control-Max-Age' 1728000;
        add_header 'Content-Type' 'text/plain charset=UTF-8';
        add_header 'Content-Length' 0;
        return 204;
    }
}
```

### 方法二：前端直接访问 DolphinScheduler API

如果无法使用 Nginx 反向代理，您需要确保 DolphinScheduler 服务器已配置适当的 CORS 头信息。

请联系 DolphinScheduler 的管理员，确保它的 API 服务器添加了以下响应头：

```
Access-Control-Allow-Origin: https://your-app-domain.com
Access-Control-Allow-Methods: GET, POST, OPTIONS, PUT, DELETE
Access-Control-Allow-Headers: Content-Type, Authorization
Access-Control-Allow-Credentials: true
```

注意：`Access-Control-Allow-Origin` 不能设置为 `*` 如果您需要发送凭证（cookies）。它必须是一个具体的域名。

## 确保 HTTPS

为了在现代浏览器中正确处理跨域 Cookie（特别是带有 `SameSite=None` 属性的 Cookie），您必须使用 HTTPS。

1. 获取 SSL 证书（可以使用 Let's Encrypt 等免费证书）
2. 配置 Nginx 使用 HTTPS（参见 `nginx.conf.example` 中的注释部分）
3. 确保所有 HTTP 请求都重定向到 HTTPS

## 排查跨域问题

如果在部署后仍然遇到跨域问题：

1. 检查浏览器控制台中的错误消息
2. 验证 Nginx 配置是否正确
3. 使用浏览器的网络工具检查请求头和响应头
4. 确认 Cookie 是否正确设置（域、路径、SameSite 属性等）
5. 如果使用 HTTPS，确保证书有效且未过期

## 针对 iframe 的特殊考虑

由于本应用使用 iframe 加载 DolphinScheduler UI，您需要特别注意：

1. 确保 DolphinScheduler 服务器允许被您的域名通过 iframe 嵌入（X-Frame-Options 头）
2. Cookie 必须在正确的域和路径上设置，以便 iframe 内的请求能够使用它们
3. 如果可能，考虑将 DolphinScheduler 和您的应用程序部署在同一个主域下的不同子域上，这样可以更容易地共享 Cookie

## 测试部署

部署后，请进行以下测试：

1. 尝试登录 DolphinScheduler
2. 验证 iframe 是否正确加载
3. 检查 Cookie 是否已正确设置
4. 验证页面交互是否正常工作

如果遇到任何问题，请检查浏览器控制台的错误日志并对照上述说明进行排查。 