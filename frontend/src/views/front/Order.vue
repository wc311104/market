<template>
  <div class="order">
    <div class="container">
      <template v-if="currentView === 'list'">
        <h1 class="page-title">
          <el-icon><List /></el-icon>
          我的订单
        </h1>
        
        <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="order-tabs">
          <el-tab-pane label="全部订单" name="" />
          <el-tab-pane label="待付款" name="pending" />
          <el-tab-pane label="待发货" name="paid" />
          <el-tab-pane label="待收货" name="shipped" />
          <el-tab-pane label="待评价" name="completed" />
          <el-tab-pane label="已取消" name="cancelled" />
        </el-tabs>

        <div class="order-list" v-loading="loading">
          <template v-if="orders.length > 0">
            <div v-for="order in orders" :key="order.id" class="order-card">
              <div class="order-header">
                <div class="order-info">
                  <span class="order-no">订单号：{{ order.orderNo }}</span>
                  <span class="order-time">{{ formatDate(order.createTime) }}</span>
                  <span class="order-store">
                    <el-icon><Shop /></el-icon>
                    AI智能商城
                  </span>
                </div>
                <el-tag :type="getStatusType(order.orderStatus)" effect="dark">{{ order.orderStatusDesc || getStatusText(order.orderStatus) }}</el-tag>
              </div>
              <div class="order-items">
                <div 
                  v-for="item in order.goodsList" 
                  :key="item.goodsId" 
                  class="order-item" 
                  @click="$router.push(`/product/${item.goodsId}`)"
                >
                  <img :src="item.goodsImage || defaultProductImage" :alt="item.goodsName" class="item-image" @error="e => e.target.src = defaultProductImage" />
                  <div class="item-info">
                    <p class="item-name">{{ item.goodsName }}</p>
                  </div>
                  <div class="item-price">¥{{ item.goodsPrice }}</div>
                  <div class="item-quantity">x{{ item.goodsQuantity }}</div>
                </div>
              </div>
              <div class="order-footer">
                <div class="order-total">
                  共 <strong>{{ order.goodsCount }}</strong> 件商品，实付款：
                  <span class="total-price">¥{{ (order.payAmount || 0).toFixed(2) }}</span>
                </div>
                <div class="order-actions">
                  <el-button @click="goToDetail(order.id)">查看详情</el-button>
                  <el-button v-if="order.orderStatus === 0" type="danger" @click="handlePay(order.id)">立即付款</el-button>
                  <el-button v-if="order.orderStatus === 0" @click="handleCancel(order.id)">取消订单</el-button>
                  <el-button v-if="order.orderStatus === 2" type="primary" @click="handleLogistics(order.id)">查看物流</el-button>
                  <el-button v-if="order.orderStatus === 2" type="success" @click="handleConfirm(order.id)">确认收货</el-button>
                  <el-button v-if="order.orderStatus === 3" type="warning" @click="handleReview(order)">去评价</el-button>
                  <el-button v-if="order.orderStatus === 3" @click="handleAfterSale(order)">申请售后</el-button>
                </div>
              </div>
            </div>
          </template>
          <el-empty v-else description="暂无订单">
            <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
          </el-empty>
        </div>

        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="loadOrders"
            @size-change="handleSizeChange"
          />
        </div>
      </template>

      <template v-else-if="currentView === 'confirm'">
        <h1 class="page-title">
          <el-icon><ShoppingCart /></el-icon>
          确认订单
        </h1>

        <div class="confirm-content" v-loading="confirmLoading">
          <div class="confirm-section">
            <div class="section-header">
              <h3 class="section-title">
                <el-icon><Location /></el-icon>
                收货地址
              </h3>
              <el-button type="primary" link @click="showAddressDialog = true">
                {{ selectedAddress ? '更换地址' : '新增地址' }}
              </el-button>
            </div>
            <div v-if="selectedAddress" class="address-card" @click="showAddressDialog = true">
              <div class="address-info">
                <div class="address-top">
                  <span class="consignee">{{ selectedAddress.consignee || selectedAddress.name }}</span>
                  <span class="phone">{{ selectedAddress.phone }}</span>
                  <el-tag v-if="selectedAddress.isDefault" type="primary" size="small">默认</el-tag>
                </div>
                <p class="address-detail">{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detail }}</p>
              </div>
              <el-icon><ArrowRight /></el-icon>
            </div>
            <el-empty v-else description="请选择收货地址" :image-size="80" />
          </div>

          <div class="confirm-section">
            <div class="section-header">
              <h3 class="section-title">
                <el-icon><Goods /></el-icon>
                商品清单
              </h3>
            </div>
            <div class="goods-list">
              <div v-for="item in orderItems" :key="item.id" class="goods-item">
                <img :src="item.image || defaultProductImage" :alt="item.name" class="goods-image" @error="e => e.target.src = defaultProductImage" />
                <div class="goods-info">
                  <p class="goods-name">{{ item.name }}</p>
                  <p class="goods-spec" v-if="item.spec">{{ item.spec }}</p>
                </div>
                <div class="goods-price">¥{{ item.price }}</div>
                <div class="goods-quantity">x{{ item.quantity }}</div>
                <div class="goods-subtotal">¥{{ (item.subtotal || item.price * item.quantity).toFixed(2) }}</div>
              </div>
            </div>
          </div>

          <div class="confirm-section">
            <div class="section-header">
              <h3 class="section-title">
                <el-icon><Money /></el-icon>
                优惠券
              </h3>
            </div>
            <div class="coupon-section">
              <el-select 
                v-model="selectedCouponId" 
                placeholder="选择优惠券" 
                clearable
                style="width: 300px;"
                @change="calculatePrice"
              >
                <el-option 
                  v-for="coupon in availableCoupons" 
                  :key="coupon.id" 
                  :label="`${coupon.name} - 满${coupon.minAmount}减${coupon.discountAmount}`" 
                  :value="coupon.id"
                />
              </el-select>
              <span class="coupon-count">有 {{ availableCoupons.length }} 张可用</span>
            </div>
          </div>

          <div class="confirm-section">
            <div class="section-header">
              <h3 class="section-title">
                <el-icon><Edit /></el-icon>
                订单备注
              </h3>
            </div>
            <el-input 
              v-model="orderRemark" 
              placeholder="选填，可填写您对商品的特殊要求" 
              type="textarea" 
              :rows="2"
              maxlength="200"
              show-word-limit
            />
          </div>

          <div class="order-summary">
            <div class="summary-row">
              <span>商品总额：</span>
              <span>¥{{ goodsTotal.toFixed(2) }}</span>
            </div>
            <div class="summary-row">
              <span>运费：</span>
              <span>{{ shippingFee > 0 ? `¥${shippingFee.toFixed(2)}` : '免运费' }}</span>
            </div>
            <div class="summary-row discount" v-if="couponDiscount > 0">
              <span>优惠券：</span>
              <span>-¥{{ couponDiscount.toFixed(2) }}</span>
            </div>
            <div class="summary-row total">
              <span>应付金额：</span>
              <span class="total-price">¥{{ finalTotal.toFixed(2) }}</span>
            </div>
            <el-button 
              type="primary" 
              size="large" 
              class="submit-btn"
              :disabled="!selectedAddress"
              :loading="submitting"
              @click="submitOrder"
            >
              提交订单
            </el-button>
          </div>
        </div>
      </template>

      <template v-else-if="currentView === 'detail'">
        <h1 class="page-title">
          <el-button type="text" @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          订单详情
        </h1>

        <div class="detail-content" v-loading="detailLoading">
          <div class="status-section" v-if="orderDetail">
            <div class="status-info">
              <el-icon :size="48" :color="getStatusColor(orderDetail.orderStatus)">
                <component :is="getStatusIcon(orderDetail.orderStatus)" />
              </el-icon>
              <div class="status-text">
                <h3>{{ orderDetail.orderStatusDesc || getStatusText(orderDetail.orderStatus) }}</h3>
                <p>{{ getStatusTip(orderDetail.orderStatus) }}</p>
              </div>
            </div>
            <el-steps :active="getStepActive(orderDetail.orderStatus)" finish-status="success" class="order-steps">
              <el-step title="提交订单" />
              <el-step title="支付成功" />
              <el-step title="商品发货" />
              <el-step title="确认收货" />
              <el-step title="订单完成" />
            </el-steps>
          </div>

          <div class="detail-section" v-if="orderDetail">
            <h3 class="section-title">收货信息</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="label">收货人：</span>
                <span class="value">{{ orderDetail.address?.consignee || orderDetail.receiverName }}</span>
              </div>
              <div class="info-item">
                <span class="label">联系电话：</span>
                <span class="value">{{ orderDetail.address?.phone || orderDetail.receiverPhone }}</span>
              </div>
              <div class="info-item full">
                <span class="label">收货地址：</span>
                <span class="value">{{ getReceiverAddress(orderDetail) }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section" v-if="orderDetail">
            <h3 class="section-title">物流信息</h3>
            <div class="logistics-info" v-if="orderDetail.logistics || orderDetail.logisticsNo || orderDetail.trackingNo">
              <p class="logistics-company">
                <el-icon><Van /></el-icon>
                {{ orderDetail.logistics?.company || orderDetail.logisticsCompany || '物流公司' }} {{ orderDetail.logistics?.trackingNo || orderDetail.trackingNo || orderDetail.logisticsNo }}
              </p>
              <div class="logistics-trace" v-if="orderDetail.logistics?.traces?.length">
                <div 
                  v-for="(trace, index) in orderDetail.logistics.traces" 
                  :key="index" 
                  class="trace-item"
                  :class="{ active: index === 0 }"
                >
                  <div class="trace-dot"></div>
                  <div class="trace-content">
                    <p class="trace-text">{{ trace.content }}</p>
                    <p class="trace-time">{{ formatDate(trace.time) }}</p>
                  </div>
                </div>
              </div>
              <p v-else class="trace-text">商家已发货，物流单号可用于到对应快递平台查询。</p>
            </div>
            <el-empty v-else description="暂无物流信息" :image-size="60" />
          </div>

          <div class="detail-section" v-if="orderDetail">
            <h3 class="section-title">商品信息</h3>
            <div class="goods-list">
              <div 
                v-for="item in getOrderItems(orderDetail)" 
                :key="item.id || item.goodsId" 
                class="goods-item"
                @click="$router.push(`/product/${item.goodsId}`)"
              >
                <img :src="item.goodsImage || defaultProductImage" :alt="item.goodsName" class="goods-image" @error="e => e.target.src = defaultProductImage" />
                <div class="goods-info">
                  <p class="goods-name">{{ item.goodsName }}</p>
                </div>
                <div class="goods-price">¥{{ item.goodsPrice }}</div>
                <div class="goods-quantity">x{{ item.goodsQuantity }}</div>
                <div class="goods-subtotal">¥{{ (item.goodsPrice * item.goodsQuantity).toFixed(2) }}</div>
              </div>
            </div>
          </div>

          <div class="detail-section" v-if="orderDetail">
            <h3 class="section-title">订单信息</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="label">订单编号：</span>
                <span class="value">{{ orderDetail.orderNo }}</span>
                <el-button type="text" @click="copyOrderNo">复制</el-button>
              </div>
              <div class="info-item">
                <span class="label">下单时间：</span>
                <span class="value">{{ formatDate(orderDetail.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">支付方式：</span>
                <span class="value">{{ orderDetail.paymentMethod || '在线支付' }}</span>
              </div>
              <div class="info-item">
                <span class="label">支付时间：</span>
                <span class="value">{{ orderDetail.payTime ? formatDate(orderDetail.payTime) : '-' }}</span>
              </div>
              <div class="info-item full">
                <span class="label">订单备注：</span>
                <span class="value">{{ orderDetail.remark || '无' }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section price-section" v-if="orderDetail">
            <div class="price-row">
              <span>商品总额：</span>
              <span>¥{{ (orderDetail.totalAmount || 0).toFixed(2) }}</span>
            </div>
            <div class="price-row">
              <span>运费：</span>
              <span>{{ (orderDetail.freightAmount || 0) > 0 ? `¥${(orderDetail.freightAmount || 0).toFixed(2)}` : '免运费' }}</span>
            </div>
            <div class="price-row discount" v-if="(orderDetail.discountAmount || 0) > 0">
              <span>优惠：</span>
              <span>-¥{{ (orderDetail.discountAmount || 0).toFixed(2) }}</span>
            </div>
            <div class="price-row total">
              <span>实付款：</span>
              <span class="final-price">¥{{ (orderDetail.payAmount || 0).toFixed(2) }}</span>
            </div>
          </div>

          <div class="detail-actions" v-if="orderDetail">
            <el-button @click="goBack">返回</el-button>
            <el-button v-if="orderDetail.orderStatus === 0" type="danger" @click="handlePay(orderDetail.id)">立即付款</el-button>
            <el-button v-if="orderDetail.orderStatus === 0" @click="handleCancel(orderDetail.id)">取消订单</el-button>
            <el-button v-if="orderDetail.orderStatus === 2" type="success" @click="handleConfirm(orderDetail.id)">确认收货</el-button>
            <el-button v-if="orderDetail.orderStatus === 3" type="warning" @click="handleReview(orderDetail)">去评价</el-button>
            <el-button v-if="orderDetail.orderStatus === 3" @click="handleAfterSale(orderDetail)">申请售后</el-button>
          </div>
        </div>
      </template>
    </div>

    <el-dialog v-model="showAddressDialog" title="选择收货地址" width="600px">
      <div class="address-dialog">
        <div class="address-list">
          <div 
            v-for="addr in addresses" 
            :key="addr.id" 
            class="address-option"
            :class="{ active: selectedAddress?.id === addr.id }"
            @click="selectAddress(addr)"
          >
            <div class="address-main">
              <div class="address-top">
                <span class="consignee">{{ addr.consignee || addr.name }}</span>
                <span class="phone">{{ addr.phone }}</span>
                <el-tag v-if="addr.isDefault" type="primary" size="small">默认</el-tag>
              </div>
              <p class="address-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</p>
            </div>
            <div class="address-actions">
              <el-radio :model-value="selectedAddress?.id" :label="addr.id" />
            </div>
          </div>
          <el-empty v-if="addresses.length === 0" description="暂无收货地址" />
        </div>
        <div class="dialog-footer">
          <el-button @click="showAddAddress = true">新增地址</el-button>
          <el-button type="primary" @click="confirmAddress">确定</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showAddAddress" title="新增收货地址" width="500px">
      <el-form :model="addressForm" :rules="addressRules" ref="addressFormRef" label-width="80px">
        <el-form-item label="收货人" prop="consignee">
          <el-input v-model="addressForm.consignee" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区" prop="region">
          <el-cascader 
            v-model="addressForm.region" 
            :options="regionOptions" 
            placeholder="请选择省/市/区"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="addressForm.detail" placeholder="请输入详细地址" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddAddress = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReviewDialog" title="评价商品" width="600px">
      <div v-if="reviewOrder" class="review-form">
          <div v-for="item in reviewOrder.items" :key="item.id || item.goodsId" class="review-item">
            <div class="review-goods">
              <img :src="item.goodsImage || defaultProductImage" :alt="item.goodsName" class="goods-image" @error="e => e.target.src = defaultProductImage" />
              <div class="goods-info">
                <p class="goods-name">{{ item.goodsName }}</p>
            </div>
          </div>
          <div class="review-rating">
            <span class="rating-label">商品评分：</span>
            <el-rate v-model="item.rating" :max="5" />
          </div>
          <el-form-item label="评价内容">
            <el-input 
              v-model="item.reviewContent" 
              placeholder="请输入评价内容..." 
              type="textarea" 
              :rows="3"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>
      </div>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showAfterSaleDialog" title="申请售后" width="620px" destroy-on-close>
      <el-form :model="afterSaleForm" :rules="afterSaleRules" ref="afterSaleFormRef" label-width="96px" class="after-sale-form">
        <el-form-item label="售后商品" prop="orderItemId">
          <el-select v-model="afterSaleForm.orderItemId" placeholder="请选择要申请售后的商品" style="width: 100%;" @change="syncAfterSaleItem">
            <el-option
              v-for="item in afterSaleItems"
              :key="item.id || item.goodsId"
              :label="`${item.goodsName} x${item.goodsQuantity}`"
              :value="item.id || item.orderItemId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="售后类型" prop="aftersaleType">
          <el-radio-group v-model="afterSaleForm.aftersaleType">
            <el-radio :value="1">仅退款</el-radio>
            <el-radio :value="2">退货退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="退款原因" prop="aftersaleReason">
          <el-select v-model="afterSaleForm.aftersaleReason" placeholder="请选择退款原因" style="width: 100%;">
            <el-option v-for="reason in refundReasons" :key="reason" :label="reason" :value="reason" />
          </el-select>
        </el-form-item>
        <el-form-item label="退款金额" prop="refundAmount">
          <el-input-number v-model="afterSaleForm.refundAmount" :min="0" :precision="2" style="width: 180px;" />
        </el-form-item>
        <el-form-item label="问题描述">
          <el-input
            v-model="afterSaleForm.aftersaleDescription"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            placeholder="补充说明商品问题、退款诉求或物流情况"
          />
        </el-form-item>
        <el-form-item label="凭证图片">
          <div class="evidence-inputs">
            <el-input
              v-for="(_, index) in afterSaleImageInputs"
              :key="index"
              v-model="afterSaleImageInputs[index]"
              placeholder="可粘贴图片 URL，演示环境可留空"
            >
              <template #append>
                <el-button @click="removeEvidence(index)">移除</el-button>
              </template>
            </el-input>
            <el-button type="primary" plain @click="addEvidence">添加凭证</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAfterSaleDialog = false">取消</el-button>
        <el-button type="primary" :loading="afterSaleSubmitting" @click="submitAfterSale">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, markRaw } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useCartStore } from '../../store/modules/cart'
import { 
  getOrderList, getOrderDetail, createOrder, payOrder, 
  cancelOrder, confirmReceive 
} from '../../api/order'
import { getAddressList, addAddress, setDefaultAddress } from '../../api/address'
import { getMyCoupons, getAvailableCoupons } from '../../api/coupon'
import { applyAftersale } from '../../api/aftersale'
import { addReview } from '../../api/review'
import { formatDate } from '../../utils'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  List, Shop, ArrowRight, Location, Goods, Money, Edit,
  ArrowLeft, Van, CircleCheck, Clock, Warning
} from '@element-plus/icons-vue'

const router = useRouter()

const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image&image_size=square'
const route = useRoute()
const cartStore = useCartStore()

const loading = ref(false)
const orders = ref([])
const activeTab = ref('')
const tabStatusMap = { pending: 0, paid: 1, shipped: 2, completed: 3, cancelled: 4 }
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const currentView = ref('list')
const confirmLoading = ref(false)
const detailLoading = ref(false)
const orderDetail = ref(null)
const orderItems = ref([])
const selectedAddress = ref(null)
const addresses = ref([])
const selectedCouponId = ref(null)
const availableCoupons = ref([])
const orderRemark = ref('')
const submitting = ref(false)

const showAddressDialog = ref(false)
const showAddAddress = ref(false)
const addressFormRef = ref(null)
const addressForm = reactive({
  consignee: '',
  phone: '',
  region: [],
  detail: '',
  isDefault: false
})
const addressRules = {
  consignee: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  region: [{ required: true, message: '请选择所在地区', trigger: 'change' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const regionOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      { value: '北京市', label: '北京市', children: [{ value: '东城区', label: '东城区' }, { value: '西城区', label: '西城区' }] }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      { value: '上海市', label: '上海市', children: [{ value: '黄浦区', label: '黄浦区' }, { value: '浦东新区', label: '浦东新区' }] }
    ]
  },
  {
    value: '广东省',
    label: '广东省',
    children: [
      { value: '广州市', label: '广州市', children: [{ value: '天河区', label: '天河区' }, { value: '越秀区', label: '越秀区' }] },
      { value: '深圳市', label: '深圳市', children: [{ value: '南山区', label: '南山区' }, { value: '福田区', label: '福田区' }] }
    ]
  }
]

const showReviewDialog = ref(false)
const reviewOrder = ref(null)
const showAfterSaleDialog = ref(false)
const afterSaleSubmitting = ref(false)
const afterSaleFormRef = ref(null)
const afterSaleItems = ref([])
const afterSaleImageInputs = ref([''])
const afterSaleForm = reactive({
  orderId: null,
  orderItemId: null,
  aftersaleType: 1,
  aftersaleReason: '',
  aftersaleDescription: '',
  refundAmount: 0
})
const refundReasons = [
  '七天无理由退货',
  '商品质量问题',
  '商品与描述不符',
  '少件/漏发',
  '包装破损',
  '不喜欢/不想要',
  '价格变化',
  '其他原因'
]
const afterSaleRules = {
  orderItemId: [{ required: true, message: '请选择售后商品', trigger: 'change' }],
  aftersaleType: [{ required: true, message: '请选择售后类型', trigger: 'change' }],
  aftersaleReason: [{ required: true, message: '请选择退款原因', trigger: 'change' }],
  refundAmount: [{ required: true, message: '请填写退款金额', trigger: 'change' }]
}

const statusMap = {
  0: { text: '待付款', type: 'warning', color: '#e6a23c', icon: markRaw(Clock) },
  1: { text: '待发货', type: 'primary', color: '#409eff', icon: markRaw(Money) },
  2: { text: '待收货', type: 'info', color: '#909399', icon: markRaw(Van) },
  3: { text: '已完成', type: 'success', color: '#67c23a', icon: markRaw(CircleCheck) },
  4: { text: '已取消', type: 'danger', color: '#f56c6c', icon: markRaw(Warning) },
  5: { text: '售后中', type: 'warning', color: '#e6a23c', icon: markRaw(Warning) }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'
const getStatusColor = (status) => statusMap[status]?.color || '#909399'
const getStatusIcon = (status) => statusMap[status]?.icon || markRaw(CircleCheck)

const getStatusTip = (status) => {
  const tips = {
    0: '请尽快完成支付，超时订单将自动取消',
    1: '商家正在备货，请耐心等待',
    2: '商品正在配送中，请注意查收',
    3: '感谢您的购买，欢迎再次光临',
    4: '订单已取消，如有疑问请联系客服',
    5: '售后处理中，请耐心等待'
  }
  return tips[status] || ''
}

const getStepActive = (status) => {
  const steps = { 0: 1, 1: 2, 2: 3, 3: 5, 4: 0, 5: 3 }
  return steps[status] || 0
}

const getOrderItems = (order) => {
  return order?.items || order?.orderItems || order?.goodsList || []
}

const getReceiverAddress = (order) => {
  if (order?.receiverAddress) return order.receiverAddress
  const address = order?.address
  if (!address) return '-'
  return `${address.province || ''}${address.city || ''}${address.district || ''}${address.detail || ''}` || '-'
}

const getItemRefundAmount = (item) => {
  const price = Number(item?.goodsAmount || 0) || Number(item?.goodsPrice || 0) * Number(item?.goodsQuantity || 1)
  return Number(price.toFixed(2))
}

const goodsTotal = computed(() => {
  return orderItems.value.reduce((sum, item) => sum + (item.subtotal || (item.price || 0) * (item.quantity || 0)), 0)
})

const shippingFee = computed(() => {
  return goodsTotal.value >= 99 ? 0 : 10
})

const couponDiscount = computed(() => {
  if (!selectedCouponId.value) return 0
  const coupon = availableCoupons.value.find(c => c.id === selectedCouponId.value)
  return coupon ? coupon.discountAmount : 0
})

const finalTotal = computed(() => {
  return Math.max(0, goodsTotal.value + shippingFee.value - couponDiscount.value)
})

const handleTabChange = () => {
  page.value = 1
  loadOrders()
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      pageNum: page.value,
      pageSize: pageSize.value,
      orderStatus: activeTab.value ? tabStatusMap[activeTab.value] : undefined
    })
    orders.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  page.value = 1
  loadOrders()
}

const loadAddresses = async () => {
  try {
    const res = await getAddressList()
    addresses.value = res || []
    if (addresses.value.length > 0 && !selectedAddress.value) {
      selectedAddress.value = addresses.value.find(a => a.isDefault) || addresses.value[0]
    }
  } catch (error) {
    console.error('加载地址失败:', error)
  }
}

const loadCoupons = async () => {
  try {
    const res = await getAvailableCoupons(goodsTotal.value)
    availableCoupons.value = res.list || res.records || res || []
  } catch (error) {
    console.error('加载优惠券失败:', error)
  }
}

const calculatePrice = () => {
  // 价格会通过 computed 自动计算
}

const selectAddress = (addr) => {
  selectedAddress.value = addr
}

const confirmAddress = () => {
  showAddressDialog.value = false
}

const saveAddress = async () => {
  if (!addressFormRef.value) return
  try {
    await addressFormRef.value.validate()
    const addrData = {
      name: addressForm.consignee,
      phone: addressForm.phone,
      province: addressForm.region[0],
      city: addressForm.region[1],
      district: addressForm.region[2],
      detail: addressForm.detail,
      isDefault: addressForm.isDefault ? 1 : 0
    }
    await addAddress(addrData)
    ElMessage.success('添加成功')
    showAddAddress.value = false
    loadAddresses()
  } catch (error) {
    console.error('保存地址失败:', error)
  }
}

const goToDetail = (id) => {
  currentView.value = 'detail'
  loadOrderDetail(id)
}

const loadOrderDetail = async (id) => {
  detailLoading.value = true
  try {
    const res = await getOrderDetail(id)
    orderDetail.value = res
  } catch (error) {
    console.error('加载订单详情失败:', error)
  } finally {
    detailLoading.value = false
  }
}

const goBack = () => {
  currentView.value = 'list'
  orderDetail.value = null
}

const handlePay = async (id) => {
  try {
    await ElMessageBox.confirm('确定要支付该订单吗？', '提示', {
      confirmButtonText: '确定支付',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await payOrder(id)
    ElMessage.success('支付成功')
    if (currentView.value === 'list') {
      loadOrders()
    } else {
      loadOrderDetail(id)
    }
  } catch {
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelOrder(id)
    ElMessage.success('取消成功')
    if (currentView.value === 'list') {
      loadOrders()
    } else {
      loadOrderDetail(id)
    }
  } catch {
  }
}

const handleConfirm = async (id) => {
  try {
    await ElMessageBox.confirm('确定已收到商品吗？', '提示', {
      confirmButtonText: '确定收货',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await confirmReceive(id)
    ElMessage.success('确认收货成功')
    if (currentView.value === 'list') {
      loadOrders()
    } else {
      loadOrderDetail(id)
    }
  } catch {
  }
}

const handleLogistics = (id) => {
  const current = currentView.value === 'detail' ? orderDetail.value : orders.value.find(item => item.id === id)
  if (current?.logisticsNo || current?.trackingNo) {
    ElMessage.info(`物流单号：${current.trackingNo || current.logisticsNo}`)
  } else {
    ElMessage.info('暂无物流信息')
  }
}

const handleReview = async (order) => {
  if (!getOrderItems(order).length || getOrderItems(order).some(item => !item.goodsId && !item.productId)) {
    order = await getOrderDetail(order.id)
  }
  const items = getOrderItems(order)
  reviewOrder.value = {
    ...order,
    items: items.map(item => ({ ...item, rating: 5, reviewContent: '' }))
  }
  showReviewDialog.value = true
}

const handleAfterSale = async (order) => {
  let items = getOrderItems(order)
  if (!items.length || items.some(item => !item.id && !item.orderItemId)) {
    order = await getOrderDetail(order.id)
    items = getOrderItems(order)
  }
  if (!items.length) {
    ElMessage.warning('当前订单暂无可申请售后的商品')
    return
  }
  afterSaleItems.value = items
  afterSaleForm.orderId = order.id
  afterSaleForm.orderItemId = items[0].id || items[0].orderItemId
  afterSaleForm.aftersaleType = 1
  afterSaleForm.aftersaleReason = ''
  afterSaleForm.aftersaleDescription = ''
  afterSaleForm.refundAmount = getItemRefundAmount(items[0])
  afterSaleImageInputs.value = ['']
  showAfterSaleDialog.value = true
}

const syncAfterSaleItem = () => {
  const item = afterSaleItems.value.find(goods => (goods.id || goods.orderItemId) === afterSaleForm.orderItemId)
  afterSaleForm.refundAmount = getItemRefundAmount(item)
}

const addEvidence = () => {
  afterSaleImageInputs.value.push('')
}

const removeEvidence = (index) => {
  if (afterSaleImageInputs.value.length === 1) {
    afterSaleImageInputs.value[0] = ''
    return
  }
  afterSaleImageInputs.value.splice(index, 1)
}

const submitAfterSale = async () => {
  if (!afterSaleFormRef.value) return
  try {
    await afterSaleFormRef.value.validate()
    afterSaleSubmitting.value = true
    await applyAftersale({
      orderId: afterSaleForm.orderId,
      orderItemId: afterSaleForm.orderItemId,
      aftersaleType: afterSaleForm.aftersaleType,
      aftersaleReason: afterSaleForm.aftersaleReason,
      aftersaleDescription: afterSaleForm.aftersaleDescription,
      aftersaleImages: afterSaleImageInputs.value.map(item => item.trim()).filter(Boolean),
      refundAmount: afterSaleForm.refundAmount
    })
    ElMessage.success('售后申请已提交')
    showAfterSaleDialog.value = false
    if (currentView.value === 'list') {
      loadOrders()
    } else if (orderDetail.value?.id) {
      loadOrderDetail(orderDetail.value.id)
    }
  } catch (error) {
    if (error?.message) {
      console.error('提交售后失败:', error)
    }
  } finally {
    afterSaleSubmitting.value = false
  }
}

const submitReview = async () => {
  try {
    for (const item of reviewOrder.value.items) {
      await addReview({
        orderId: reviewOrder.value.id,
        productId: item.productId || item.goodsId,
        rating: item.rating,
        content: item.reviewContent
      })
    }
    ElMessage.success('评价成功')
    showReviewDialog.value = false
    if (currentView.value === 'list') {
      loadOrders()
    } else {
      loadOrderDetail(orderDetail.value.id)
    }
  } catch (error) {
    ElMessage.error('评价失败')
  }
}

const submitOrder = async () => {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  submitting.value = true
  try {
    const res = await createOrder({
      addressId: selectedAddress.value.id,
      couponId: selectedCouponId.value,
      remark: orderRemark.value,
      goodsList: cartStore.selectedItems.map(item => ({
        goodsId: item.productId,
        quantity: item.quantity,
        skuId: item.skuId
      }))
    })
    ElMessage.success('订单创建成功')
    for (const item of cartStore.selectedItems) {
      await cartStore.deleteCartItemAction(item.id)
    }
    currentView.value = 'list'
    loadOrders()
  } catch (error) {
    ElMessage.error('订单创建失败')
  } finally {
    submitting.value = false
  }
}

const copyOrderNo = () => {
  if (orderDetail.value?.orderNo) {
    navigator.clipboard.writeText(orderDetail.value.orderNo)
    ElMessage.success('复制成功')
  }
}

watch(() => route.query, async (query) => {
  if (query.action === 'confirm') {
    currentView.value = 'confirm'
    // 先从API获取最新购物车数据，确保数量和价格正确
    await cartStore.getCartListAction()
    orderItems.value = cartStore.selectedItems
    loadAddresses()
    loadCoupons()
  } else if (query.id) {
    currentView.value = 'detail'
    loadOrderDetail(query.id)
  } else {
    currentView.value = 'list'
    loadOrders()
  }
}, { immediate: true })

onMounted(() => {
  if (route.query.status) {
    activeTab.value = route.query.status
  }
})
</script>

<style scoped>
.order {
  padding: 20px 0 40px;
  background: linear-gradient(180deg, #f8f9fa 0%, #ffffff 100%);
  min-height: 100vh;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: bold;
}

.order-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 0 20px;
  margin-bottom: 20px;
  box-shadow: var(--shadow-light);
}

.order-list {
  min-height: 300px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 20px;
  overflow: hidden;
  border: 1px solid #ebeef5;
  transition: var(--transition-normal);
}

.order-card:hover {
  border-color: var(--primary-color);
  box-shadow: var(--shadow-primary);
  transform: translateY(-2px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: linear-gradient(135deg, #f5f7fa, #fff);
  border-bottom: 1px solid #ebeef5;
}

.order-info {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 14px;
  color: #666;
}

.order-no {
  color: #333;
  font-weight: 500;
}

.order-store {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #409EFF;
}

.order-items {
  padding: 10px 20px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 0;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px;
}

.item-spec {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.item-price {
  width: 100px;
  text-align: right;
  color: #333;
  font-size: 14px;
}

.item-quantity {
  width: 60px;
  text-align: right;
  color: #999;
  font-size: 14px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #fafafa;
  border-top: 1px solid #ebeef5;
}

.order-total {
  font-size: 14px;
  color: #666;
}

.total-price {
  color: #f56c6c;
  font-size: 22px;
  font-weight: bold;
  margin: 0 5px;
}

.shipping {
  color: #999;
  font-size: 12px;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

.confirm-content {
  min-height: 500px;
}

.confirm-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-title {
  font-size: 18px;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.address-card:hover {
  border-color: #409EFF;
  background: #ecf5ff;
}

.address-top {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.consignee {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.phone {
  font-size: 14px;
  color: #666;
}

.address-detail {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.goods-list {
  border-top: 1px solid #ebeef5;
}

.goods-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.goods-item:last-child {
  border-bottom: none;
}

.goods-item:hover {
  cursor: pointer;
}

.goods-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.goods-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px;
}

.goods-spec {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.goods-price {
  width: 100px;
  text-align: right;
  color: #333;
  font-size: 14px;
}

.goods-quantity {
  width: 60px;
  text-align: right;
  color: #999;
  font-size: 14px;
}

.goods-subtotal {
  width: 100px;
  text-align: right;
  color: #f56c6c;
  font-size: 16px;
  font-weight: 500;
}

.coupon-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.coupon-count {
  font-size: 14px;
  color: #999;
}

.order-summary {
  background: #fff;
  border-radius: 8px;
  padding: 25px;
  margin-top: 20px;
}

.summary-row {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  color: #666;
}

.summary-row span:last-child {
  min-width: 100px;
  text-align: right;
}

.summary-row.discount span:last-child {
  color: #67C23A;
}

.summary-row.total {
  padding-top: 15px;
  margin-top: 15px;
  border-top: 1px solid #ebeef5;
  font-size: 16px;
}

.total-price {
  color: #f56c6c;
  font-size: 28px;
  font-weight: bold;
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
  height: 50px;
  font-size: 18px;
}

.detail-content {
  min-height: 500px;
}

.status-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  padding: 30px;
  color: #fff;
  margin-bottom: 20px;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
}

.status-text h3 {
  font-size: 24px;
  margin: 0 0 8px;
}

.status-text p {
  font-size: 14px;
  margin: 0;
  opacity: 0.9;
}

.order-steps {
  background: rgba(255, 255, 255, 0.1);
  padding: 20px;
  border-radius: 8px;
}

.detail-section {
  background: #fff;
  border-radius: 8px;
  padding: 25px;
  margin-bottom: 20px;
}

.detail-section .section-title {
  font-size: 16px;
  color: #333;
  margin: 0 0 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.info-item.full {
  grid-column: 1 / -1;
}

.info-item .label {
  color: #999;
  min-width: 80px;
}

.info-item .value {
  color: #333;
  flex: 1;
}

.logistics-info {
  padding: 10px 0;
}

.logistics-company {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #333;
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.logistics-trace {
  position: relative;
  padding-left: 20px;
}

.trace-item {
  position: relative;
  padding: 0 0 20px 25px;
  border-left: 2px solid #e4e7ed;
}

.trace-item:last-child {
  padding-bottom: 0;
  border-left-color: transparent;
}

.trace-dot {
  position: absolute;
  left: -7px;
  top: 0;
  width: 12px;
  height: 12px;
  background: #c0c4cc;
  border-radius: 50%;
}

.trace-item.active .trace-dot {
  background: #409EFF;
  box-shadow: 0 0 0 4px rgba(64, 158, 255, 0.2);
}

.trace-text {
  font-size: 14px;
  color: #333;
  margin: 0 0 5px;
}

.trace-item.active .trace-text {
  color: #409EFF;
  font-weight: 500;
}

.trace-time {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.price-section {
  background: #fafafa;
}

.price-row {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  color: #666;
}

.price-row span:last-child {
  min-width: 100px;
  text-align: right;
}

.price-row.discount span:last-child {
  color: #67C23A;
}

.price-row.total {
  padding-top: 15px;
  margin-top: 15px;
  border-top: 1px solid #ebeef5;
  font-size: 16px;
}

.final-price {
  color: #f56c6c;
  font-size: 28px;
  font-weight: bold;
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.address-dialog .address-list {
  max-height: 400px;
  overflow-y: auto;
}

.address-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 2px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-option:hover,
.address-option.active {
  border-color: #409EFF;
  background: #ecf5ff;
}

.address-main {
  flex: 1;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.review-form .review-item {
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
}

.review-form .review-item:last-child {
  border-bottom: none;
}

.after-sale-form {
  padding-right: 8px;
}

.evidence-inputs {
  display: flex;
  width: 100%;
  flex-direction: column;
  gap: 10px;
}

.review-goods {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.review-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.rating-label {
  font-size: 14px;
  color: #666;
}

@media (max-width: 768px) {
  .order-header,
  .order-footer {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .goods-item {
    flex-wrap: wrap;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .order-steps {
    display: none;
  }
}
</style>
