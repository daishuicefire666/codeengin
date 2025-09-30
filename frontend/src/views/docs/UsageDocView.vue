<script setup lang="ts">
import { ElMessage } from 'element-plus'

const filenameBase = '使用文档'

const exportMarkdown = () => {
  try {
    const blob = new Blob([document.querySelector('.doc-container')?.innerText || ''], { type: 'text/markdown;charset=utf-8;' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `${filenameBase}.md`
    link.click()
    URL.revokeObjectURL(link.href)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

const exportHtml = () => {
  try {
    const content = document.querySelector('.doc-container')?.innerHTML || ''
    const html = `<!doctype html><html><head><meta charset="utf-8"><title>${filenameBase}</title></head><body>${content}</body></html>`
    const blob = new Blob([html], { type: 'text/html;charset=utf-8;' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `${filenameBase}.html`
    link.click()
    URL.revokeObjectURL(link.href)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

const printPdf = () => {
  window.print()
}

const loadScript = (src: string) => new Promise<void>((resolve, reject) => {
  const s = document.createElement('script')
  s.src = src
  s.onload = () => resolve()
  s.onerror = () => reject()
  document.head.appendChild(s)
})

const exportDocx = async () => {
  try {
    const w: any = window as any
    if (!w.htmlDocx) {
      await loadScript('https://cdn.jsdelivr.net/npm/html-docx-js/dist/html-docx.js')
    }
    const content = document.querySelector('.doc-container')?.innerHTML || ''
    const html = `<!doctype html><html><head><meta charset=\"utf-8\"><title>${filenameBase}</title></head><body>${content}</body></html>`
    const blob = (window as any).htmlDocx.asBlob(html, { orientation: 'portrait' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `${filenameBase}.docx`
    link.click()
    URL.revokeObjectURL(link.href)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}
</script>

<template>
  <div class="doc-container">
    <div class="doc-actions">
      <el-button size="small" @click="exportMarkdown">导出 Markdown</el-button>
      <el-button size="small" @click="exportHtml">导出 HTML</el-button>
      <el-button size="small" @click="exportDocx">导出 DOCX</el-button>
      <el-button size="small" @click="printPdf">打印为 PDF</el-button>
    </div>
    <h2>使用文档（操作手册）</h2>

    <h3>目录</h3>
    <ol>
      <li>引言与读者对象</li>
      <li>系统概览与核心能力</li>
      <li>安装与启动</li>
      <li>首次登录与导航</li>
      <li>数据库配置</li>
      <li>Kafka 配置</li>
      <li>定时任务管理</li>
      <li>SQL 编写规范与预览</li>
      <li>JSON 模板转换（含函数）</li>
      <li>增量采集（配置与最佳实践）</li>
      <li>调度日志与消息明细</li>
      <li>运行监控与告警建议</li>
      <li>常见问题（FAQ）</li>
      <li>故障排查（后端/前端/数据库/Kafka）</li>
      <li>性能优化建议</li>
      <li>安全与权限（如需）</li>
      <li>版本升级与迁移</li>
      <li>术语表与参考</li>
    </ol>

    <h3>引言与读者对象</h3>
    <p>本手册面向数据工程师、平台运维与后端/前端开发者，目标是以可复制的步骤与实战建议，指导您从0到1完成“数据库→Kafka”的稳定采集。阅读前提：掌握基础 SQL，了解 Kafka 基础概念（Topic/Partition/Offset），能看懂 Cron 表达式。</p>
    <h4>1.1 适用场景</h4>
    <ul>
      <li>定时抽取业务库数据，进入 Kafka 供实时/离线消费。</li>
      <li>用 JSON 模板标准化输出结构，兼容多下游系统。</li>
      <li>通过增量采集降低重复与系统压力，支撑长期运行。</li>
    </ul>
    <h4>1.2 成果与收益</h4>
    <ul>
      <li>标准化采集链路与模板能力，降低接入成本；</li>
      <li>完备的调度日志与消息明细，便于回溯与排障；</li>
      <li>自动清理与增量机制，保障可持续运行。</li>
    </ul>
    <h3>系统概览与核心能力</h3>
    <p>系统由前端（Vue 3）、后端（Spring Boot + Quartz + JPA）、MySQL（配置/任务/日志）、Kafka（消息通道）组成。核心能力：定时调度、SQL 查询、JSON 模板转换（含函数）、增量采集、调度日志与消息明细、自动清理。</p>
    <h4>2.1 逻辑架构</h4>
    <div><i>图示占位：前端→后端→DB/Kafka 的数据与控制流</i></div>
    <h4>2.2 权限与安全（可选）</h4>
    <p>支持在后续版本接入统一认证/鉴权，对敏感操作进行审计与控制。</p>
    <h3>安装与启动</h3>
    <h4>3.1 环境要求</h4>
    <ul>
      <li>后端：JDK 11+、Maven 3.6+、可访问 MySQL 与 Kafka。</li>
      <li>前端：Node.js LTS（建议 18+）、npm。</li>
    </ul>
    <h4>3.2 后端启动</h4>
    <ol>
      <li>执行 resources 下数据库初始化/迁移脚本，确保表结构完整。</li>
      <li>在 application.yml 配置数据源、日志级别与必要的参数。</li>
      <li>mvn clean package；java -jar backend.jar 或 IDE 启动。</li>
    </ol>
    <h4>3.3 前端启动</h4>
    <ol>
      <li>cd frontend && npm install</li>
      <li>npm run dev，浏览器访问开发地址。</li>
    </ol>
    <h4>3.4 环境校验清单</h4>
    <div>
      <table border="1" cellpadding="6" cellspacing="0">
        <tr><th>检查项</th><th>目标</th><th>说明</th></tr>
        <tr><td>后端健康</td><td>HTTP 200</td><td>访问后端根路径或 /api/health（如有）</td></tr>
        <tr><td>数据库连通</td><td>可连接</td><td>测试连接成功；账号只读</td></tr>
        <tr><td>Kafka 连通</td><td>可连接</td><td>能列出 Topic 或发送测试消息</td></tr>
        <tr><td>CORS</td><td>允许</td><td>前端端口可正常调用 /api/**</td></tr>
      </table>
    </div>
    <h3>首次登录与导航</h3>
    <p>左侧为主菜单：数据平台（数据库配置/Kafka 配置/定时任务）、调度日志、文档。建议首次按“数据库配置 → Kafka 配置 → 定时任务”流程完成首个任务。</p>
    <h4>4.1 页面约定</h4>
    <ul>
      <li>表格页：行内操作（编辑/启用/禁用/删除/立即执行）。</li>
      <li>表单页：必填项校验，保存后返回列表。</li>
    </ul>
    <h3>数据库配置</h3>
    <h4>5.1 新增与测试连接</h4>
    <ol>
      <li>点击“新增”；填写名称、Host、Port、DB 名、用户名、密码。</li>
      <li>点击“测试连接”，成功后保存。</li>
    </ol>
    <h4>5.2 最佳实践</h4>
    <ul>
      <li>使用只读账号，最小权限；</li>
      <li>为增量字段与过滤条件建立索引；</li>
      <li>按库/业务域规划配置命名，便于检索。</li>
    </ul>
    <h3>Kafka 配置</h3>
    <h4>6.1 新增与 Topic 查询</h4>
    <ol>
      <li>点击“新增”；填写集群连接与鉴权（如有）。</li>
      <li>在任务编辑页选择 Kafka 配置后，可查询并选择 Topic。</li>
    </ol>
    <h4>6.2 建议</h4>
    <ul>
      <li>按业务域划分 Topic；</li>
      <li>评估分区与压缩策略；</li>
      <li>与消费端约定统一 JSON Schema。</li>
    </ul>
    <h3>定时任务管理</h3>
    <h4>7.1 新建任务</h4>
    <ol>
      <li>选择数据库配置、Kafka 配置与 Topic。</li>
      <li>编写 SQL（显式列与条件）；</li>
      <li>填写 Cron（提供常用快捷按钮）；</li>
      <li>按需开启 JSON 模板与增量采集；</li>
      <li>保存并启用。</li>
    </ol>
    <h4>7.2 立即执行与联调</h4>
    <p>用于小样本验证链路闭环：SQL → 转换 → Kafka → 日志/明细。</p>
    <h4>7.3 更新任务与冲突</h4>
    <p>系统更新任务时会先删除旧 Job 再重建，避免 Quartz 冲突。</p>
    <h4>7.4 常用 Cron 表达式</h4>
    <ul>
      <li>每分钟：<code>0 0/1 * * * ?</code></li>
      <li>每5分钟：<code>0 0/5 * * * ?</code></li>
      <li>每小时整点：<code>0 0 * * * ?</code></li>
      <li>每日 00:00：<code>0 0 0 * * ?</code></li>
      <li>每月1号 00:00：<code>0 0 0 1 * ?</code></li>
    </ul>
    <h3>SQL 编写规范与预览</h3>
    <h4>8.1 规范建议</h4>
    <ul>
      <li>限制列数量与范围，避免 SELECT *；</li>
      <li>对过滤条件加索引；</li>
      <li>避免跨库/跨节点大表联结。</li>
    </ul>
    <h4>8.2 预览与校验</h4>
    <p>通过“预览转换”查看样例数据与模板映射，提前发现字段名/类型不一致。</p>
    <div>
      <table border="1" cellpadding="6" cellspacing="0">
        <tr><th>检查项</th><th>说明</th></tr>
        <tr><td>列名一致</td><td>SQL 输出的列名需与模板变量一致</td></tr>
        <tr><td>类型可序列化</td><td>确认可被 JSON 序列化与消费端识别</td></tr>
        <tr><td>顺序稳定</td><td>增量任务建议 ORDER BY 增量字段 ASC</td></tr>
      </table>
    </div>
    <h4>8.3 反模式与建议</h4>
    <ul>
      <li>反模式：<code>SELECT *</code>；建议：显式列并注明别名与类型预期。</li>
      <li>反模式：无 WHERE；建议：至少限定时间窗口或主键范围。</li>
      <li>反模式：在 SQL 内做复杂 UDF；建议：能在模板层处理的尽量放模板。</li>
    </ul>
    <h3>JSON 模板转换（含函数）</h3>
    <h4>9.1 模板语法与函数</h4>
    <ul>
      <li>变量：<code>${字段名}</code></li>
      <li>函数：<code>${timestamp()}</code>、<code>${now()}</code>、<code>${date()}</code>、<code>${dateFormat()}</code></li>
    </ul>
    <h4>9.2 示例</h4>
    <pre>
{
  "id": "${id}",
  "name": "${name}",
  "ts": "${timestamp()}",
  "meta": { "source": "db", "processed_at": "${dateFormat()}" }
}
    </pre>
    <h4>9.3 校验流程</h4>
    <ol>
      <li>加载示例模板；</li>
      <li>验证模板：检查变量与函数；</li>
      <li>预览转换：对样本行执行替换并查看结果。</li>
    </ol>
    <h4>9.4 常见问题</h4>
    <ul>
      <li>字段缺失：检查 SQL 是否输出该列，变量名与列名一致。</li>
      <li>转义问题：字符串中包含引号时确保 JSON 仍合法。</li>
      <li>函数时区：<code>${dateFormat()}</code> 使用服务器时区，如需统一请在模板或消费端处理。</li>
    </ul>
    <h3>增量采集（配置与最佳实践）</h3>
    <h4>10.1 类型与选择</h4>
    <ul>
      <li>时间戳字段：适合按时间新增的数据（create_time/update_time）。</li>
      <li>自增ID：适合主键递增的表。</li>
      <li>自定义：其他可比较字段，需确保单调性。</li>
    </ul>
    <h4>10.2 工作机制</h4>
    <p>每次执行成功后回写 <code>lastIncrementalValue</code>，下次自动拼接 <code>WHERE 字段 &gt; 上次值</code> 并按字段升序。</p>
    <h4>10.3 实战建议</h4>
    <ul>
      <li>首跑窗口控制：限定最近 N 天数据，避免一次全量；</li>
      <li>断点修正：必要时手工设置 <code>lastIncrementalValue</code> 以回灌或跳过；</li>
      <li>监控增长率：异常波动及时排查（SQL/数据源）。</li>
    </ul>
    <h4>10.4 示例 SQL（按类型）</h4>
    <div>
      <table border="1" cellpadding="6" cellspacing="0">
        <tr><th>类型</th><th>示例</th></tr>
        <tr>
          <td>时间戳</td>
          <td>
            <pre>
SELECT id, name, create_time
FROM t_user
WHERE create_time &gt; '${lastIncrementalValue}'
ORDER BY create_time ASC
            </pre>
          </td>
        </tr>
        <tr>
          <td>自增ID</td>
          <td>
            <pre>
SELECT id, name
FROM t_user
WHERE id &gt; ${lastIncrementalValue}
ORDER BY id ASC
            </pre>
          </td>
        </tr>
        <tr>
          <td>自定义</td>
          <td>
            <pre>SELECT id, status, updated_at </pre>
            <pre>FROM t_order </pre>
            <pre>WHERE updated_at &gt; '${lastIncrementalValue}' AND status IN ('PAID','SHIPPED') </pre>
            <pre>ORDER BY updated_at ASC </pre>
           
          </td>
        </tr>
      </table>
    </div>
    <h3>调度日志与消息明细</h3>
    <p>……</p>
    <h3>运行监控与告警建议</h3>
    <p>建议监控维度：任务触发次数、执行时长（SQL/转换/Kafka）、成功/失败比率、增量增长率、Kafka 队列堆积（lag）。</p>
    <ul>
      <li>任务耗时拆分：数据库查询耗时、模板转换耗时、Kafka 发送耗时。</li>
      <li>阈值与告警：失败率 > 2%/连续失败、单次耗时 > 基线X倍、增量停滞。</li>
      <li>外部接入：可结合 Prometheus/Grafana 或云监控平台。</li>
    </ul>
    <div>
      <i>图示占位：监控看板示意图</i>
    </div>
    <h3>常见问题（FAQ）</h3>
    <ol>
      <li><b>任务保存报 Quartz Job 已存在？</b> 更新逻辑会先删后建，若仍有残留，可在数据库清理 scheduler 相关表或重启服务。</li>
      <li><b>跨域报错？</b> 确认后端全局 CORS 配置已生效，前端请求统一走 <code>/api/**</code>。</li>
      <li><b>JSON 模板变量替换失败？</b> 检查字段名大小写及函数拼写，先在“预览转换”校验。</li>
      <li><b>Kafka 未收到消息？</b> 检查 Topic/鉴权/网络连通，后端推送日志是否成功。</li>
    </ol>
    <h3>故障排查（后端/前端/数据库/Kafka）</h3>
    <h4>11. 后端排查</h4>
    <ul>
      <li>查看 <code>ScheduledTaskServiceImpl</code> 与 <code>KafkaConfigServiceImpl</code> 日志。</li>
      <li>定位异常堆栈：SQL 语法/权限、网络、Kafka 发送异常。</li>
      <li>验证数据库连通：使用 getConnection 生成的 JDBC URL 单独测试。</li>
    </ul>
    <h4>12. 前端排查</h4>
    <ul>
      <li>浏览器控制台 Network 面板查看请求与响应；</li>
      <li>确认路由、参数与请求方法是否正确；</li>
      <li>检查 CORS 预检与响应头。</li>
    </ul>
    <h4>13. 数据库排查</h4>
    <ul>
      <li>账号权限、白名单、端口连通；</li>
      <li>慢查询、锁等待、索引缺失；</li>
      <li>增量字段的数据分布与空值情况。</li>
    </ul>
    <h4>14. Kafka 排查</h4>
    <ul>
      <li>Topic 是否存在、ACL 是否放行；</li>
      <li>Broker 可达性、SASL/SSL 配置；</li>
      <li>消费端是否正确订阅与反序列化。</li>
    </ul>
    <div>
      <i>流程图占位：故障排查路径图</i>
    </div>
    <h3>性能优化建议</h3>
    <ul>
      <li>首选增量采集 + 为增量字段建索引；</li>
      <li>将复杂转换尽量前置到 SQL（视情况），减少应用层负担；</li>
      <li>合理的批次与调度频率，避开业务高峰；</li>
      <li>Kafka 压缩（如 lz4、zstd），分区规划与生产者缓冲参数调优。</li>
    </ul>
    <div>
      <i>图表占位：不同批次大小 vs 吞吐/耗时</i>
    </div>
    <h3>安全与权限（如需）</h3>
    <ul>
      <li>建议对管理端接入统一认证（SSO）与角色权限；</li>
      <li>数据库只读账号、最小权限原则；</li>
      <li>敏感配置（口令、密钥）建议使用安全配置中心或 KMS。</li>
    </ul>
    <h3>版本升级与迁移</h3>
    <ol>
      <li>数据库变更提供 SQL 迁移脚本，先灰度后切换；</li>
      <li>向后兼容任务配置字段；</li>
      <li>升级窗口内暂停任务或切至只读。</li>
    </ol>
    <h3>术语表与参考</h3>
    <ul>
      <li>Kafka/Topic/Partition/Offset/DLQ</li>
      <li>Cron 表达式：秒 分 时 日 月 周 年（可选）</li>
      <li>JSON 模板：变量替换与函数调用</li>
    </ul>

    <h3>1. 概览</h3>
    <p>本系统用于从数据库采集数据并推送至 Kafka，支持定时调度、JSON 模板转换、增量采集、推送日志与消息明细查看等功能。以下章节提供从部署到运维的完整操作手册。</p>

    <h3>2. 快速开始</h3>
    <ol>
      <li>在 左侧菜单 → 数据平台 → 数据库配置 中新增数据库。</li>
      <li>在 左侧菜单 → 数据平台 → Kafka配置 中新增 Kafka 连接与可用 Topic。</li>
      <li>在 左侧菜单 → 数据平台 → 定时任务 中创建采集任务，并设置 Cron 表达式。</li>
    </ol>

    <h3>3. 创建定时任务</h3>
    <ol>
      <li>选择数据库配置与 Kafka 配置，选择（或输入）Kafka Topic。</li>
      <li>编写 SQL 查询语句，点击“预览转换”或在执行后查看推送日志确认结果。</li>
      <li>如需自定义输出 JSON，开启“JSON 格式转换”，填写模板并支持 <code>${timestamp()}</code> 等函数。</li>
      <li>如需增量采集，开启“增量采集”，设置“增量字段”和“增量类型”。</li>
      <li>保存任务，并通过“启用/禁用”开关控制任务状态。</li>
    </ol>

    <h3>4. 增量采集</h3>
    <ul>
      <li>增量类型：时间戳字段 / 自增ID字段 / 自定义字段。</li>
      <li>系统自动维护“上次采集最大值”，在任务列表“增量采集”列可查看。</li>
      <li>首次执行无最大值时，会按策略进行一次初始化采集。</li>
    </ul>

    <h4>4.1 最佳实践</h4>
    <ul>
      <li>选择单调递增且具备索引的字段（如 <code>create_time</code>、自增 <code>id</code>）。</li>
      <li>首次执行可限制时间窗口，避免全量压力与长事务。</li>
      <li>建议在 SQL 中显式 <code>ORDER BY 增量字段 ASC</code>，确保顺序稳定。</li>
    </ul>

    <h3>5. 调度与日志</h3>
    <ul>
      <li>“调度日志”展示每次推送的摘要信息（成功/失败、条数、样例等）。</li>
      <li>点击“查看每一条”可查看本次推送的所有消息明细，支持搜索/复制/导出/格式化。</li>
    </ul>

    <h4>5.1 日志清理</h4>
    <p>系统在记录量超过阈值（如 10,000）时会自动清理最旧记录，保障运行稳定。</p>

    <h3>6. 常见问题</h3>
    <ul>
      <li>Quartz 冲突：更新任务时会先删除同名 Job 再重建，避免重复。</li>
      <li>CORS：后端已配置全局 CORS，如遇跨域，请检查浏览器控制台与后端日志。</li>
      <li>JSON 模板：函数如 ${timestamp()}、${now()}、${date()}、${dateFormat()} 可直接使用。</li>
    </ul>

    <h3>7. 性能与安全建议</h3>
    <ul>
      <li>优先使用增量采集与索引；</li>
      <li>控制单次批量，避免长事务与网络拥塞；</li>
      <li>如需，接入统一认证与权限控制。</li>
    </ul>
  </div>
  
</template>

<style scoped>
.doc-container {
  padding: 20px;
  background: #fff;
}

.doc-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-bottom: 10px;
}

h2 {
  margin-top: 0;
}

ol, ul {
  line-height: 1.9;
}

@media print {
  .doc-actions { display: none; }
  .doc-container { background: #fff; padding: 0; }
  h2, h3, h4 { page-break-after: avoid; }
  p, ul, ol, pre { page-break-inside: avoid; }
}
</style>


