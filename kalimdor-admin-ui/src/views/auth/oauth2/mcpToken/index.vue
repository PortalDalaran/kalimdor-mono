<template>
  <ContentWrap>
    <el-form class="-mb-15px" :inline="true">
      <el-form-item>
        <el-button
          type="primary"
          plain
          @click="openCreate"
          v-hasPermi="['auth:oauth2-mcp-token:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 签发令牌
        </el-button>
        <el-button plain @click="guideVisible = true">
          <Icon icon="ep:document" class="mr-5px" /> 调用说明
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="令牌" align="center" prop="accessTokenMasked" min-width="220" />
      <el-table-column
        label="过期时间"
        align="center"
        prop="expiresTime"
        width="180"
        :formatter="dateFormatter"
      />
      <el-table-column
        label="签发时间"
        align="center"
        prop="createTime"
        width="180"
        :formatter="dateFormatter"
      />
      <el-table-column label="操作" align="center" width="120">
        <template #default="scope">
          <el-button
            link
            type="danger"
            @click="revoke(scope.row)"
            v-hasPermi="['auth:oauth2-mcp-token:delete']"
            >吊销</el-button
          >
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      :total="total"
      v-model:page="query.pageNo"
      v-model:limit="query.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <Dialog v-model="createVisible" title="签发智能体令牌" width="640px">
    <el-form label-width="88px">
      <el-form-item label="过期时间">
        <div class="w-full">
          <el-radio-group v-model="expiresPreset">
            <el-radio-button value="8h">8 小时</el-radio-button>
            <el-radio-button value="1d">1 天</el-radio-button>
            <el-radio-button value="7d">7 天</el-radio-button>
            <el-radio-button value="30d">30 天</el-radio-button>
            <el-radio-button value="custom">指定时间</el-radio-button>
          </el-radio-group>
          <el-date-picker
            v-if="expiresPreset === 'custom'"
            v-model="expiresTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择过期时间，最长 30 天"
            class="mt-12px !w-full"
          />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createVisible = false">取消</el-button>
      <el-button type="primary" @click="submitCreate">签发</el-button>
    </template>
  </Dialog>

  <Dialog
    v-model="tokenVisible"
    title="请立即复制令牌"
    width="640px"
    :scroll="true"
    :max-height="360"
  >
    <el-alert
      :title="created.hint || '明文只显示这一次，关闭后不能再查看。'"
      type="warning"
      :closable="false"
    />
    <p class="mt-12px text-14px">把令牌交给智能体。不要写进代码仓库，放在环境变量里。</p>
    <el-input v-model="created.accessToken" readonly type="textarea" :rows="3" class="mt-12px" />
    <template #footer>
      <el-button @click="tokenVisible = false">关闭</el-button>
      <el-button type="primary" @click="copyToken">复制令牌</el-button>
    </template>
  </Dialog>

  <Dialog v-model="guideVisible" title="如何调用" width="960px" :scroll="true" :max-height="480">
    <ol class="m-0 pl-18px text-14px leading-24px">
      <li>在本页签发令牌。明文只出现一次。不要把令牌写进代码仓库，放在环境变量里。</li>
      <li>默认 8 小时，最长 30 天，同时有效最多 5 个。</li>
      <li
        >调用地址是 POST /mcp-api/endpoint/{module}。把 {module} 换成工具所在模块，例如 system。</li
      >
      <li>请求头带上令牌和租户编号。智能体能调用哪些工具，以 tools/list 为准。</li>
    </ol>
    <div class="mcp-call-guide">
      <el-button class="mcp-call-guide__copy" link type="primary" @click="copyGuide">
        复制
      </el-button>
      <pre class="mcp-call-guide__body">{{ callGuide }}</pre>
    </div>
    <template #footer>
      <el-button @click="guideVisible = false">关闭</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import {
  create,
  deleteById,
  page,
  type OAuth2McpTokenCreateVO,
  type OAuth2McpTokenVO
} from '@/api/auth/oauth2/mcpToken'
import dayjs from 'dayjs'
import { dateFormatter } from '@/utils/formatTime'

defineOptions({ name: 'AuthMcpTokenClient' })

/** 过期时长。8 小时、1 天、7 天、30 天直接选；指定时间才打开日期 */
const expiresPreset = ref<'8h' | '1d' | '7d' | '30d' | 'custom'>('8h')

const message = useMessage()
const loading = ref(false)
const list = ref<OAuth2McpTokenVO[]>([])
const total = ref(0)
const query = reactive({ pageNo: 1, pageSize: 10 })
const createVisible = ref(false)
const tokenVisible = ref(false)
const guideVisible = ref(false)
const expiresTime = ref<string>()
const created = ref<OAuth2McpTokenCreateVO>({})

const callGuide = `地址
POST /mcp-api/endpoint/{module}

{module} 换成工具所在模块，例如 system、codegen。

请求头
Authorization: Bearer 这里换成刚签发的令牌
tenant-id: 当前租户编号
Content-Type: application/json

先拉当前账号能用的工具
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/list"
}

调用某个工具时，method 改为 tools/call
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "工具名",
    "arguments": {}
  }
}`

/** 复制整段调用说明 */
const copyGuide = async () => {
  await copyText(callGuide, '已复制调用说明')
}

/** 复制刚签发的明文令牌 */
const copyToken = async () => {
  if (!created.value.accessToken) {
    return
  }
  await copyText(created.value.accessToken, '已复制令牌')
}

/** 写入剪贴板。浏览器拒绝时提示手动复制 */
const copyText = async (text: string, success: string) => {
  try {
    await navigator.clipboard.writeText(text)
    message.success(success)
  } catch {
    message.warning('复制失败，请手动选择文字')
  }
}

/** 查询自己的令牌 */
const getList = async () => {
  loading.value = true
  try {
    const data = await page(query)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

/** 打开签发框。默认 8 小时 */
const openCreate = () => {
  expiresPreset.value = '8h'
  expiresTime.value = undefined
  createVisible.value = true
}

/** 把选中的时长换成提交用的时刻。30 天少 1 分钟，避免时钟略快被拒绝 */
const resolveExpiresTime = () => {
  const format = 'YYYY-MM-DD HH:mm:ss'
  if (expiresPreset.value === '8h') {
    return dayjs().add(8, 'hour').format(format)
  }
  if (expiresPreset.value === '1d') {
    return dayjs().add(1, 'day').format(format)
  }
  if (expiresPreset.value === '7d') {
    return dayjs().add(7, 'day').format(format)
  }
  if (expiresPreset.value === '30d') {
    return dayjs().add(30, 'day').subtract(1, 'minute').format(format)
  }
  return expiresTime.value
}

/** 签发并只展示一次明文 */
const submitCreate = async () => {
  const picked = resolveExpiresTime()
  if (expiresPreset.value === 'custom' && !picked) {
    message.warning('请选择过期时间')
    return
  }
  const data = await create(picked ? { expiresTime: picked } : undefined)
  created.value = data
  createVisible.value = false
  tokenVisible.value = true
  await getList()
}

/** 吊销这条令牌。列表里没有明文，按编号吊销 */
const revoke = async (row: OAuth2McpTokenVO) => {
  if (!row.id) {
    return
  }
  await message.confirm('吊销后，使用该令牌的智能体将不能再调用。', '吊销令牌')
  await deleteById(row.id)
  message.success('已吊销')
  await getList()
}

onMounted(getList)
</script>

<style lang="scss" scoped>
.mcp-call-guide {
  position: relative;
  margin: 12px 0 0;
  background: var(--el-fill-color-light);
  border-radius: 4px;

  &__copy {
    position: absolute;
    top: 8px;
    right: 8px;
  }

  &__body {
    padding: 12px 56px 12px 12px;
    margin: 0;
    overflow: auto;
    font-size: 13px;
    line-height: 22px;
    word-break: break-all;
    white-space: pre-wrap;
  }
}
</style>
