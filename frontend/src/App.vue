<template>
  <div :class="['demo-shell', `mode-${appMode}`]">
    <div class="demo-glow demo-glow-left"></div>
    <div class="demo-glow demo-glow-right"></div>

    <section class="demo-toolbar">
      <div class="toolbar-copy">
        <p class="toolbar-kicker">Bank Discount Demo</p>
        <h1>{{ desktopTitle }}</h1>
        <p class="toolbar-note">{{ desktopNote }}</p>
      </div>
      <div class="toolbar-actions">
        <div class="mode-switcher">
          <button class="user-chip" :class="{ active: appMode === 'user' }" @click="switchMode('user')">用户端</button>
          <button class="user-chip" :class="{ active: appMode === 'admin' }" @click="switchMode('admin')">管理端</button>
        </div>
        <div v-if="appMode === 'user'" class="user-switcher">
          <button
            v-for="candidate in userCandidates"
            :key="candidate"
            class="user-chip"
            :class="{ active: currentUserId === candidate }"
            @click="switchUser(candidate)"
          >
            {{ candidate }}
          </button>
        </div>
        <button class="refresh-btn" @click="handleRefresh">{{ appMode === 'admin' ? '刷新管理台' : '刷新' }}</button>
      </div>
    </section>

    <section class="phone-stage">
      <div :class="['phone-shell', `page-${currentPage}`, `mode-${appMode}`, { 'stage-payment': orderStage === 'payment' }]">
        <div class="phone-status-bar">
          <span>9:41</span>
          <div class="status-icons">
            <span>5G</span>
            <span>▮▮▮</span>
            <span>◉</span>
          </div>
        </div>

        <header class="phone-header">
          <button class="header-icon" :class="{ hidden: !canGoBack }" @click="handleBack">
            ‹
          </button>
          <h2>{{ pageTitle }}</h2>
          <button class="header-icon">•••</button>
        </header>

        <main ref="phoneContentRef" class="phone-content">
          <section v-if="appMode === 'admin'" class="page-view admin-page">
            <article class="hero-banner admin-hero-banner">
              <p class="hero-tag">运营配置</p>
              <h3>创建活动、调整状态、观察效果</h3>
              <p>管理端使用独立接口做活动配置和运营查看，不和用户下单流程混在一起。</p>
              <div class="hero-metrics admin-overview-grid">
                <div>
                  <span>活动数</span>
                  <strong>{{ adminOverview.totalActivities }}</strong>
                </div>
                <div>
                  <span>进行中</span>
                  <strong>{{ adminOverview.ongoingActivities }}</strong>
                </div>
                <div>
                  <span>已领券</span>
                  <strong>{{ adminOverview.receivedCoupons }}</strong>
                </div>
                <div>
                  <span>已支付</span>
                  <strong>{{ adminOverview.paidOrders }}</strong>
                </div>
                <div>
                  <span>已退款</span>
                  <strong>{{ adminOverview.refundedOrders }}</strong>
                </div>
                <div>
                  <span>剩余库存</span>
                  <strong>{{ adminOverview.remainStock }}</strong>
                </div>
              </div>
            </article>

            <section class="content-panel admin-create-panel">
              <div class="section-head">
                <div>
                  <p class="section-kicker">Activity Builder</p>
                  <h3>创建活动</h3>
                </div>
                <button class="subtle-btn" @click="resetActivityForm">重置</button>
              </div>

              <div class="admin-form-grid">
                <label class="order-field">
                  <span>活动名称</span>
                  <input v-model="activityForm.activityName" placeholder="例如 满10.01减10" />
                </label>
                <label class="order-field">
                  <span>所属银行</span>
                  <select v-model="activityForm.bankName">
                    <option v-for="bank in bankOptions" :key="bank" :value="bank">{{ bank }}</option>
                  </select>
                </label>
                <label class="order-field">
                  <span>优惠金额</span>
                  <input v-model="activityForm.discountAmount" type="number" min="0.01" step="0.01" />
                </label>
                <label class="order-field">
                  <span>使用门槛</span>
                  <input v-model="activityForm.thresholdAmount" type="number" min="0.01" step="0.01" />
                </label>
                <label class="order-field">
                  <span>总库存</span>
                  <input v-model="activityForm.totalStock" type="number" min="1" step="1" />
                </label>
                <label class="order-field">
                  <span>每人限领次数</span>
                  <input v-model="activityForm.perUserLimit" type="number" min="1" step="1" />
                </label>
                <label class="order-field">
                  <span>开始时间</span>
                  <input v-model="activityForm.startTime" type="datetime-local" />
                </label>
                <label class="order-field">
                  <span>结束时间</span>
                  <input v-model="activityForm.endTime" type="datetime-local" />
                </label>
                <label class="order-field admin-select-field">
                  <span>活动状态</span>
                  <select v-model="activityForm.status">
                    <option value="ENABLED">启用</option>
                    <option value="DISABLED">停用</option>
                  </select>
                </label>
              </div>

              <button class="primary-btn wide-btn" @click="createActivity">创建活动</button>
            </section>

            <section class="content-panel admin-list-panel">
              <div class="section-head">
                <div>
                  <p class="section-kicker">Activity List</p>
                  <h3>活动管理</h3>
                </div>
              </div>

              <div v-if="adminActivities.length === 0" class="empty-panel">当前没有活动。</div>

              <div v-else class="admin-activity-list">
                <article v-for="activity in adminActivities" :key="activity.id" class="admin-activity-card">
                  <div class="admin-activity-top">
                    <div>
                      <h4>{{ activity.activityName }}</h4>
                      <p>{{ activity.bankName }} · 满¥{{ formatAmount(activity.thresholdAmount) }}减¥{{ formatAmount(activity.discountAmount) }}</p>
                    </div>
                    <span class="card-badge" :class="statusClass(activity.status)">{{ formatOrderStatus(activity.status) }}</span>
                  </div>
                  <div class="admin-activity-grid">
                    <div>
                      <span>库存</span>
                      <strong>{{ activity.remainStock }}/{{ activity.totalStock }}</strong>
                    </div>
                    <div>
                      <span>限领</span>
                      <strong>{{ activity.perUserLimit }} 次</strong>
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
                  <div class="admin-activity-actions">
                    <button class="subtle-btn strong" @click="toggleActivityStatus(activity)">
                      {{ activity.status === 'ENABLED' ? '停用活动' : '启用活动' }}
                    </button>
                  </div>
                </article>
              </div>
            </section>

            <section class="content-panel admin-list-panel">
              <div class="section-head">
                <div>
                  <p class="section-kicker">Performance</p>
                  <h3>活动效果</h3>
                </div>
              </div>

              <div v-if="adminActivityStats.length === 0" class="empty-panel">暂无统计数据。</div>

              <div v-else class="admin-stats-list">
                <article v-for="item in adminActivityStats" :key="item.activityId" class="admin-stat-row">
                  <div class="admin-stat-head">
                    <div>
                      <h4>{{ item.activityName }}</h4>
                      <p>{{ item.bankName }} · {{ formatOrderStatus(item.status) }}</p>
                    </div>
                    <span class="card-badge warm">使用率 {{ formatPercent(item.useRate) }}</span>
                  </div>
                  <div class="admin-activity-grid">
                    <div>
                      <span>领取数</span>
                      <strong>{{ item.receivedCount }}</strong>
                    </div>
                    <div>
                      <span>支付数</span>
                      <strong>{{ item.paidCount }}</strong>
                    </div>
                    <div>
                      <span>退款数</span>
                      <strong>{{ item.refundedCount }}</strong>
                    </div>
                    <div>
                      <span>领取率</span>
                      <strong>{{ formatPercent(item.receiveRate) }}</strong>
                    </div>
                  </div>
                </article>
              </div>
            </section>
          </section>

          <section v-else-if="currentPage === 'activities'" class="page-view activities-page">
            <article class="hero-banner">
              <p class="hero-tag">银行支付优惠</p>
              <h3>先领立减金，再去订单页支付</h3>
              <p>活动页只负责领券。真正选择哪一张券，放到订单页的支付步骤里完成。</p>
              <div class="hero-metrics">
                <div>
                  <span>活动</span>
                  <strong>{{ campaigns.length }}</strong>
                </div>
                <div>
                  <span>可用券</span>
                  <strong>{{ availableCoupons.length }}</strong>
                </div>
                <div>
                  <span>订单</span>
                  <strong>{{ currentUserOrders.length }}</strong>
                </div>
              </div>
            </article>

            <div class="quick-jump-row">
              <button class="quick-jump-card" @click="switchPage('wallet')">
                <span>我的立减金</span>
                <strong>{{ availableCoupons.length }} 张可用</strong>
              </button>
              <button class="quick-jump-card accent" @click="switchPage('orders')">
                <span>订单界面</span>
                <strong>去下单支付</strong>
              </button>
            </div>

            <section class="content-panel">
              <div class="section-head">
                <div>
                  <p class="section-kicker">活动界面</p>
                  <h3>可领取活动</h3>
                </div>
              </div>

              <div v-if="campaigns.length === 0" class="empty-panel">暂无可领取活动。</div>

              <div v-else class="campaign-list">
                <article v-for="campaign in campaigns" :key="campaign.id" class="campaign-card">
                  <div class="campaign-card-side">
                    <span>¥{{ formatAmount(campaign.discountAmount) }}</span>
                    <small>满 {{ formatAmount(campaign.thresholdAmount) }}</small>
                  </div>
                  <div class="campaign-card-main">
                    <div class="campaign-card-head">
                      <div>
                        <h4>{{ campaign.activityName }}</h4>
                        <p>{{ campaign.bankName }}</p>
                      </div>
                      <span class="card-badge warm">{{ formatReceiveStatus(campaign.receiveStatus) }}</span>
                    </div>
                    <div class="campaign-meta">
                      <span>库存 {{ campaign.remainStock }}/{{ campaign.totalStock }}</span>
                      <span>限领 {{ campaign.perUserLimit }} 次</span>
                    </div>
                    <div class="campaign-foot">
                      <span class="campaign-deadline">{{ formatTime(campaign.endTime) }} 截止</span>
                      <button
                        class="primary-btn campaign-action"
                        :disabled="campaign.receiveStatus !== 'CAN_RECEIVE'"
                        @click.stop="claimCampaign(campaign)"
                      >
                        {{ campaign.receiveStatus === 'CAN_RECEIVE' ? '领取' : formatReceiveStatus(campaign.receiveStatus) }}
                      </button>
                    </div>
                  </div>
                </article>
              </div>
            </section>
          </section>

          <section v-else-if="currentPage === 'wallet'" class="page-view wallet-page">
            <div class="wallet-switcher">
              <button class="wallet-switch" :class="{ active: walletTab === 'available' }" @click="walletTab = 'available'">
                可使用
              </button>
              <button class="wallet-switch" :class="{ active: walletTab === 'history' }" @click="walletTab = 'history'">
                历史优惠券
              </button>
            </div>

            <div v-if="walletDisplayList.length === 0" class="empty-panel wallet-empty">
              {{ walletTab === 'available' ? '当前没有可用立减金。' : '当前没有历史优惠券。' }}
            </div>

            <div v-else class="wallet-ticket-list">
              <article
                v-for="coupon in walletDisplayList"
                :key="`${coupon.couponId}-${coupon.status}`"
                class="wallet-ticket"
                :class="statusClass(coupon.status)"
              >
                <div class="wallet-ticket-bank">
                  <div class="bank-mark" :class="bankTone(coupon.bankName)">{{ bankInitial(coupon.bankName) }}</div>
                  <span>{{ bankLabel(coupon.bankName) }}</span>
                </div>

                <div class="wallet-ticket-body">
                  <div class="wallet-amount-block">
                    <strong>¥{{ compactAmount(coupon.discountAmount) }}</strong>
                    <span>银行立减金</span>
                  </div>

                  <div class="wallet-info-block">
                    <h4>满¥{{ formatAmount(coupon.thresholdAmount) }}可用</h4>
                    <p>{{ walletTab === 'available' ? '有效期至 ' : '原有效期至 ' }}{{ formatWalletExpire(coupon.expireTime) }}</p>
                    <small>{{ formatDiscountStatus(coupon.status) }}</small>
                  </div>

                  <button
                    v-if="walletTab === 'available'"
                    class="wallet-use-btn"
                    @click="openOrderWithCoupon(coupon)"
                  >
                    使用
                  </button>
                  <span v-else class="history-badge" :class="statusClass(coupon.status)">{{ formatDiscountStatus(coupon.status) }}</span>
                </div>
              </article>
            </div>
          </section>

          <section v-else class="page-view orders-page">
            <template v-if="orderStage === 'draft'">
              <article class="content-panel order-entry-card">
                <div class="section-head">
                  <div>
                    <p class="section-kicker">订单界面</p>
                    <h3>确认订单</h3>
                  </div>
                </div>

                <p class="order-tip">先确认订单金额，再进入支付页选择立减金和银行卡。</p>

                <label class="order-field">
                  <span>订单金额</span>
                  <input v-model="orderDraft.originAmount" type="number" min="0.01" step="0.01" placeholder="例如 20.01" />
                </label>

                <div class="order-draft-info">
                  <div>
                    <span>当前用户</span>
                    <strong>{{ currentUserId }}</strong>
                  </div>
                  <div>
                    <span>可匹配券</span>
                    <strong>{{ eligibleCoupons.length }} 张</strong>
                  </div>
                  <div>
                    <span>已选券</span>
                    <strong>{{ selectedPaymentCoupon ? '1 张' : '未选择' }}</strong>
                  </div>
                </div>

                <button class="primary-btn wide-btn" @click="goToPayment">创建订单后去支付</button>
              </article>

              <article class="content-panel order-list-card">
                <div class="section-head">
                  <div>
                    <p class="section-kicker">订单记录</p>
                    <h3>当前用户订单</h3>
                  </div>
                </div>

                <div v-if="currentUserOrders.length === 0" class="empty-panel">当前用户暂无订单。</div>

                <div v-else class="order-record-list">
                  <article v-for="order in currentUserOrders" :key="order.orderNo" class="order-record-item">
                    <div class="order-record-top">
                      <div>
                        <strong>{{ order.orderNo }}</strong>
                        <p>{{ formatTime(order.updatedAt || order.createdAt) }}</p>
                      </div>
                      <span class="card-badge" :class="statusClass(order.status)">{{ formatOrderStatus(order.status) }}</span>
                    </div>

                    <div class="order-record-grid">
                      <div>
                        <span>原金额</span>
                        <strong>¥{{ formatAmount(order.originAmount) }}</strong>
                      </div>
                      <div>
                        <span>实付</span>
                        <strong>¥{{ formatAmount(order.payAmount) }}</strong>
                      </div>
                      <div>
                        <span>优惠</span>
                        <strong>¥{{ formatAmount(order.discountAmount) }}</strong>
                      </div>
                      <div>
                        <span>银行</span>
                        <strong>{{ order.payBankName || order.bankName || '-' }}</strong>
                      </div>
                    </div>

                    <div class="order-record-actions">
                      <button class="subtle-btn" @click="refreshOrder(order.orderNo)">刷新</button>
                      <button v-if="order.status === 'PENDING_PAY'" class="subtle-btn strong" @click="continuePay(order)">继续支付</button>
                      <button v-if="order.status === 'PAID'" class="subtle-btn danger" @click="openRefundDialog(order)">退款</button>
                    </div>
                  </article>
                </div>
              </article>
            </template>

            <template v-else>
              <article class="content-panel payment-card">
                <div class="section-head">
                  <div>
                    <p class="section-kicker">支付步骤</p>
                    <h3>选择立减金和银行卡</h3>
                  </div>
                </div>

                <div class="pay-summary-box">
                  <div>
                    <span>订单金额</span>
                    <strong>¥{{ formatAmount(paymentSummary.originAmount) }}</strong>
                  </div>
                  <div>
                    <span>优惠金额</span>
                    <strong>¥{{ formatAmount(paymentSummary.discountAmount) }}</strong>
                  </div>
                  <div>
                    <span>应付金额</span>
                    <strong>¥{{ formatAmount(paymentSummary.payAmount) }}</strong>
                  </div>
                </div>

                <section class="pay-section-block">
                  <div class="pay-section-head">
                    <h4>立减金</h4>
                    <button class="subtle-link" @click="clearCouponSelection">不使用</button>
                  </div>

                  <div v-if="activeOrder" class="hint-box">订单已创建，请在当前页选择立减金和银行卡后完成支付。</div>
                  <div v-if="eligibleCoupons.length === 0" class="hint-box">当前金额没有满足门槛的可用立减金。</div>
                  <div v-else class="pay-coupon-list">
                    <button
                      v-for="coupon in eligibleCoupons"
                      :key="coupon.couponId"
                      class="pay-coupon-item"
                      :class="{ active: selectedPaymentCoupon?.couponId === coupon.couponId }"
                      @click="pickCoupon(coupon)"
                    >
                      <div>
                        <strong>{{ coupon.activityName }}</strong>
                        <p>{{ coupon.bankName }} · 满¥{{ formatAmount(coupon.thresholdAmount) }}可用</p>
                      </div>
                      <span>¥{{ compactAmount(coupon.discountAmount) }}</span>
                    </button>
                  </div>
                </section>

                <section class="pay-section-block">
                  <div class="pay-section-head">
                    <h4>银行卡</h4>
                  </div>
                  <div class="bank-card-list">
                    <button
                      v-for="card in bankCards"
                      :key="card.id"
                      class="bank-card-item"
                      :class="{ active: selectedBankCard?.id === card.id, mismatch: paymentCouponBankName && card.bankName !== paymentCouponBankName }"
                      :style="{ '--card-start': card.start, '--card-end': card.end }"
                      @click="pickBankCard(card)"
                    >
                      <span v-if="selectedBankCard?.id === card.id" class="bank-card-check">已选</span>
                      <strong>{{ card.bankName }}</strong>
                      <p>{{ card.cardType }} · 尾号 {{ card.tailNo }}</p>
                    </button>
                  </div>
                </section>

                <div class="payment-actions">
                  <button class="subtle-btn" @click="backToOrderDraft">返回订单</button>
                  <button class="primary-btn" @click="submitForPayment">确认支付</button>
                </div>
              </article>
            </template>
          </section>
        </main>

        <nav v-if="appMode === 'user'" class="bottom-nav">
          <button
            v-for="tab in viewTabs"
            :key="tab.key"
            class="bottom-nav-item"
            :class="{ active: currentPage === tab.key }"
            @click="switchPage(tab.key)"
          >
            <span>{{ tab.icon }}</span>
            <strong>{{ tab.label }}</strong>
          </button>
        </nav>

        <div class="home-indicator"></div>
      </div>
    </section>

    <transition name="mask-fade">
      <div v-if="refundVisible" class="overlay-mask" @click="closeRefundDialog"></div>
    </transition>

    <transition name="dialog-pop">
      <div v-if="refundVisible" class="dialog-card">
        <button class="dialog-close" @click="closeRefundDialog">×</button>
        <p class="section-kicker">退款确认</p>
        <h3>确认申请退款？</h3>
        <div class="refund-box">
          <div class="refund-box-wide">
            <span>订单号</span>
            <strong class="refund-order-no">{{ refundTarget?.orderNo }}</strong>
          </div>
          <div>
            <span>实付金额</span>
            <strong>¥{{ formatAmount(refundTarget?.payAmount) }}</strong>
          </div>
          <div>
            <span>优惠金额</span>
            <strong>¥{{ formatAmount(refundTarget?.discountAmount) }}</strong>
          </div>
        </div>
        <p class="dialog-copy">退款成功后，系统会根据券是否过期决定返券或归档。</p>
        <button class="primary-btn wide-btn" @click="confirmRefund">确认退款</button>
      </div>
    </transition>

    <transition name="toast-fade">
      <p v-if="message.text" :class="['toast', message.type]">{{ message.text }}</p>
    </transition>

    <div v-if="loading" class="loading-overlay">
      <div class="spinner"></div>
      <span>处理中...</span>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { api } from './api'

const viewTabs = [
  { key: 'activities', label: '活动', icon: '礼' },
  { key: 'wallet', label: '立减金', icon: '券' },
  { key: 'orders', label: '订单', icon: '单' },
]

const userCandidates = ['userA', 'userB', 'userC']
const bankCards = [
  { id: 'ccb', bankName: '建设银行', tailNo: '6688', cardType: '储蓄卡', start: '#1d4ed8', end: '#60a5fa' },
  { id: 'cmb', bankName: '招商银行', tailNo: '1024', cardType: '储蓄卡', start: '#dc2626', end: '#fb7185' },
  { id: 'abc', bankName: '农业银行', tailNo: '2233', cardType: '储蓄卡', start: '#15803d', end: '#4ade80' },
  { id: 'icbc', bankName: '工商银行', tailNo: '8848', cardType: '信用卡', start: '#9f1239', end: '#fb7185' },
  { id: 'boc', bankName: '中国银行', tailNo: '5566', cardType: '储蓄卡', start: '#0f766e', end: '#2dd4bf' },
  { id: 'bcm', bankName: '交通银行', tailNo: '1122', cardType: '信用卡', start: '#ea580c', end: '#fdba74' },
  { id: 'spdb', bankName: '浦发银行', tailNo: '3344', cardType: '储蓄卡', start: '#4338ca', end: '#818cf8' },
]
const bankOptions = ['建设银行', '招商银行', '农业银行', '工商银行', '中国银行', '交通银行', '浦发银行', '邮储银行', '中信银行']

const appMode = ref('user')
const currentPage = ref('activities')
const currentUserId = ref(api.getUserId())
const loading = ref(false)
const walletTab = ref('available')
const orderStage = ref('draft')
const phoneContentRef = ref(null)
const refundVisible = ref(false)

const campaigns = ref([])
const myCoupons = ref([])
const historyCoupons = ref([])
const allOrders = ref([])
const activeOrder = ref(null)
const selectedPaymentCoupon = ref(null)
const selectedBankCard = ref(null)
const refundTarget = ref(null)

const adminOverview = ref({
  totalActivities: 0,
  enabledActivities: 0,
  ongoingActivities: 0,
  totalStock: 0,
  remainStock: 0,
  receivedCoupons: 0,
  paidOrders: 0,
  refundedOrders: 0,
  totalDiscountAmount: 0,
  totalPayAmount: 0,
})
const adminActivities = ref([])
const adminActivityStats = ref([])

const orderDraft = reactive({
  originAmount: '20.01',
})

const activityForm = reactive({
  activityName: '',
  bankName: '招商银行',
  discountAmount: '10.00',
  thresholdAmount: '10.01',
  totalStock: '100',
  perUserLimit: '1',
  startTime: '2026-03-29T00:00',
  endTime: '2026-12-31T23:59',
  status: 'ENABLED',
})

const message = reactive({
  text: '',
  type: 'success',
})

const discountStatusMap = {
  UNUSED: '待使用',
  USED: '已使用',
  EXPIRED: '已过期',
}

const orderStatusMap = {
  PENDING_PAY: '待支付',
  PAID: '已支付',
  REFUNDED: '已退款',
  CANCELED: '已取消',
  ENABLED: '启用',
  DISABLED: '停用',
}

const receiveStatusMap = {
  CAN_RECEIVE: '可领取',
  OUT_OF_STOCK: '已领完',
  OVER_LIMIT: '已达限领',
  NOT_STARTED: '未开始',
  ENDED: '已结束',
  DISABLED: '已停用',
}

const availableCoupons = computed(() => myCoupons.value.filter((coupon) => coupon.status === 'UNUSED'))
const currentUserOrders = computed(() => {
  return [...allOrders.value]
    .filter((order) => order.userId === currentUserId.value)
    .sort((a, b) => new Date(b.updatedAt || b.createdAt || 0).getTime() - new Date(a.updatedAt || a.createdAt || 0).getTime())
})
const walletDisplayList = computed(() => (walletTab.value === 'available' ? availableCoupons.value : historyCoupons.value))
const eligibleCoupons = computed(() => {
  const amount = Number(activeOrder.value?.originAmount ?? orderDraft.originAmount ?? 0)
  return availableCoupons.value.filter((coupon) => amount >= Number(coupon.thresholdAmount || 0))
})
const paymentCouponBankName = computed(() => {
  if (selectedPaymentCoupon.value) return selectedPaymentCoupon.value.bankName || ''
  if (activeOrder.value?.status === 'PAID') return activeOrder.value.payBankName || activeOrder.value.bankName || ''
  return ''
})
const paymentSummary = computed(() => {
  const originAmount = Number(activeOrder.value?.originAmount ?? orderDraft.originAmount ?? 0)
  const boundCoupon = selectedPaymentCoupon.value
    || (activeOrder.value?.couponId
      ? availableCoupons.value.find((coupon) => coupon.couponId === activeOrder.value.couponId) || null
      : null)
  const discountAmount = activeOrder.value && activeOrder.value.status !== 'PENDING_PAY'
    ? Number(activeOrder.value.discountAmount || 0)
    : boundCoupon
      ? Number(boundCoupon.discountAmount || 0)
      : 0

  return {
    originAmount,
    discountAmount,
    payAmount: Math.max(originAmount - discountAmount, 0),
  }
})
const canGoBack = computed(() => appMode.value === 'user' && currentPage.value === 'orders' && orderStage.value === 'payment')
const pageTitle = computed(() => {
  if (appMode.value === 'admin') return '管理台'
  if (currentPage.value === 'wallet') return '优惠券'
  if (currentPage.value === 'orders') return orderStage.value === 'payment' ? '支付' : '订单'
  return '活动'
})

function showMessage(text, type = 'success') {
  message.text = text
  message.type = type
  window.clearTimeout(showMessage.timer)
  showMessage.timer = window.setTimeout(() => {
    message.text = ''
  }, 2200)
}

function formatAmount(value) {
  const amount = Number(value || 0)
  return Number.isNaN(amount) ? '0.00' : amount.toFixed(2)
}

function compactAmount(value) {
  const amount = Number(value || 0)
  if (Number.isNaN(amount)) return '0'
  return Number.isInteger(amount) ? String(amount) : amount.toFixed(2)
}

function formatPercent(value) {
  const amount = Number(value || 0)
  return `${Number.isNaN(amount) ? '0.00' : amount.toFixed(2)}%`
}



function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ')
}

function formatWalletExpire(value) {
  return formatTime(value)
}

function formatDiscountStatus(status) {
  return discountStatusMap[status] || status || '-'
}

function formatOrderStatus(status) {
  return orderStatusMap[status] || status || '-'
}

function formatReceiveStatus(status) {
  return receiveStatusMap[status] || '可领取'
}

function statusClass(status) {
  return String(status || '').toLowerCase()
}

function bankTone(bankName) {
  if (bankName?.includes('建设')) return 'tone-blue'
  if (bankName?.includes('工商')) return 'tone-red'
  if (bankName?.includes('农业')) return 'tone-green'
  if (bankName?.includes('招商')) return 'tone-red'
  return 'tone-orange'
}

function bankInitial(bankName) {
  return String(bankName || '银').slice(0, 1)
}

function bankLabel(bankName) {
  return `${bankName}储蓄卡`
}

function resetActivityForm() {
  activityForm.activityName = ''
  activityForm.bankName = '招商银行'
  activityForm.discountAmount = '10.00'
  activityForm.thresholdAmount = '10.01'
  activityForm.totalStock = '100'
  activityForm.perUserLimit = '1'
  activityForm.startTime = '2026-03-29T00:00'
  activityForm.endTime = '2026-12-31T23:59'
  activityForm.status = 'ENABLED'
}

function normalizeDateTime(value) {
  return value ? `${value}:00` : null
}

function findMatchingCard(bankName) {
  return bankCards.find((card) => card.bankName === bankName) || bankCards[0]
}

async function scrollPhoneContentToTop() {
  await nextTick()
  phoneContentRef.value?.scrollTo({ top: 0, behavior: 'smooth' })
}

async function withLoading(task) {
  loading.value = true
  try {
    await task()
  } finally {
    loading.value = false
  }
}

async function safeRun(task, fallbackMessage) {
  try {
    await task()
  } catch (error) {
    showMessage(error?.message || fallbackMessage, 'error')
  }
}

async function loadCampaigns() {
  campaigns.value = await api.getCampaigns()
}

async function loadCoupons() {
  myCoupons.value = await api.getMyDiscounts()
  historyCoupons.value = await api.getHistoryCoupons()
  if (selectedPaymentCoupon.value) {
    selectedPaymentCoupon.value = myCoupons.value.find((coupon) => coupon.couponId === selectedPaymentCoupon.value.couponId) || null
  }
}

async function loadOrders() {
  allOrders.value = await api.listOrders()
  if (activeOrder.value?.orderNo) {
    activeOrder.value = allOrders.value.find((order) => order.orderNo === activeOrder.value.orderNo) || null
  }
}

async function loadAdminOverview() {
  adminOverview.value = await api.getAdminOverview()
}

async function loadAdminActivities() {
  adminActivities.value = await api.getAdminActivities()
}

async function loadAdminActivityStats() {
  adminActivityStats.value = await api.getAdminActivityStats()
}


async function refreshAll() {
  await safeRun(async () => {
    await withLoading(async () => {
      await Promise.all([loadCampaigns(), loadCoupons(), loadOrders()])
    })
  }, '刷新失败')
}

async function refreshAdminData() {
  await safeRun(async () => {
    await withLoading(async () => {
      await Promise.all([loadAdminOverview(), loadAdminActivities(), loadAdminActivityStats()])
    })
  }, '管理数据刷新失败')
}

async function handleRefresh() {
  if (appMode.value === 'admin') {
    await refreshAdminData()
    return
  }
  await refreshAll()
}

async function switchMode(mode) {
  if (appMode.value === mode) return
  appMode.value = mode
  await scrollPhoneContentToTop()
  if (mode === 'admin') {
    await refreshAdminData()
    return
  }
  await refreshAll()
}


async function switchUser(userId) {
  if (userId === currentUserId.value) return
  await safeRun(async () => {
    await withLoading(async () => {
      api.setUserId(userId)
      currentUserId.value = userId
      walletTab.value = 'available'
      orderStage.value = 'draft'
      activeOrder.value = null
      selectedPaymentCoupon.value = null
      selectedBankCard.value = null
      orderDraft.originAmount = '20.01'
      await Promise.all([loadCampaigns(), loadCoupons(), loadOrders()])
      await scrollPhoneContentToTop()
      showMessage(`已切换到 ${userId}`)
    })
  }, '切换用户失败')
}

async function switchPage(page) {
  currentPage.value = page
  if (page !== 'orders' && orderStage.value === 'payment') {
    orderStage.value = 'draft'
    activeOrder.value = null
  }
  await scrollPhoneContentToTop()
}

function pickCoupon(coupon) {
  selectedPaymentCoupon.value = coupon
  selectedBankCard.value = findMatchingCard(coupon.bankName)
}

function clearCouponSelection() {
  selectedPaymentCoupon.value = null
}

function pickBankCard(card) {
  selectedBankCard.value = card
}

async function openOrderWithCoupon(coupon) {
  const threshold = Number(coupon.thresholdAmount || 0)
  const draftAmount = Number(orderDraft.originAmount || 0)
  if (draftAmount < threshold) {
    orderDraft.originAmount = formatAmount(threshold)
  }
  selectedPaymentCoupon.value = coupon
  selectedBankCard.value = findMatchingCard(coupon.bankName)
  currentPage.value = 'orders'
  orderStage.value = 'draft'
  activeOrder.value = null
  await scrollPhoneContentToTop()
}

async function goToPayment() {
  const amount = Number(orderDraft.originAmount || 0)
  if (!amount || amount <= 0) {
    showMessage('请输入正确的订单金额', 'error')
    return
  }

  if (selectedPaymentCoupon.value && amount < Number(selectedPaymentCoupon.value.thresholdAmount || 0)) {
    selectedPaymentCoupon.value = null
  }

  if (selectedPaymentCoupon.value && !selectedBankCard.value) {
    selectedBankCard.value = findMatchingCard(selectedPaymentCoupon.value.bankName)
  }

  await safeRun(async () => {
    await withLoading(async () => {
      const createdOrder = await api.submitOrder({
        originAmount: amount,
      })
      activeOrder.value = createdOrder
      orderStage.value = 'payment'
      currentPage.value = 'orders'
      await loadOrders()
      showMessage('订单已创建，请继续支付')
      await scrollPhoneContentToTop()
    })
  }, '创建订单失败')
}

async function continuePay(order) {
  activeOrder.value = order
  orderStage.value = 'payment'
  currentPage.value = 'orders'
  selectedPaymentCoupon.value = order.couponId
    ? availableCoupons.value.find((coupon) => coupon.couponId === order.couponId) || null
    : null
  selectedBankCard.value = order.payBankName
    ? findMatchingCard(order.payBankName)
    : selectedPaymentCoupon.value
      ? findMatchingCard(selectedPaymentCoupon.value.bankName)
      : null
  await scrollPhoneContentToTop()
}

async function backToOrderDraft() {
  orderStage.value = 'draft'
  activeOrder.value = null
  await scrollPhoneContentToTop()
}

async function claimCampaign(campaign) {
  await safeRun(async () => {
    await withLoading(async () => {
      const result = await api.receiveDiscount(campaign.id)
      await Promise.all([loadCampaigns(), loadCoupons()])
      showMessage(`领取成功，券号 ${result.couponId || result.discountId || ''}`)
    })
  }, '领取失败')
}

async function createActivity() {
  await safeRun(async () => {
    await withLoading(async () => {
      await api.createActivity({
        activityName: activityForm.activityName,
        bankName: activityForm.bankName,
        discountAmount: Number(activityForm.discountAmount),
        thresholdAmount: Number(activityForm.thresholdAmount),
        totalStock: Number(activityForm.totalStock),
        perUserLimit: Number(activityForm.perUserLimit),
        startTime: normalizeDateTime(activityForm.startTime),
        endTime: normalizeDateTime(activityForm.endTime),
        status: activityForm.status,
      })
      resetActivityForm()
      await Promise.all([refreshAdminData(), loadCampaigns()])
      showMessage('活动创建成功')
      await scrollPhoneContentToTop()
    })
  }, '活动创建失败')
}

async function toggleActivityStatus(activity) {
  const nextStatus = activity.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  await safeRun(async () => {
    await withLoading(async () => {
      await api.updateActivityStatus(activity.id, { status: nextStatus })
      await Promise.all([refreshAdminData(), loadCampaigns()])
      showMessage(nextStatus === 'ENABLED' ? '活动已启用' : '活动已停用')
    })
  }, '活动状态更新失败')
}


async function submitForPayment() {
  if (!activeOrder.value) {
    showMessage('请先创建订单', 'error')
    return
  }

  if (selectedPaymentCoupon.value && !selectedBankCard.value) {
    showMessage('请选择银行卡', 'error')
    return
  }

  if (selectedPaymentCoupon.value && selectedBankCard.value?.bankName !== selectedPaymentCoupon.value.bankName) {
    showMessage('银行卡与立减金所属银行不一致', 'error')
    return
  }

  await safeRun(async () => {
    await withLoading(async () => {
      await api.payOrder(activeOrder.value.orderNo, {
        couponId: selectedPaymentCoupon.value?.couponId || null,
        payBankName: selectedBankCard.value?.bankName || null,
      })
      orderStage.value = 'draft'
      activeOrder.value = null
      selectedPaymentCoupon.value = null
      selectedBankCard.value = null
      await Promise.all([loadCoupons(), loadOrders()])
      showMessage('支付成功')
      await scrollPhoneContentToTop()
    })
  }, '支付失败')
}

function openRefundDialog(order) {
  refundTarget.value = order
  refundVisible.value = true
}

function closeRefundDialog() {
  refundVisible.value = false
  refundTarget.value = null
}

async function confirmRefund() {
  if (!refundTarget.value) return
  await safeRun(async () => {
    await withLoading(async () => {
      await api.refundOrder(refundTarget.value.orderNo)
      closeRefundDialog()
      await Promise.all([loadCoupons(), loadOrders()])
      showMessage('退款成功')
    })
  }, '退款失败')
}

function handleBack() {
  if (canGoBack.value) {
    backToOrderDraft()
  }
}

async function refreshOrder(orderNo) {
  await safeRun(async () => {
    await api.getOrder(orderNo)
    await loadOrders()
    showMessage('订单状态已刷新')
  }, '查询订单失败')
}

onMounted(async () => {
  await refreshAll()
})
</script>