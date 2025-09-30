<script setup lang="ts">
import { ElMessage } from 'element-plus'

const filenameBase = '设计文档'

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
    const html = `<!doctype html><html><head><meta charset=\"utf-8\"><title>${filenameBase}</title></head><body>${content}</body></html>`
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
    <h2>设计文档</h2>

    <h3>目录</h3>
    <ol>
      <li>系统架构与技术栈</li>
      <li>模块划分与职责边界</li>
      <li>数据模型设计</li>
      <li>关键流程设计</li>
      <li>设计取舍与权衡</li>
      <li>扩展点与演进路线</li>
      <li>日志与可观测性</li>
      <li>性能与容量规划</li>
      <li>容错与重试（Kafka/网络/数据库）</li>
      <li>安全与权限（预留）</li>
      <li>配置与运维</li>
      <li>升级与迁移策略</li>
      <li>测试策略（单测/集成/回归）</li>
      <li>风险与缓解</li>
      <li>附录与参考</li>
    </ol>

    <h3>1. 系统架构与技术栈</h3>
    <ul>
      <li>前端：Vue 3 + Vite + Element Plus（路由/状态管理/组件交互）。</li>
      <li>后端：Spring Boot，整合 Quartz（调度）、JPA（持久化）、Kafka Client（消息）。</li>
      <li>数据层：MySQL（配置、任务、日志、消息明细）。</li>
      <li>消息系统：Kafka（Topic 作为数据输出通道）。</li>
    </ul>
    <div><i>架构图占位：前端→后端→DB/Kafka 数据流与依赖图</i></div>

    <h3>2. 核心模块</h3>
    <ul>
      <li>任务调度（Quartz）：创建/更新时清理旧 Job，避免存储冲突。</li>
      <li>SQL 执行：通过数据库配置建立连接，执行用户 SQL。</li>
      <li>JSON 转换：模板引擎式变量替换，支持 ${timestamp()} 等函数。</li>
      <li>增量采集：按字段与类型构建增量 WHERE 条件，维护 lastIncrementalValue。</li>
      <li>Kafka 推送：同步发送，控制台打印 JSON（若合法），失败捕获并记录。</li>
      <li>推送日志：按批次记录摘要，并存储本次全部消息明细以便回溯。</li>
      <li>日志清理：超过 10,000 条自动触发清理，避免存储膨胀。</li>
    </ul>

    <h4>2.1 职责边界</h4>
    <ul>
      <li><b>ScheduledTaskServiceImpl</b>：任务启停、调度注册、执行主流程与日志写入。</li>
      <li><b>IncrementalQueryService</b>：增量 SQL 构建、最大值获取。</li>
      <li><b>KafkaConfigServiceImpl</b>：生产者实例化与消息发送、日志打印。</li>
      <li><b>KafkaPushLogServiceImpl</b>：批次日志记录、明细保存、阈值清理。</li>
      <li><b>JsonTransformService</b>：模板变量替换与函数处理。</li>
    </ul>
    <div><i>组件关系图占位：模块与依赖关系</i></div>

    <h3>3. 数据模型</h3>
    <ul>
      <li>ScheduledTask：任务配置，含 JSON 模板、增量字段、增量类型、lastIncrementalValue。</li>
      <li>KafkaPushLog：批次日志，记录任务、DB、Kafka、Topic、状态、样例、条数等。</li>
      <li>KafkaPushMessage：消息明细，关联日志ID，按 index 存储 messageContent。</li>
      <li>DatabaseConfig / KafkaConfig：连接与基础配置。</li>
    </ul>
    <h4>3.1 表结构约束</h4>
    <ul>
      <li>任务表：增量字段、增量类型、lastIncrementalValue 默认值与非空策略。</li>
      <li>日志表：保留必要索引（taskId、pushTime），便于筛选与清理。</li>
      <li>消息明细表：logId + messageIndex 组合索引提升检索性能。</li>
    </ul>

    <h3>4. 关键流程</h3>
    <ol>
      <li>触发任务 → 根据是否增量构建 SQL → 执行查询；</li>
      <li>按 JSON 模板（可选）转换 → 逐条推送至 Kafka；</li>
      <li>收集消息样例与全量列表 → 记录 KafkaPushLog 与 KafkaPushMessage；</li>
      <li>若为增量，完成后查询本次最大值并写回 ScheduledTask.lastIncrementalValue；</li>
      <li>日志清理机制按总量阈值触发删除最旧记录。</li>
    </ol>
    <h4>4.2 错误处理与补偿</h4>
    <ul>
      <li>数据库异常：重试/降级（缩小时间窗口），记录错误并不中断后续调度。</li>
      <li>Kafka 失败：区分可重试与不可重试，必要时落本地文件或 DLQ（后续扩展）。</li>
      <li>模板错误：捕获异常并以原始 JSON 作为兜底（可配置）。</li>
    </ul>
    <div><i>时序图占位：执行失败与补偿流程</i></div>

    <h4>4.1 增量 SQL 构建策略</h4>
    <ul>
      <li>当开启增量且配置了增量字段：在原 SQL 上追加 <code>AND 字段 &gt; 上次值</code>；</li>
      <li>无 <code>WHERE</code> 时自动补 <code>WHERE 1=1</code> 再拼接条件；</li>
      <li>无 <code>ORDER BY</code> 时追加 <code>ORDER BY 字段 ASC</code>；</li>
      <li>最大值获取通过 <code>SELECT MAX(field) FROM (原SQL) subquery</code> 实现，兼容复杂 SQL。</li>
    </ul>

    <h3>5. 设计取舍</h3>
    <ul>
      <li>增量更新时机：在推送成功后统一回写最大值，确保幂等。</li>
      <li>SQL 包装：采用子查询 MAX 方式获取最大值，兼容复杂 SQL。</li>
      <li>消息存储：明细单独表，避免 KafkaPushLog 过大。</li>
      <li>清理策略：按数量阈值触发，避免定时任务与业务竞争。</li>
    </ul>

    <h3>6. 扩展点</h3>
    <ul>
      <li>支持多数据源类型（PostgreSQL、Oracle 等）的 URL 组装策略。</li>
      <li>Kafka 发送异步与重试、失败重投队列（DLQ）。</li>
      <li>JSON 模板函数扩展与字段映射校验。</li>
      <li>增量断点保存为独立表，支持人工修正与回灌。</li>
    </ul>

    <h3>7. 日志与可观测性</h3>
    <ul>
      <li>后端日志级别：Kafka/Quartz 降噪，核心服务 INFO；</li>
      <li>推送日志：批次与明细，便于追溯；</li>
      <li>建议打点：执行时长、失败率、重试次数等。</li>
    </ul>

    <h3>8. 性能与容量规划</h3>
    <ul>
      <li>估算：按单条大小、批次大小、调度频率估算带宽与 Kafka 吞吐。</li>
      <li>DB 侧：为增量/过滤字段建索引，控制 SQL 范围。</li>
      <li>Kafka 侧：分区数、压缩、批量发送参数调优。</li>
    </ul>
    <div><i>数据流量估算表格占位</i></div>
    <h3>9. 容错与重试（Kafka/网络/数据库）</h3>
    <ul>
      <li>幂等性：增量最大值回写仅在成功后；</li>
      <li>网络波动：连接池/超时/重试策略；</li>
      <li>降级：失败批次可重跑或缩小时间窗口。</li>
    </ul>
    <h3>10. 安全与权限（预留）</h3>
    <ul>
      <li>接入统一认证（SSO）、角色权限。</li>
      <li>敏感配置加密存储（KMS/Vault）。</li>
      <li>最小权限原则与审计日志。</li>
    </ul>
    <h3>11. 配置与运维</h3>
    <ul>
      <li>配置分类：运行时（application.yml）、数据库脚本、前端构建变量。</li>
      <li>运维要点：日志轮转、磁盘容量、水位告警、备份策略（DB）。</li>
      <li>变更流程：先灰度（只读/影子库），验证后全量切换。</li>
    </ul>
    <div><i>运维拓扑占位：组件部署与连通</i></div>
    <h3>12. 升级与迁移策略</h3>
    <ol>
      <li>数据库迁移：DDL 脚本按版本管理（语义化版本），可回滚；</li>
      <li>兼容性：新增字段设默认值与可空策略，避免老数据不兼容；</li>
      <li>停机/不停机：优先不停机升级，必要时安排维护窗口。</li>
    </ol>
    <h3>13. 测试策略（单测/集成/回归）</h3>
    <ul>
      <li>单测：服务层核心逻辑（增量 SQL 构建、模板函数解析、日志清理阈值）。</li>
      <li>集成：数据库/Kafka 环境下的端到端验证（小样本）。</li>
      <li>回归：关键用例（更新任务、CORS、模板预览、查看每一条）。</li>
    </ul>
    <div><i>测试用例矩阵占位</i></div>
    <h3>14. 风险与缓解</h3>
    <ul>
      <li>数据放大与热点：通过增量与过滤降压；</li>
      <li>长事务/锁：拆分任务与限制窗口；</li>
      <li>Kafka 侧堆积：扩分区、限流、压缩、异步发送（后续）。</li>
    </ul>
    <h3>15. 附录与参考</h3>
    <ul>
      <li>术语：Quartz、Cron、DLQ、幂等、回灌。</li>
      <li>参考：官方文档链接（Kafka、Spring、Quartz）。</li>
      <li>清单：数据库表说明、接口清单、配置项清单。</li>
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


