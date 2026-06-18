<template>
  <div class="user-center">
    <div class="container">
      <div class="user-content">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="user-info-card">
              <div class="avatar-section">
                <el-avatar :size="100" :src="userStore.userInfo?.avatar">
                  {{ userStore.userInfo?.username?.charAt(0)?.toUpperCase() }}
                </el-avatar>
                <h3 class="username">{{ userStore.userInfo?.username }}</h3>
                <el-tag :type="userStore.userInfo?.role === 'admin' ? 'danger' : 'primary'">
                  {{ userStore.userInfo?.role === 'admin' ? '管理员' : '普通用户' }}
                </el-tag>
              </div>
              <el-divider />
              <el-menu :default-active="activeMenu" @select="handleMenuSelect" class="user-menu">
                <el-menu-item index="profile">
                  <el-icon><User /></el-icon>
                  <span>个人信息</span>
                </el-menu-item>
                <el-menu-item index="orders">
                  <el-icon><List /></el-icon>
                  <span>我的订单</span>
                </el-menu-item>
                <el-menu-item index="favorites">
                  <el-icon><Star /></el-icon>
                  <span>我的收藏</span>
                </el-menu-item>
                <el-menu-item index="address">
                  <el-icon><Location /></el-icon>
                  <span>收货地址</span>
                </el-menu-item>
                <el-menu-item index="coupons">
                  <el-icon><Discount /></el-icon>
                  <span>我的优惠券</span>
                </el-menu-item>
                <el-menu-item index="reviews">
                  <el-icon><Edit /></el-icon>
                  <span>评价管理</span>
                </el-menu-item>
                <el-menu-item index="aftersale">
                  <el-icon><Service /></el-icon>
                  <span>售后管理</span>
                </el-menu-item>
                <el-menu-item index="ai-assistant">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>AI助手</span>
                </el-menu-item>
              </el-menu>
            </el-card>
          </el-col>
          <el-col :span="18">
            <el-card v-loading="loading" class="content-card">
              <template v-if="activeMenu === 'profile'">
                <h3 class="section-title">
                  <el-icon><User /></el-icon>
                  个人信息
                </h3>
                <el-form :model="profileForm" label-width="100px" style="max-width: 500px;">
                  <el-form-item label="头像">
                    <el-avatar :size="80" :src="profileForm.avatar">
                      {{ profileForm.username?.charAt(0)?.toUpperCase() }}
                    </el-avatar>
                  </el-form-item>
                  <el-form-item label="用户名">
                    <el-input v-model="profileForm.username" placeholder="请输入用户名" />
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                  </el-form-item>
                  <el-form-item label="手机号">
                    <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
                  </el-form-item>
                  <el-form-item label="性别">
                    <el-radio-group v-model="profileForm.gender">
                      <el-radio value="male">男</el-radio>
                      <el-radio value="female">女</el-radio>
                      <el-radio value="other">保密</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="个人简介">
                    <el-input v-model="profileForm.bio" type="textarea" :rows="3" placeholder="介绍一下自己吧" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="saveProfile">保存修改</el-button>
                  </el-form-item>
                </el-form>
              </template>

              <template v-else-if="activeMenu === 'orders'">
                <h3 class="section-title">
                  <el-icon><List /></el-icon>
                  我的订单
                </h3>
                <div class="order-stats">
                  <div class="stat-item" @click="goToOrder('')">
                    <el-icon :size="32" color="#409eff"><List /></el-icon>
                    <span class="stat-label">全部订单</span>
                  </div>
                  <div class="stat-item" @click="goToOrder('pending')">
                    <el-icon :size="32" color="#e6a23c"><Clock /></el-icon>
                    <span class="stat-label">待付款</span>
                    <span class="stat-count" v-if="orderStats.pending">{{ orderStats.pending }}</span>
                  </div>
                  <div class="stat-item" @click="goToOrder('paid')">
                    <el-icon :size="32" color="#409eff"><Money /></el-icon>
                    <span class="stat-label">待发货</span>
                    <span class="stat-count" v-if="orderStats.paid">{{ orderStats.paid }}</span>
                  </div>
                  <div class="stat-item" @click="goToOrder('shipped')">
                    <el-icon :size="32" color="#909399"><Van /></el-icon>
                    <span class="stat-label">待收货</span>
                    <span class="stat-count" v-if="orderStats.shipped">{{ orderStats.shipped }}</span>
                  </div>
                  <div class="stat-item" @click="goToOrder('completed')">
                    <el-icon :size="32" color="#67c23a"><CircleCheck /></el-icon>
                    <span class="stat-label">已完成</span>
                  </div>
                  <div class="stat-item" @click="goToOrder('cancelled')">
                    <el-icon :size="32" color="#f56c6c"><Warning /></el-icon>
                    <span class="stat-label">已取消</span>
                  </div>
                </div>

                <el-tabs v-model="orderActiveTab" @tab-change="handleOrderTabChange" class="order-tabs" style="margin-bottom: 20px;">
                  <el-tab-pane label="全部" name="" />
                  <el-tab-pane label="待付款" name="pending" />
                  <el-tab-pane label="待发货" name="paid" />
                  <el-tab-pane label="待收货" name="shipped" />
                  <el-tab-pane label="已完成" name="completed" />
                  <el-tab-pane label="已取消" name="cancelled" />
                </el-tabs>

                <div class="order-list" v-loading="orderLoading">
                  <template v-if="orderList.length > 0">
                    <div v-for="order in orderList" :key="order.id" class="order-card">
                      <div class="order-header">
                        <div class="order-info">
                          <span class="order-no">订单号：{{ order.orderNo }}</span>
                          <span class="order-time">{{ formatDate(order.createTime) }}</span>
                          <span class="order-store">
                            <el-icon><Shop /></el-icon>
                            AI智能商城
                          </span>
                        </div>
                        <el-tag :type="getOrderStatusType(order.orderStatus)" effect="dark">{{ getOrderStatusText(order.orderStatus) }}</el-tag>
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
                            <p class="item-spec" v-if="item.spec">{{ item.spec }}</p>
                          </div>
                          <div class="item-price">¥{{ item.goodsPrice }}</div>
                          <div class="item-quantity">x{{ item.goodsQuantity }}</div>
                        </div>
                      </div>
                      <div class="order-footer">
                        <div class="order-total">
                          共 <strong>{{ order.goodsCount }}</strong> 件商品，实付款：
                          <span class="total-price">¥{{ order.totalAmount }}</span>
                        </div>
                        <div class="order-actions">
                          <el-button @click="openOrderDetail(order.id)">查看详情</el-button>
                          <el-button v-if="order.orderStatus === 0" type="danger" @click="handleOrderPay(order.id)">立即付款</el-button>
                          <el-button v-if="order.orderStatus === 0" @click="handleOrderCancel(order.id)">取消订单</el-button>
                          <el-button v-if="order.orderStatus === 2" type="success" @click="handleOrderConfirm(order.id)">确认收货</el-button>
                          <el-button v-if="order.orderStatus === 3" @click="$router.push('/order?action=aftersale')">申请售后</el-button>
                        </div>
                      </div>
                    </div>
                  </template>
                  <el-empty v-else description="暂无订单">
                    <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
                  </el-empty>
                </div>

                <div class="pagination" v-if="orderTotal > 0">
                  <el-pagination
                    v-model:current-page="orderPage"
                    v-model:page-size="orderPageSize"
                    :total="orderTotal"
                    :page-sizes="[10, 20, 50]"
                    layout="total, sizes, prev, pager, next, jumper"
                    @current-change="handleOrderPageChange"
                    @size-change="handleOrderSizeChange"
                  />
                </div>
              </template>

              <template v-else-if="activeMenu === 'favorites'">
                <h3 class="section-title">
                  <el-icon><Star /></el-icon>
                  我的收藏
                </h3>
                <div v-loading="favoriteLoading" class="favorite-list">
                  <template v-if="favoriteList.length > 0">
                    <el-row :gutter="20">
                      <el-col :span="8" v-for="item in favoriteList" :key="item.productId">
                        <el-card class="favorite-card" @click="$router.push(`/product/${item.productId}`)">
                          <img :src="item.productImage || defaultProductImage" :alt="item.productName" class="favorite-image" @error="e => e.target.src = defaultProductImage" />
                          <div class="favorite-info">
                            <p class="favorite-name">{{ item.productName }}</p>
                            <div class="favorite-price-row">
                              <span class="favorite-price">¥{{ item.productPrice }}</span>
                              <el-button type="danger" text @click.stop="removeFavorite(item.productId)">
                                <el-icon><Delete /></el-icon>
                                取消收藏
                              </el-button>
                            </div>
                          </div>
                        </el-card>
                      </el-col>
                    </el-row>
                    <div class="pagination">
                      <el-pagination
                        v-model:current-page="favoritePage"
                        v-model:page-size="favoritePageSize"
                        :total="favoriteTotal"
                        layout="prev, pager, next"
                        @current-change="loadFavorites"
                      />
                    </div>
                  </template>
                  <el-empty v-else description="暂无收藏商品">
                    <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
                  </el-empty>
                </div>
              </template>

              <template v-else-if="activeMenu === 'address'">
                <div class="section-header">
                  <h3 class="section-title">
                    <el-icon><Location /></el-icon>
                    收货地址管理
                  </h3>
                  <el-button type="primary" @click="showAddressDialog = true">
                    <el-icon><Plus /></el-icon>
                    新增地址
                  </el-button>
                </div>
                <div v-loading="addressLoading" class="address-list">
                  <template v-if="addressList.length > 0">
                    <div v-for="addr in addressList" :key="addr.id" class="address-card">
                      <div class="address-main">
                        <div class="address-top">
                          <span class="consignee">{{ addr.consignee }}</span>
                          <span class="phone">{{ addr.phone }}</span>
                          <el-tag v-if="addr.isDefault" type="primary" size="small">默认</el-tag>
                        </div>
                        <p class="address-detail">{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detail }}</p>
                      </div>
                      <div class="address-actions">
                        <el-button v-if="!addr.isDefault" @click="setDefaultAddress(addr.id)">
                          设为默认
                        </el-button>
                        <el-button @click="editAddress(addr)">
                          <el-icon><Edit /></el-icon>
                          编辑
                        </el-button>
                        <el-button type="danger" @click="handleDeleteAddress(addr.id)">
                          <el-icon><Delete /></el-icon>
                          删除
                        </el-button>
                      </div>
                    </div>
                  </template>
                  <el-empty v-else description="暂无收货地址" />
                </div>
              </template>

              <template v-else-if="activeMenu === 'coupons'">
                <h3 class="section-title">
                  <el-icon><Discount /></el-icon>
                  我的优惠券
                </h3>
                <el-tabs v-model="couponTab" @tab-change="loadCoupons" class="coupon-tabs">
                  <el-tab-pane label="可用优惠券" name="available" />
                  <el-tab-pane label="已使用" name="used" />
                  <el-tab-pane label="已过期" name="expired" />
                </el-tabs>
                <div v-loading="couponLoading" class="coupon-list">
                  <template v-if="couponList.length > 0">
                    <el-row :gutter="20">
                      <el-col :span="12" v-for="coupon in couponList" :key="coupon.id">
                        <div class="coupon-item" :class="{ disabled: couponTab !== 'available' }">
                          <div class="coupon-left">
                            <span class="coupon-symbol">¥</span>
                            <span class="coupon-amount">{{ coupon.discountAmount }}</span>
                            <span class="coupon-condition">满{{ coupon.minAmount }}可用</span>
                          </div>
                          <div class="coupon-right">
                            <h4 class="coupon-name">{{ coupon.name }}</h4>
                            <p class="coupon-time">有效期：{{ formatDate(coupon.startTime) }} - {{ formatDate(coupon.endTime) }}</p>
                            <el-button 
                              v-if="couponTab === 'available'" 
                              type="primary" 
                              size="small"
                              @click="useCoupon(coupon)"
                            >
                              立即使用
                            </el-button>
                            <el-tag v-else :type="couponTab === 'used' ? 'success' : 'info'" size="small">
                              {{ couponTab === 'used' ? '已使用' : '已过期' }}
                            </el-tag>
                          </div>
                        </div>
                      </el-col>
                    </el-row>
                  </template>
                  <el-empty v-else :description="`暂无${couponTab === 'available' ? '可用' : couponTab === 'used' ? '已使用' : '已过期'}优惠券`" />
                </div>
              </template>

              <template v-else-if="activeMenu === 'reviews'">
                <h3 class="section-title">
                  <el-icon><Edit /></el-icon>
                  评价管理
                </h3>
                <div v-loading="reviewLoading" class="review-list">
                  <template v-if="reviewList.length > 0">
                    <div v-for="review in reviewList" :key="review.id" class="review-card">
                      <div class="review-header">
                        <img :src="review.productImage" :alt="review.productName" class="review-product-image" />
                        <div class="review-product-info">
                          <p class="review-product-name">{{ review.productName }}</p>
                          <el-rate v-model="review.rating" disabled :max="5" />
                        </div>
                        <span class="review-time">{{ formatDate(review.createTime) }}</span>
                      </div>
                      <div class="review-content">
                        <p>{{ review.content }}</p>
                      </div>
                      <div class="review-actions">
                        <el-button type="primary" text @click="editReview(review)">
                          <el-icon><Edit /></el-icon>
                          编辑
                        </el-button>
                        <el-button type="danger" text @click="handleDeleteReview(review.id)">
                          <el-icon><Delete /></el-icon>
                          删除
                        </el-button>
                      </div>
                    </div>
                    <div class="pagination">
                      <el-pagination
                        v-model:current-page="reviewPage"
                        v-model:page-size="reviewPageSize"
                        :total="reviewTotal"
                        layout="prev, pager, next"
                        @current-change="loadReviews"
                      />
                    </div>
                  </template>
                  <el-empty v-else description="暂无评价">
                    <el-button type="primary" @click="$router.push('/order?status=completed')">去评价</el-button>
                  </el-empty>
                </div>
              </template>

              <template v-else-if="activeMenu === 'aftersale'">
                <h3 class="section-title">
                  <el-icon><Service /></el-icon>
                  售后管理
                </h3>
                <div v-loading="aftersaleLoading" class="aftersale-list">
                  <template v-if="aftersaleList.length > 0">
                    <div v-for="item in aftersaleList" :key="item.goodsId" class="aftersale-card">
                      <div class="aftersale-header">
                        <div class="aftersale-info">
                          <span class="aftersale-no">售后单号：{{ item.aftersaleNo }}</span>
                          <el-tag :type="getAftersaleStatusType(item.status)" effect="dark">
                            {{ getAftersaleStatusText(item.status) }}
                          </el-tag>
                        </div>
                        <span class="aftersale-time">{{ formatDate(item.createTime) }}</span>
                      </div>
                      <div class="aftersale-content">
                        <img :src="item.productImage || defaultProductImage" :alt="item.productName" class="aftersale-image" @error="e => e.target.src = defaultProductImage" />
                        <div class="aftersale-detail">
                          <p class="aftersale-product">{{ item.productName }}</p>
                          <p class="aftersale-type">类型：{{ getAftersaleTypeText(item.type) }}</p>
                          <p class="aftersale-reason">原因：{{ item.reason }}</p>
                          <p class="aftersale-amount">退款金额：¥{{ item.refundAmount }}</p>
                        </div>
                      </div>
                      <div class="aftersale-actions" v-if="item.status === 'pending'">
                        <el-button type="danger" @click="cancelAftersale(item.goodsId)">取消申请</el-button>
                      </div>
                    </div>
                    <div class="pagination">
                      <el-pagination
                        v-model:current-page="aftersalePage"
                        v-model:page-size="aftersalePageSize"
                        :total="aftersaleTotal"
                        layout="prev, pager, next"
                        @current-change="loadAftersales"
                      />
                    </div>
                  </template>
                  <el-empty v-else description="暂无售后记录" />
                </div>
              </template>

              <template v-else-if="activeMenu === 'ai-assistant'">
                <h3 class="section-title">
                  <el-icon><ChatDotRound /></el-icon>
                  AI智能助手
                </h3>
                <div class="ai-assistant-entry">
                  <div class="ai-intro">
                    <el-icon :size="64" color="#409EFF"><ChatDotRound /></el-icon>
                    <h3>AI智能助手</h3>
                    <p>您的专属购物顾问，帮您推荐商品、解答疑问、处理售后问题</p>
                  </div>
                  <el-button type="primary" size="large" @click="$router.push('/ai')">
                    开始对话
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
              </template>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>

    <el-dialog v-model="showAddressDialog" :title="editingAddress ? '编辑地址' : '新增地址'" width="500px">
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
        <el-button @click="showAddressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReviewDialog" title="编辑评价" width="500px">
      <el-form :model="reviewForm" ref="reviewFormRef" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :max="5" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input 
            v-model="reviewForm.content" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入评价内容"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="saveReview">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showOrderDetailDialog" title="订单详情" width="700px" :close-on-click-modal="false">
      <div v-if="orderDetail" class="order-detail-content">
        <div class="detail-section">
          <h4 class="detail-title">订单信息</h4>
          <div class="detail-info">
            <div class="info-row">
              <span class="info-label">订单编号：</span>
              <span class="info-value">{{ orderDetail.orderNo }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">下单时间：</span>
              <span class="info-value">{{ formatDate(orderDetail.createTime) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">订单状态：</span>
              <el-tag :type="getOrderStatusType(orderDetail.orderStatus)" effect="dark">{{ getOrderStatusText(orderDetail.orderStatus) }}</el-tag>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="detail-title">收货信息</h4>
          <div class="detail-info">
            <div class="info-row">
              <span class="info-label">收货人：</span>
              <span class="info-value">{{ orderDetail.receiverName }} {{ orderDetail.receiverPhone }}</span>
            </div>
            <div class="info-row full">
              <span class="info-label">收货地址：</span>
              <span class="info-value">{{ orderDetail.receiverAddress }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="detail-title">商品信息</h4>
          <div class="detail-goods">
            <div v-for="item in orderDetail.orderItems" :key="item.id" class="detail-goods-item">
              <img :src="item.goodsImage || defaultProductImage" :alt="item.goodsName" class="goods-img" @error="e => e.target.src = defaultProductImage" />
              <div class="goods-detail">
                <p class="goods-name">{{ item.goodsName }}</p>
                <p class="goods-spec" v-if="item.skuName">{{ item.skuName }}</p>
                <div class="goods-price-row">
                  <span class="goods-price">¥{{ item.goodsPrice }}</span>
                  <span class="goods-quantity">x{{ item.goodsQuantity }}</span>
                  <span class="goods-subtotal">¥{{ item.goodsAmount }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="detail-title">费用明细</h4>
          <div class="detail-info">
            <div class="info-row">
              <span class="info-label">商品总额：</span>
              <span class="info-value">¥{{ orderDetail.totalAmount }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">运费：</span>
              <span class="info-value">{{ orderDetail.freightAmount > 0 ? `¥${orderDetail.freightAmount}` : '免运费' }}</span>
            </div>
            <div class="info-row" v-if="orderDetail.discountAmount > 0">
              <span class="info-label">优惠：</span>
              <span class="info-value" style="color: #67c23a;">-¥{{ orderDetail.discountAmount }}</span>
            </div>
            <div class="info-row total">
              <span class="info-label">实付款：</span>
              <span class="info-value final-price">¥{{ orderDetail.payAmount }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="closeOrderDetail">关闭</el-button>
        <el-button v-if="orderDetail?.orderStatus === 0" type="danger" @click="handleOrderPay(orderDetail.id)">立即付款</el-button>
        <el-button v-if="orderDetail?.orderStatus === 0" @click="handleOrderCancel(orderDetail.id)">取消订单</el-button>
        <el-button v-if="orderDetail?.orderStatus === 2" type="success" @click="handleOrderConfirm(orderDetail.id)">确认收货</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showOrderReviewDialog" title="评价商品" width="600px">
      <div v-if="orderReviewOrder" class="order-review-form">
        <div v-for="item in orderReviewOrder.orderItems" :key="item.id" class="review-item">
          <div class="review-goods">
            <img :src="item.goodsImage || defaultProductImage" :alt="item.goodsName" class="review-img" @error="e => e.target.src = defaultProductImage" />
            <div class="review-info">
              <p class="review-name">{{ item.goodsName }}</p>
              <p class="review-spec" v-if="item.skuName">{{ item.skuName }}</p>
            </div>
          </div>
          <div class="review-rating">
            <span class="rating-label">评分：</span>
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
        <el-button @click="showOrderReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitOrderReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/modules/user'
import { updateUserInfo } from '../../api/user'
import { getFavoriteList, deleteFavorite } from '../../api/favorite'
import { getAddressList, addAddress, updateAddress, deleteAddress as deleteAddressApi, setDefaultAddress as setDefault } from '../../api/address'
import { getMyCoupons, useCoupon as useCouponApi } from '../../api/coupon'
import { getMyReviews, updateReview, deleteReview as deleteReviewApi, addReview } from '../../api/review'
import { getAfterSaleList, cancelAfterSale } from '../../api/aftersale'
import { getOrderList, getOrderDetail, payOrder, cancelOrder, confirmReceive } from '../../api/order'
import { formatDate } from '../../utils'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, List, Star, Location, Discount, Edit, Service, ChatDotRound,
  Clock, Money, Van, CircleCheck, Plus, Delete, ArrowRight, ArrowLeft,
  Shop, Warning
} from '@element-plus/icons-vue'

const router = useRouter()

const defaultProductImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image&image_size=square'
const userStore = useUserStore()

const loading = ref(false)
const activeMenu = ref('profile')

const profileForm = reactive({
  username: '',
  email: '',
  phone: '',
  gender: '',
  avatar: '',
  bio: ''
})

const orderStats = reactive({
  pending: 0,
  paid: 0,
  shipped: 0,
  completed: 0
})

const orderLoading = ref(false)
const orderList = ref([])
const orderActiveTab = ref('')
const orderPage = ref(1)
const orderPageSize = ref(10)
const orderTotal = ref(0)
const orderDetail = ref(null)
const showOrderDetailDialog = ref(false)
const showOrderReviewDialog = ref(false)
const orderReviewOrder = ref(null)

const statusMap = {
  0: { text: '待付款', type: 'warning', color: '#e6a23c' },
  1: { text: '待发货', type: 'primary', color: '#409eff' },
  2: { text: '待收货', type: 'info', color: '#909399' },
  3: { text: '已完成', type: 'success', color: '#67c23a' },
  4: { text: '已取消', type: 'danger', color: '#f56c6c' }
}

const getOrderStatusText = (status) => statusMap[status]?.text || status
const getOrderStatusType = (status) => statusMap[status]?.type || 'info'

const favoriteLoading = ref(false)
const favoriteList = ref([])
const favoritePage = ref(1)
const favoritePageSize = ref(9)
const favoriteTotal = ref(0)

const addressLoading = ref(false)
const addressList = ref([])
const showAddressDialog = ref(false)
const editingAddress = ref(null)
const addressFormRef = ref(null)
const addressForm = reactive({
  id: null,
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

const couponTab = ref('available')
const couponLoading = ref(false)
const couponList = ref([])

const reviewLoading = ref(false)
const reviewList = ref([])
const reviewPage = ref(1)
const reviewPageSize = ref(5)
const reviewTotal = ref(0)
const showReviewDialog = ref(false)
const reviewFormRef = ref(null)
const reviewForm = reactive({
  id: null,
  rating: 5,
  content: ''
})

const aftersaleLoading = ref(false)
const aftersaleList = ref([])
const aftersalePage = ref(1)
const aftersalePageSize = ref(5)
const aftersaleTotal = ref(0)

const handleMenuSelect = (key) => {
  activeMenu.value = key
  if (key === 'favorites') loadFavorites()
  if (key === 'address') loadAddresses()
  if (key === 'coupons') loadCoupons()
  if (key === 'reviews') loadReviews()
  if (key === 'aftersale') loadAftersales()
  if (key === 'orders') {
    loadOrderStats()
    loadOrders()
  }
}

const loadUserInfo = () => {
  if (userStore.userInfo) {
    profileForm.username = userStore.userInfo.username || ''
    profileForm.email = userStore.userInfo.email || ''
    profileForm.phone = userStore.userInfo.phone || ''
    profileForm.gender = userStore.userInfo.gender || ''
    profileForm.avatar = userStore.userInfo.avatar || ''
    profileForm.bio = userStore.userInfo.bio || ''
  }
}

const saveProfile = async () => {
  loading.value = true
  try {
    await updateUserInfo(profileForm)
    await userStore.getUserInfoAction()
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

const goToOrder = (status) => {
  orderActiveTab.value = status
  orderPage.value = 1
  loadOrders()
}

const loadOrderStats = async () => {
  try {
    const res = await getOrderList({ pageNum: 1, pageSize: 1000 })
    const orders = res.records || []
    orderStats.pending = orders.filter(o => o.orderStatus === 0).length
    orderStats.paid = orders.filter(o => o.orderStatus === 1).length
    orderStats.shipped = orders.filter(o => o.orderStatus === 2).length
    orderStats.completed = orders.filter(o => o.orderStatus === 3).length
  } catch (error) {
    console.error('加载订单统计失败:', error)
  }
}

const loadOrders = async () => {
  orderLoading.value = true
  try {
    const res = await getOrderList({
      pageNum: orderPage.value,
      pageSize: orderPageSize.value,
      orderStatus: orderActiveTab.value ? parseInt(orderActiveTab.value) : null
    })
    orderList.value = res.records || []
    orderTotal.value = res.total || 0
  } catch (error) {
    console.error('加载订单列表失败:', error)
  } finally {
    orderLoading.value = false
  }
}

const handleOrderTabChange = () => {
  orderPage.value = 1
  loadOrders()
}

const handleOrderPageChange = () => {
  loadOrders()
}

const handleOrderSizeChange = () => {
  orderPage.value = 1
  loadOrders()
}

const openOrderDetail = async (id) => {
  try {
    const res = await getOrderDetail(id)
    orderDetail.value = res.data
    showOrderDetailDialog.value = true
  } catch (error) {
    ElMessage.error('加载订单详情失败')
  }
}

const closeOrderDetail = () => {
  showOrderDetailDialog.value = false
  orderDetail.value = null
}

const handleOrderPay = async (id) => {
  try {
    await ElMessageBox.confirm('确定要支付该订单吗？', '提示', {
      confirmButtonText: '确定支付',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await payOrder(id)
    ElMessage.success('支付成功')
    loadOrders()
    loadOrderStats()
  } catch {}
}

const handleOrderCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelOrder(id)
    ElMessage.success('取消成功')
    loadOrders()
    loadOrderStats()
  } catch {}
}

const handleOrderConfirm = async (id) => {
  try {
    await ElMessageBox.confirm('确定已收到商品吗？', '提示', {
      confirmButtonText: '确定收货',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await confirmReceive(id)
    ElMessage.success('确认收货成功')
    loadOrders()
    loadOrderStats()
  } catch {}
}

const handleOrderReview = (order) => {
  orderReviewOrder.value = {
    ...order,
    items: order.goodsList.map(item => ({ ...item, rating: 5, reviewContent: '' }))
  }
  showOrderReviewDialog.value = true
}

const submitOrderReview = async () => {
  try {
    for (const item of orderReviewOrder.value.items) {
      await addReview({
        orderId: orderReviewOrder.value.id,
        productId: item.productId,
        rating: item.rating,
        content: item.reviewContent
      })
    }
    ElMessage.success('评价成功')
    showOrderReviewDialog.value = false
    loadOrders()
    loadOrderStats()
  } catch (error) {
    ElMessage.error('评价失败')
  }
}

const loadFavorites = async () => {
  favoriteLoading.value = true
  try {
    console.log('正在加载收藏列表...')
    console.log('当前菜单:', activeMenu.value)
    const res = await getFavoriteList({ pageNum: favoritePage.value, pageSize: favoritePageSize.value })
    console.log('收藏列表原始响应:', res)
    console.log('响应类型:', typeof res)
    console.log('是否有list字段:', 'list' in res)
    console.log('list内容:', res?.list)
    console.log('是否有total字段:', 'total' in res)
    console.log('total值:', res?.total)

    if (res && typeof res === 'object') {
      favoriteList.value = Array.isArray(res.list) ? res.list : []
      favoriteTotal.value = res.total || 0
    } else {
      console.error('响应格式错误:', res)
      favoriteList.value = []
      favoriteTotal.value = 0
    }

    console.log('最终收藏列表数据:', favoriteList.value)
    console.log('最终总数:', favoriteTotal.value)
    console.log('收藏列表长度:', favoriteList.value.length)
  } catch (error) {
    console.error('加载收藏失败:', error)
    favoriteList.value = []
    favoriteTotal.value = 0
  } finally {
    favoriteLoading.value = false
  }
}

const removeFavorite = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteFavorite(id)
    ElMessage.success('已取消收藏')
    loadFavorites()
  } catch {}
}

const loadAddresses = async () => {
  addressLoading.value = true
  try {
    const res = await getAddressList()
    addressList.value = res || []
  } catch (error) {
    console.error('加载地址失败:', error)
  } finally {
    addressLoading.value = false
  }
}

const editAddress = (addr) => {
  editingAddress.value = addr
  addressForm.id = addr.id
  addressForm.consignee = addr.consignee
  addressForm.phone = addr.phone
  addressForm.region = [addr.province, addr.city, addr.district]
  addressForm.detail = addr.detail
  addressForm.isDefault = addr.isDefault
  showAddressDialog.value = true
}

const saveAddress = async () => {
  if (!addressFormRef.value) return
  try {
    await addressFormRef.value.validate()
    const addrData = {
      consignee: addressForm.consignee,
      phone: addressForm.phone,
      province: addressForm.region[0],
      city: addressForm.region[1],
      district: addressForm.region[2],
      detail: addressForm.detail,
      isDefault: addressForm.isDefault
    }
    if (editingAddress.value) {
      await updateAddress(addressForm.id, addrData)
      ElMessage.success('修改成功')
    } else {
      await addAddress(addrData)
      ElMessage.success('添加成功')
    }
    showAddressDialog.value = false
    resetAddressForm()
    loadAddresses()
  } catch (error) {
    console.error('保存地址失败:', error)
  }
}

const resetAddressForm = () => {
  editingAddress.value = null
  addressForm.id = null
  addressForm.consignee = ''
  addressForm.phone = ''
  addressForm.region = []
  addressForm.detail = ''
  addressForm.isDefault = false
}

const setDefaultAddress = async (id) => {
  try {
    await setDefault(id)
    ElMessage.success('设置成功')
    loadAddresses()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

const handleDeleteAddress = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddressApi(id)
    ElMessage.success('删除成功')
    loadAddresses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除地址失败:', error)
    }
  }
}

const loadCoupons = async () => {
  couponLoading.value = true
  try {
    const res = await getMyCoupons()
    couponList.value = res.list || []
  } catch (error) {
    console.error('加载优惠券失败:', error)
  } finally {
    couponLoading.value = false
  }
}

const useCoupon = (coupon) => {
  ElMessage.info('请在下单时选择使用优惠券')
  router.push('/products')
}

const loadReviews = async () => {
  reviewLoading.value = true
  try {
    const res = await getMyReviews({ pageNum: reviewPage.value, pageSize: reviewPageSize.value })
    reviewList.value = res.list || []
    reviewTotal.value = res.total || 0
  } catch (error) {
    console.error('加载评价失败:', error)
  } finally {
    reviewLoading.value = false
  }
}

const editReview = (review) => {
  reviewForm.id = review.id
  reviewForm.rating = review.rating
  reviewForm.content = review.content
  showReviewDialog.value = true
}

const saveReview = async () => {
  try {
    await updateReview(reviewForm.id, {
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    ElMessage.success('修改成功')
    showReviewDialog.value = false
    loadReviews()
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

const handleDeleteReview = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteReviewApi(id)
    ElMessage.success('删除成功')
    loadReviews()
  } catch {}
}

const loadAftersales = async () => {
  aftersaleLoading.value = true
  try {
    const res = await getAfterSaleList({ pageNum: aftersalePage.value, pageSize: aftersalePageSize.value })
    aftersaleList.value = res.list || []
    aftersaleTotal.value = res.total || 0
  } catch (error) {
    console.error('加载售后失败:', error)
  } finally {
    aftersaleLoading.value = false
  }
}

const getAftersaleStatusType = (status) => {
  const types = {
    pending: 'warning',
    processing: 'primary',
    completed: 'success',
    rejected: 'danger',
    cancelled: 'info'
  }
  return types[status] || 'info'
}

const getAftersaleStatusText = (status) => {
  const texts = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    rejected: '已拒绝',
    cancelled: '已取消'
  }
  return texts[status] || status
}

const getAftersaleTypeText = (type) => {
  const texts = {
    refund: '仅退款',
    return: '退货退款',
    exchange: '换货'
  }
  return texts[type] || type
}

const cancelAftersale = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消售后申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelAfterSale(id)
    ElMessage.success('取消成功')
    loadAftersales()
  } catch {}
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.user-center {
  padding: 30px 0;
  min-height: calc(100vh - 400px);
}

.content-card {
  min-height: 600px;
}

.user-info-card {
  text-align: center;
}

.avatar-section {
  padding: 20px 0;
}

.username {
  margin: 15px 0 10px;
  font-size: 18px;
}

.user-menu {
  border-right: none;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  margin: 0 0 20px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.order-stats {
  display: flex;
  justify-content: space-around;
  padding: 30px 0;
  margin-bottom: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 20px;
  border-radius: 8px;
  transition: all 0.3s;
  position: relative;
}

.stat-item:hover {
  background: #fff;
  transform: translateY(-2px);
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-count {
  position: absolute;
  top: 10px;
  right: 20px;
  background: #f56c6c;
  color: #fff;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.favorite-list {
  min-height: 300px;
}

.favorite-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.favorite-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.favorite-image {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 4px;
}

.favorite-info {
  padding: 10px 0;
}

.favorite-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.favorite-price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.favorite-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.address-list {
  min-height: 300px;
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 15px;
  transition: all 0.3s;
}

.address-card:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.address-main {
  flex: 1;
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

.address-actions {
  display: flex;
  gap: 10px;
}

.coupon-tabs {
  margin-bottom: 20px;
}

.coupon-list {
  min-height: 300px;
}

.coupon-item {
  display: flex;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.coupon-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.coupon-item.disabled {
  opacity: 0.6;
}

.coupon-left {
  width: 140px;
  background: linear-gradient(135deg, #f56c6c 0%, #ff9090 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
}

.coupon-item.disabled .coupon-left {
  background: linear-gradient(135deg, #c0c4cc 0%, #dcdfe6 100%);
}

.coupon-left::after {
  content: '';
  position: absolute;
  right: -6px;
  top: 50%;
  transform: translateY(-50%);
  width: 12px;
  height: 12px;
  background: #fff;
  border-radius: 50%;
}

.coupon-symbol {
  font-size: 16px;
}

.coupon-amount {
  font-size: 36px;
  font-weight: bold;
  line-height: 1;
}

.coupon-condition {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 5px;
}

.coupon-right {
  flex: 1;
  background: #fff;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.coupon-name {
  font-size: 16px;
  color: #333;
  margin: 0 0 8px;
}

.coupon-time {
  font-size: 12px;
  color: #999;
  margin: 0 0 10px;
}

.review-list {
  min-height: 300px;
}

.review-card {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 15px;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.review-product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.review-product-info {
  flex: 1;
}

.review-product-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 5px;
}

.review-time {
  font-size: 12px;
  color: #999;
}

.review-content {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 15px;
}

.review-content p {
  margin: 0;
  color: #666;
  line-height: 1.6;
}

.review-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.aftersale-list {
  min-height: 300px;
}

.aftersale-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 15px;
  overflow: hidden;
}

.aftersale-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.aftersale-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.aftersale-no {
  font-size: 14px;
  color: #333;
}

.aftersale-time {
  font-size: 12px;
  color: #999;
}

.aftersale-content {
  display: flex;
  gap: 15px;
  padding: 20px;
}

.aftersale-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.aftersale-detail {
  flex: 1;
}

.aftersale-product {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px;
}

.aftersale-type,
.aftersale-reason,
.aftersale-amount {
  font-size: 13px;
  color: #666;
  margin: 0 0 5px;
}

.aftersale-amount {
  color: #f56c6c;
  font-weight: 500;
}

.aftersale-actions {
  padding: 15px 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
}

.ai-assistant-entry {
  text-align: center;
  padding: 60px 20px;
}

.ai-intro {
  margin-bottom: 30px;
}

.ai-intro h3 {
  font-size: 24px;
  color: #333;
  margin: 20px 0 10px;
}

.ai-intro p {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

.order-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 0 20px;
  margin-bottom: 20px;
}

.order-list {
  min-height: 300px;
}

.order-card {
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
}

.order-card:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.order-detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.detail-title {
  font-size: 16px;
  color: #333;
  margin: 0 0 15px;
  font-weight: 500;
}

.detail-info {
  font-size: 14px;
}

.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.info-row.full {
  flex-wrap: wrap;
}

.info-label {
  color: #999;
  min-width: 80px;
}

.info-value {
  color: #333;
  flex: 1;
}

.info-row.total {
  padding-top: 15px;
  margin-top: 15px;
  border-top: 1px dashed #ebeef5;
}

.final-price {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
}

.detail-goods {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.detail-goods-item {
  display: flex;
  gap: 15px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.goods-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.goods-detail {
  flex: 1;
  min-width: 0;
}

.goods-detail .goods-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-detail .goods-spec {
  font-size: 12px;
  color: #999;
  margin: 0 0 10px;
}

.goods-price-row {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 20px;
}

.goods-price-row .goods-price {
  color: #333;
  font-size: 14px;
}

.goods-price-row .goods-quantity {
  color: #999;
  font-size: 14px;
}

.goods-price-row .goods-subtotal {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 500;
}

.order-review-form {
  max-height: 500px;
  overflow-y: auto;
}

.order-review-form .review-item {
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
}

.order-review-form .review-item:last-child {
  border-bottom: none;
}

.order-review-form .review-goods {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.order-review-form .review-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  flex-shrink: 0;
}

.order-review-form .review-info {
  flex: 1;
  min-width: 0;
}

.order-review-form .review-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-review-form .review-spec {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.order-review-form .review-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.order-review-form .rating-label {
  font-size: 14px;
  color: #666;
}

@media (max-width: 768px) {
  .order-stats {
    flex-wrap: wrap;
  }
  
  .stat-item {
    width: 50%;
  }
  
  .address-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .coupon-item {
    flex-direction: column;
  }
  
  .coupon-left {
    width: 100%;
  }
  
  .coupon-left::after {
    right: 50%;
    top: auto;
    bottom: -6px;
    transform: translateX(50%);
  }
  
  .order-header,
  .order-footer {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .order-actions {
    flex-wrap: wrap;
  }
  
  .info-row {
    flex-wrap: wrap;
  }
  
  .detail-goods-item {
    flex-direction: column;
  }
  
  .goods-price-row {
    justify-content: flex-start;
  }
}
</style>
