<template>
  <div class="app-frame">
    <aside class="mode-rail">
      <div class="rail-brand">
        <span class="rail-mark">BD</span>
        <div>
          <p>Bank Discount</p>
          <strong>演示台</strong>
        </div>
      </div>

      <div class="mode-switcher">
        <button class="mode-button" :class="{ active: workspaceMode === 'user' }" @click="switchWorkspace('user')">
          <span>用户端</span>
          <small>User</small>
        </button>
        <button class="mode-button" :class="{ active: workspaceMode === 'admin' }" @click="switchWorkspace('admin')">
          <span>管理端</span>
          <small>Admin</small>
        </button>
      </div>

      <div class="rail-note">
        <p>当前用户</p>
        <strong>{{ currentUserId }}</strong>
      </div>
    </aside>

    <div class="app-shell">
      <template v-if="workspaceMode === 'user'">
        <section class="masthead">
          <div class="masthead-copy">
            <p class="eyebrow">Bank Discount Demo</p>
            <h1>立减金演示台</h1>
            <p class="masthead-desc">
              用一条清晰主线展示活动配置、领券、下单、支付核销与退款返券。页面风格按“银行活动刊物”重构，强调信息密度与演示效率。
            </p>
          </div>
          <div class="masthead-orbit">
            <div class="orbit-ring orbit-ring-lg"></div>
            <div class="orbit-ring orbit-ring-sm"></div>
            <div class="orbit-core">
              <span>¥</span>
            </div>
            <div class="orbit-ticket">满10.01减10</div>
          </div>
        </section>

        <section class="command-bar">
          <div class="user-switcher">
            <span class="command-label">演示用户</span>
            <div class="user-switcher-buttons">
              <button
                v-for="candidate in userCandidates"
                :key="candidate"
                class="switch-pill"
                :class="{ active: currentUserId === candidate }"
                @click="switchUser(candidate)"
              >
                {{ candidate }}
              </button>
            </div>
          </div>

          <div class="signal-grid">
            <article class="signal-card">
              <span>活动数</span>
              <strong>{{ campaigns.length }}</strong>
            </article>
            <article class="signal-card">
              <span>可用券</span>
              <strong>{{ availableCoupons.length }}</strong>
            </article>
            <article class="signal-card">
              <span>历史券</span>
              <strong>{{ historyCoupons.length }}</strong>
            </article>
            <article class="signal-card">
              <span>最近订单</span>
              <strong>{{ currentOrder ? formatOrderStatus(currentOrder.status) : '未创建' }}</strong>
            </article>
          </div>
        </section>

        <main class="folio-grid">
          <section class="panel panel-featured">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Campaign Hall</p>
                <h2>可领取活动</h2>
              </div>
              <button class="text-action" @click="safeRun(loadCampaigns, '活动刷新失败')">刷新活动</button>
            </div>

            <div v-if="campaigns.length === 0" class="empty-state">暂无活动，请先初始化后端数据。</div>

            <div v-else class="campaign-grid">
              <article
                v-for="campaign in campaigns"
                :key="campaign.id"
                class="campaign-card"
                :class="{ selected: selectedCampaign?.id === campaign.id }"
                @click="selectCampaign(campaign)"
              >
                <div class="campaign-chip-row">
                  <span class="campaign-chip bank">{{ campaign.bankName }}</span>
                  <span class="campaign-chip status">{{ formatReceiveStatus(campaign.receiveStatus) }}</span>
                </div>

                <div class="campaign-price">
                  <small>立减</small>
                  <strong>{{ formatAmount(campaign.discountAmount) }}</strong>
                </div>

                <h3>{{ campaign.activityName }}</h3>
                <p class="campaign-rule">订单满 {{ formatAmount(campaign.thresholdAmount) }} 可用</p>

                <div class="campaign-meta">
                  <span>库存 {{ campaign.remainStock }}/{{ campaign.totalStock }}</span>
                  <span>每人限领 {{ campaign.perUserLimit }}</span>
                </div>

                <p class="campaign-time">{{ formatTime(campaign.startTime) }} 至 {{ formatTime(campaign.endTime) }}</p>

                <button class="card-action">查看并领取</button>
              </article>
            </div>
          </section>

          <section class="panel panel-detail" v-if="selectedCampaign">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Selected Campaign</p>
                <h2>{{ selectedCampaign.activityName }}</h2>
              </div>
              <button class="text-action" @click="receiveCoupon(selectedCampaign.id)">立即领取</button>
            </div>

            <div class="detail-highlight">
              <div class="detail-big-number">
                <span>立减</span>
                <strong>{{ formatAmount(selectedCampaign.discountAmount) }}</strong>
              </div>
              <div class="detail-terms">
                <p>所属银行：{{ selectedCampaign.bankName }}</p>
                <p>使用门槛：满 {{ formatAmount(selectedCampaign.thresholdAmount) }}</p>
                <p>有效期：{{ formatTime(selectedCampaign.startTime) }} 至 {{ formatTime(selectedCampaign.endTime) }}</p>
              </div>
            </div>

            <ul class="rule-list">
              <li>领取时校验活动状态、有效期、库存和每人限领次数。</li>
              <li>下单时仅可选择一张券，并且支付银行必须与活动所属银行一致。</li>
              <li>支付成功后券状态变为已使用，退款后按是否过期决定返券或归档。</li>
            </ul>
          </section>

          <section class="panel panel-wallet">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Wallet</p>
                <h2>我的立减金</h2>
              </div>
              <button class="text-action" @click="refreshCouponData">刷新券包</button>
            </div>

            <div v-if="availableCoupons.length === 0" class="empty-state">当前用户暂无可用券。</div>

            <div v-else class="coupon-list">
              <article
                v-for="coupon in availableCoupons"
                :key="coupon.couponId"
                class="coupon-card"
                :class="{ active: selectedCoupon?.couponId === coupon.couponId }"
              >
                <div class="coupon-side">
                  <small>¥</small>
                  <strong>{{ formatAmount(coupon.discountAmount) }}</strong>
                </div>
                <div class="coupon-main">
                  <div class="coupon-main-top">
                    <div>
                      <h3>{{ coupon.activityName }}</h3>
                      <p>{{ coupon.bankName }} · 满 {{ formatAmount(coupon.thresholdAmount) }} 可用</p>
                    </div>
                    <span class="coupon-status">{{ formatDiscountStatus(coupon.status) }}</span>
                  </div>
                  <div class="coupon-main-foot">
                    <span>券号 {{ coupon.couponId }}</span>
                    <span>到期 {{ formatTime(coupon.expireTime) }}</span>
                  </div>
                </div>
                <button class="coupon-use" @click="pickCoupon(coupon)">用于下单</button>
              </article>
            </div>
          </section>

          <section class="panel panel-order">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Order Studio</p>
                <h2>下单与支付</h2>
              </div>
            </div>

            <div class="studio-grid">
              <div class="studio-form">
                <label>
                  <span>券 ID</span>
                  <input v-model="orderForm.couponId" placeholder="可为空，不用券时直接下单" />
                </label>
                <label>
                  <span>订单金额</span>
                  <input v-model="orderForm.originAmount" placeholder="例如 20.00" />
                </label>
                <label>
                  <span>支付银行</span>
                  <input v-model="orderForm.payBankName" placeholder="例如 招商银行" />
                </label>
                <button class="primary-btn" @click="submitOrder">创建订单</button>
              </div>

              <div class="studio-preview">
                <div v-if="!selectedCoupon" class="empty-preview">
                  选中一张可用券后，系统会自动填充券 ID、建议订单金额和支付银行。
                </div>
                <template v-else>
                  <p class="preview-label">当前选券</p>
                  <h3>{{ selectedCoupon.activityName }}</h3>
                  <div class="preview-grid">
                    <div>
                      <span>券 ID</span>
                      <strong>{{ selectedCoupon.couponId }}</strong>
                    </div>
                    <div>
                      <span>银行</span>
                      <strong>{{ selectedCoupon.bankName }}</strong>
                    </div>
                    <div>
                      <span>优惠</span>
                      <strong>¥{{ formatAmount(selectedCoupon.discountAmount) }}</strong>
                    </div>
                    <div>
                      <span>门槛</span>
                      <strong>¥{{ formatAmount(selectedCoupon.thresholdAmount) }}</strong>
                    </div>
                  </div>
                </template>
              </div>
            </div>

            <div v-if="currentOrder" class="order-card">
              <div class="order-card-head">
                <div>
                  <p class="preview-label">当前订单</p>
                  <h3>{{ currentOrder.orderNo }}</h3>
                </div>
                <span class="order-badge" :class="statusClass(currentOrder.status)">{{ formatOrderStatus(currentOrder.status) }}</span>
              </div>

              <div class="order-data-grid">
                <div>
                  <span>原金额</span>
                  <strong>¥{{ formatAmount(currentOrder.originAmount) }}</strong>
                </div>
                <div>
                  <span>优惠金额</span>
                  <strong>¥{{ formatAmount(currentOrder.discountAmount) }}</strong>
                </div>
                <div>
                  <span>实付金额</span>
                  <strong>¥{{ formatAmount(currentOrder.payAmount) }}</strong>
                </div>
                <div>
                  <span>支付银行</span>
                  <strong>{{ currentOrder.payBankName || '未使用券' }}</strong>
                </div>
              </div>

              <div class="order-actions">
                <button class="primary-btn" :disabled="currentOrder.status !== 'PENDING_PAY'" @click="payOrder(currentOrder.orderNo)">
                  模拟支付成功
                </button>
                <button class="secondary-btn" :disabled="currentOrder.status !== 'PAID'" @click="refundOrder(currentOrder.orderNo)">
                  模拟退款成功
                </button>
                <button class="ghost-btn" @click="refreshOrder(currentOrder.orderNo)">刷新订单</button>
              </div>
            </div>
          </section>

          <section class="panel panel-history">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">History</p>
                <h2>历史优惠券</h2>
              </div>
              <button class="text-action" @click="safeRun(loadHistoryCoupons, '历史优惠券刷新失败')">刷新历史</button>
            </div>

            <div v-if="historyCoupons.length === 0" class="empty-state">暂无历史优惠券。</div>

            <div v-else class="history-coupon-list">
              <article v-for="coupon in historyCoupons" :key="`${coupon.couponId}-${coupon.status}`" class="history-coupon">
                <div>
                  <h3>{{ coupon.activityName }}</h3>
                  <p>{{ coupon.bankName }} · 满 {{ formatAmount(coupon.thresholdAmount) }}</p>
                </div>
                <div class="history-coupon-meta">
                  <strong>¥{{ formatAmount(coupon.discountAmount) }}</strong>
                  <span>{{ formatDiscountStatus(coupon.status) }}</span>
                </div>
              </article>
            </div>
          </section>

          <section class="panel panel-ledger">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Ledger</p>
                <h2>订单流水</h2>
              </div>
              <button class="text-action" @click="safeRun(loadOrders, '订单刷新失败')">刷新订单</button>
            </div>

            <div v-if="sortedOrders.length === 0" class="empty-state">暂无订单流水。</div>

            <div v-else class="ledger-list">
              <article
                v-for="order in sortedOrders"
                :key="order.orderNo"
                class="ledger-item"
                :class="{ selected: currentOrder?.orderNo === order.orderNo }"
                @click="currentOrder = order"
              >
                <div class="ledger-main">
                  <div>
                    <p class="preview-label">订单号</p>
                    <h3>{{ order.orderNo }}</h3>
                  </div>
                  <span class="order-badge" :class="statusClass(order.status)">{{ formatOrderStatus(order.status) }}</span>
                </div>
                <div class="ledger-grid">
                  <div>
                    <span>用户</span>
                    <strong>{{ order.userId }}</strong>
                  </div>
                  <div>
                    <span>券 ID</span>
                    <strong>{{ order.couponId || '-' }}</strong>
                  </div>
                  <div>
                    <span>实付金额</span>
                    <strong>¥{{ formatAmount(order.payAmount) }}</strong>
                  </div>
                  <div>
                    <span>更新时间</span>
                    <strong>{{ formatTime(order.updatedAt || order.createdAt) }}</strong>
                  </div>
                </div>
              </article>
            </div>
          </section>
        </main>
      </template>

      <template v-else>
        <section class="admin-hero">
          <div>
            <p class="eyebrow dark">Admin Console</p>
            <h1>活动管理台</h1>
            <p class="admin-hero-desc">
              面向内部演示人员，集中完成活动创建、活动查看、领取记录与使用记录核对。
            </p>
          </div>
          <button class="primary-btn compact" @click="refreshAdminDashboard">刷新管理数据</button>
        </section>

        <main class="admin-grid">
          <section class="panel admin-create-panel">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Create Activity</p>
                <h2>新建活动</h2>
              </div>
            </div>

            <div class="admin-form-grid">
              <label>
                <span>活动名称</span>
                <input v-model="activityForm.activityName" placeholder="例如 满10.01减10" />
              </label>
              <label>
                <span>所属银行</span>
                <input v-model="activityForm.bankName" placeholder="例如 招商银行" />
              </label>
              <label>
                <span>优惠金额</span>
                <input v-model="activityForm.discountAmount" placeholder="10.00" />
              </label>
              <label>
                <span>使用门槛</span>
                <input v-model="activityForm.thresholdAmount" placeholder="10.01" />
              </label>
              <label>
                <span>总库存</span>
                <input v-model="activityForm.totalStock" placeholder="100" />
              </label>
              <label>
                <span>每人限领次数</span>
                <input v-model="activityForm.perUserLimit" placeholder="1" />
              </label>
              <label>
                <span>开始时间</span>
                <input v-model="activityForm.startTime" type="datetime-local" />
              </label>
              <label>
                <span>结束时间</span>
                <input v-model="activityForm.endTime" type="datetime-local" />
              </label>
            </div>

            <div class="admin-form-actions">
              <button class="primary-btn compact" @click="createActivity">创建活动</button>
              <button class="ghost-btn" @click="resetActivityForm">重置表单</button>
            </div>
          </section>

          <section class="panel admin-activity-panel">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Activity List</p>
                <h2>活动列表</h2>
              </div>
              <button class="text-action" @click="safeRun(loadAdminActivities, '活动列表刷新失败')">刷新列表</button>
            </div>

            <div class="admin-filter-row">
              <input v-model="adminFilters.activityName" placeholder="按活动名称过滤" />
              <button class="ghost-btn" @click="safeRun(loadAdminActivities, '活动列表刷新失败')">查询</button>
            </div>

            <div v-if="adminActivities.length === 0" class="empty-state">暂无活动数据。</div>
            <div v-else class="admin-table-list">
              <article v-for="activity in adminActivities" :key="activity.id" class="admin-row-card">
                <div class="admin-row-main">
                  <div>
                    <h3>{{ activity.activityName }}</h3>
                    <p>{{ activity.bankName }} · 满 {{ formatAmount(activity.thresholdAmount) }} 减 {{ formatAmount(activity.discountAmount) }}</p>
                  </div>
                  <span class="order-badge" :class="statusClass(activity.status)">{{ activity.status }}</span>
                </div>
                <div class="admin-row-grid">
                  <div>
                    <span>库存</span>
                    <strong>{{ activity.remainStock }}/{{ activity.totalStock }}</strong>
                  </div>
                  <div>
                    <span>限领</span>
                    <strong>{{ activity.perUserLimit }}</strong>
                  </div>
                  <div>
                    <span>开始</span>
                    <strong>{{ formatTime(activity.startTime) }}</strong>
                  </div>
                  <div>
                    <span>结束</span>
                    <strong>{{ formatTime(activity.endTime) }}</strong>
                  </div>
                </div>
              </article>
            </div>
          </section>

          <section class="panel admin-record-panel">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Receive Records</p>
                <h2>领取记录</h2>
              </div>
              <button class="text-action" @click="safeRun(loadReceiveRecords, '领取记录刷新失败')">刷新记录</button>
            </div>

            <div class="admin-filter-row two">
              <input v-model="adminFilters.receiveActivityId" placeholder="活动 ID" />
              <input v-model="adminFilters.receiveUserId" placeholder="用户 ID" />
            </div>
            <div class="admin-filter-actions">
              <button class="ghost-btn" @click="safeRun(loadReceiveRecords, '领取记录刷新失败')">查询领取记录</button>
            </div>

            <div v-if="receiveRecords.length === 0" class="empty-state">暂无领取记录。</div>
            <div v-else class="record-list">
              <article v-for="record in receiveRecords" :key="record.couponId" class="record-card">
                <div>
                  <h3>{{ record.activityName }}</h3>
                  <p>{{ record.userId }} · {{ record.bankName }}</p>
                </div>
                <div class="record-meta">
                  <span>{{ formatDiscountStatus(record.status) }}</span>
                  <strong>{{ formatTime(record.receivedAt) }}</strong>
                </div>
              </article>
            </div>
          </section>

          <section class="panel admin-record-panel">
            <div class="panel-head">
              <div>
                <p class="panel-kicker">Use Records</p>
                <h2>使用记录</h2>
              </div>
              <button class="text-action" @click="safeRun(loadUseRecords, '使用记录刷新失败')">刷新记录</button>
            </div>

            <div class="admin-filter-row three">
              <input v-model="adminFilters.useActivityId" placeholder="活动 ID" />
              <input v-model="adminFilters.useUserId" placeholder="用户 ID" />
              <input v-model="adminFilters.useStatus" placeholder="状态，如 PAID" />
            </div>
            <div class="admin-filter-actions">
              <button class="ghost-btn" @click="safeRun(loadUseRecords, '使用记录刷新失败')">查询使用记录</button>
            </div>

            <div v-if="useRecords.length === 0" class="empty-state">暂无使用记录。</div>
            <div v-else class="record-list use-record-list">
              <article v-for="record in useRecords" :key="record.orderNo" class="record-card use-record-card">
                <div>
                  <h3>{{ record.orderNo }}</h3>
                  <p>{{ record.activityName }} · {{ record.userId }}</p>
                </div>
                <div class="record-amounts">
                  <span>原价 ¥{{ formatAmount(record.originAmount) }}</span>
                  <span>优惠 ¥{{ formatAmount(record.discountAmount) }}</span>
                  <strong>实付 ¥{{ formatAmount(record.payAmount) }}</strong>
                </div>
              </article>
            </div>
          </section>
        </main>
      </template>

      <transition name="toast-fade">
        <p v-if="message.text" :class="['toast', message.type]">{{ message.text }}</p>
      </transition>

      <div v-if="loading" class="loading-overlay">
        <div class="spinner"></div>
        <span>系统处理中</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from './api'

const workspaceMode = ref('user')
const userCandidates = ['userA', 'userB', 'userC']
const currentUserId = ref(api.getUserId())
const loading = ref(false)

const campaigns = ref([])
const discounts = ref([])
const historyCoupons = ref([])
const allOrders = ref([])
const currentOrder = ref(null)
const selectedCampaign = ref(null)
const selectedCoupon = ref(null)

const adminActivities = ref([])
const receiveRecords = ref([])
const useRecords = ref([])

const orderForm = reactive({
  couponId: '',
  originAmount: '20.00',
  payBankName: '',
})

const activityForm = reactive({
  activityName: '',
  bankName: '',
  discountAmount: '10.00',
  thresholdAmount: '10.01',
  totalStock: '100',
  perUserLimit: '1',
  startTime: '2026-03-28T00:00',
  endTime: '2026-12-31T23:59',
  status: 'ENABLED',
})

const adminFilters = reactive({
  activityName: '',
  receiveActivityId: '',
  receiveUserId: '',
  useActivityId: '',
  useUserId: '',
  useStatus: '',
})

const message = reactive({
  text: '',
  type: 'success',
})

const availableCoupons = computed(() => discounts.value.filter((item) => item.status === 'UNUSED'))
const sortedOrders = computed(() => {
  return [...allOrders.value].sort((a, b) => {
    const timeA = new Date(a.updatedAt || a.createdAt || 0).getTime()
    const timeB = new Date(b.updatedAt || b.createdAt || 0).getTime()
    return timeB - timeA
  })
})

const discountStatusTextMap = {
  UNUSED: '待使用',
  USED: '已使用',
  EXPIRED: '已过期',
}

const orderStatusTextMap = {
  PENDING_PAY: '待支付',
  PAID: '已支付',
  REFUNDED: '已退款',
  CANCELED: '已取消',
}

const receiveStatusTextMap = {
  CAN_RECEIVE: '可领取',
  OUT_OF_STOCK: '已领完',
  OVER_LIMIT: '超限领',
  NOT_STARTED: '未开始',
  ENDED: '已结束',
  DISABLED: '已停用',
}

function showMessage(text, type = 'success') {
  message.text = text
  message.type = type
  window.clearTimeout(showMessage.timer)
  showMessage.timer = window.setTimeout(() => {
    message.text = ''
  }, 2600)
}

function formatAmount(value) {
  if (value === null || value === undefined || value === '') return '0.00'
  const amount = Number(value)
  return Number.isNaN(amount) ? String(value) : amount.toFixed(2)
}

function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ')
}

function formatDiscountStatus(status) {
  return discountStatusTextMap[status] || status
}

function formatOrderStatus(status) {
  return orderStatusTextMap[status] || status
}

function formatReceiveStatus(status) {
  return receiveStatusTextMap[status] || '可领取'
}

function statusClass(status) {
  return String(status || '').toLowerCase()
}

function normalizeDateTime(value) {
  return value ? `${value}:00` : null
}

async function withLoading(task) {
  loading.value = true
  try {
    await task()
  } finally {
    loading.value = false
  }
}

async function safeRun(task, errorPrefix) {
  try {
    await task()
  } catch (error) {
    showMessage(`${errorPrefix}：${error.message}`, 'error')
  }
}

async function loadCampaigns() {
  campaigns.value = await api.getCampaigns()
  if (!selectedCampaign.value && campaigns.value.length) {
    selectedCampaign.value = campaigns.value[0]
  }
  if (selectedCampaign.value) {
    const latest = campaigns.value.find((item) => item.id === selectedCampaign.value.id)
    if (latest) {
      selectedCampaign.value = latest
    }
  }
}

async function loadMyDiscounts() {
  discounts.value = await api.getMyDiscounts()
  if (selectedCoupon.value) {
    const latest = discounts.value.find((item) => item.couponId === selectedCoupon.value.couponId)
    selectedCoupon.value = latest || null
  }
}

async function loadHistoryCoupons() {
  historyCoupons.value = await api.getHistoryCoupons()
}

async function loadOrders() {
  allOrders.value = await api.listOrders()
  if (currentOrder.value?.orderNo) {
    const latest = allOrders.value.find((item) => item.orderNo === currentOrder.value.orderNo)
    if (latest) {
      currentOrder.value = latest
    }
  }
}

async function loadAdminActivities() {
  adminActivities.value = await api.getAdminActivities({ activityName: adminFilters.activityName || null })
}

async function loadReceiveRecords() {
  receiveRecords.value = await api.getReceiveRecords({
    activityId: adminFilters.receiveActivityId || null,
    userId: adminFilters.receiveUserId || null,
  })
}

async function loadUseRecords() {
  useRecords.value = await api.getUseRecords({
    activityId: adminFilters.useActivityId || null,
    userId: adminFilters.useUserId || null,
    status: adminFilters.useStatus || null,
  })
}

async function refreshCouponData() {
  await safeRun(async () => {
    await Promise.all([loadMyDiscounts(), loadHistoryCoupons()])
    showMessage('券包已刷新')
  }, '券包刷新失败')
}

async function refreshAdminDashboard() {
  await safeRun(async () => {
    await Promise.all([loadAdminActivities(), loadReceiveRecords(), loadUseRecords()])
    showMessage('管理端数据已刷新')
  }, '管理端刷新失败')
}

function selectCampaign(campaign) {
  selectedCampaign.value = campaign
}

function pickCoupon(coupon) {
  selectedCoupon.value = coupon
  orderForm.couponId = String(coupon.couponId)
  orderForm.originAmount = formatAmount(coupon.thresholdAmount)
  orderForm.payBankName = coupon.bankName
  showMessage(`已选中券 ${coupon.couponId}`)
}

function resetActivityForm() {
  activityForm.activityName = ''
  activityForm.bankName = ''
  activityForm.discountAmount = '10.00'
  activityForm.thresholdAmount = '10.01'
  activityForm.totalStock = '100'
  activityForm.perUserLimit = '1'
  activityForm.startTime = '2026-03-28T00:00'
  activityForm.endTime = '2026-12-31T23:59'
  activityForm.status = 'ENABLED'
}

async function createActivity() {
  await safeRun(async () => {
    await withLoading(async () => {
      const payload = {
        activityName: activityForm.activityName,
        bankName: activityForm.bankName,
        discountAmount: Number(activityForm.discountAmount),
        thresholdAmount: Number(activityForm.thresholdAmount),
        totalStock: Number(activityForm.totalStock),
        perUserLimit: Number(activityForm.perUserLimit),
        startTime: normalizeDateTime(activityForm.startTime),
        endTime: normalizeDateTime(activityForm.endTime),
        status: activityForm.status,
      }
      await api.createActivity(payload)
      showMessage('活动创建成功')
      resetActivityForm()
      await loadAdminActivities()
    })
  }, '活动创建失败')
}

async function receiveCoupon(activityId) {
  await safeRun(async () => {
    await withLoading(async () => {
      const data = await api.receiveDiscount(Number(activityId))
      showMessage(`领取成功，券 ID：${data.couponId || data.discountId}`)
      await Promise.all([loadCampaigns(), loadMyDiscounts(), loadHistoryCoupons()])
    })
  }, '领取失败')
}

async function switchUser(userId) {
  await safeRun(async () => {
    await withLoading(async () => {
      api.setUserId(userId)
      currentUserId.value = userId
      selectedCoupon.value = null
      currentOrder.value = null
      orderForm.couponId = ''
      orderForm.originAmount = '20.00'
      orderForm.payBankName = ''
      await Promise.all([loadCampaigns(), loadMyDiscounts(), loadHistoryCoupons(), loadOrders()])
      showMessage(`已切换到 ${userId}`)
    })
  }, '切换用户失败')
}

async function switchWorkspace(mode) {
  workspaceMode.value = mode
  if (mode === 'admin') {
    await refreshAdminDashboard()
  }
}

async function submitOrder() {
  await safeRun(async () => {
    await withLoading(async () => {
      const data = await api.submitOrder({
        couponId: orderForm.couponId ? Number(orderForm.couponId) : null,
        originAmount: Number(orderForm.originAmount),
        payBankName: orderForm.payBankName || null,
      })
      currentOrder.value = data
      showMessage(`下单成功，订单号：${data.orderNo}`)
      await loadOrders()
    })
  }, '下单失败')
}

async function payOrder(orderNo) {
  await safeRun(async () => {
    await withLoading(async () => {
      currentOrder.value = await api.payOrder(orderNo)
      showMessage('支付成功')
      await Promise.all([loadMyDiscounts(), loadHistoryCoupons(), loadOrders()])
    })
  }, '支付失败')
}

async function refundOrder(orderNo) {
  await safeRun(async () => {
    await withLoading(async () => {
      currentOrder.value = await api.refundOrder(orderNo)
      showMessage('退款成功')
      await Promise.all([loadMyDiscounts(), loadHistoryCoupons(), loadOrders()])
    })
  }, '退款失败')
}

async function refreshOrder(orderNo) {
  await safeRun(async () => {
    currentOrder.value = await api.getOrder(orderNo)
    await loadOrders()
    showMessage('订单状态已刷新')
  }, '查询订单失败')
}

onMounted(async () => {
  await safeRun(async () => {
    await withLoading(async () => {
      await Promise.all([loadCampaigns(), loadMyDiscounts(), loadHistoryCoupons(), loadOrders()])
    })
  }, '初始化失败')
})
</script>