package com.example.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.config.RabbitMQConfig;
import com.example.mall.dto.AftersaleDTO;
import com.example.mall.dto.OrderCreateDTO;
import com.example.mall.dto.OrderQueryDTO;
import com.example.mall.entity.*;
import com.example.mall.mapper.*;
import com.example.mall.service.*;
import com.example.mall.vo.OrderListVO;
import com.example.mall.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderAftersaleMapper orderAftersaleMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(OrderCreateDTO orderCreateDTO) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        UserAddress address = userAddressMapper.selectById(orderCreateDTO.getAddressId());
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BizException("收货地址不存在");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal freightAmount = orderCreateDTO.getFreightAmount() != null ? orderCreateDTO.getFreightAmount() : BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderCreateDTO.OrderItemDTO itemDTO : orderCreateDTO.getGoodsList()) {
            Goods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BizException(ResultCode.GOODS_NOT_EXIST);
            }
            if (goods.getStock() < itemDTO.getQuantity()) {
                throw new BizException(ResultCode.GOODS_STOCK_NOT_ENOUGH);
            }

            int update = goodsMapper.update(null, new LambdaUpdateWrapper<Goods>()
                    .eq(Goods::getId, goods.getId())
                    .gt(Goods::getStock, 0)
                    .setSql("stock = stock - " + itemDTO.getQuantity())
                    .setSql("sales = sales + " + itemDTO.getQuantity()));
            if (update == 0) {
                throw new BizException(ResultCode.GOODS_STOCK_NOT_ENOUGH);
            }

            BigDecimal itemAmount = goods.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);

            OrderItem orderItem = new OrderItem();
            orderItem.setGoodsId(goods.getId());
            orderItem.setGoodsName(goods.getName());
            orderItem.setGoodsImage(goods.getImage());
            orderItem.setGoodsPrice(goods.getPrice());
            orderItem.setGoodsQuantity(itemDTO.getQuantity());
            orderItem.setGoodsAmount(itemAmount);
            orderItem.setSkuId(itemDTO.getSkuId());
            orderItems.add(orderItem);
        }

        if (orderCreateDTO.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(orderCreateDTO.getCouponId());
            if (userCoupon == null || !userCoupon.getUserId().equals(user.getId()) || userCoupon.getStatus() != 0) {
                throw new BizException("优惠券不可用");
            }
            Coupon coupon = new Coupon();
            coupon.setId(userCoupon.getCouponId());
            coupon = new Coupon();
        }

        String orderNo = IdUtil.getSnowflakeNextIdStr();
        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(user.getId());
        order.setUsername(user.getUsername());
        order.setTotalAmount(totalAmount);
        order.setFreightAmount(freightAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(totalAmount.add(freightAmount).subtract(discountAmount));
        order.setPayType(orderCreateDTO.getPayType());
        order.setOrderStatus(0);
        order.setReceiverName(address.getName());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        order.setRemark(orderCreateDTO.getRemark());
        order.setCouponId(orderCreateDTO.getCouponId());
        this.save(order);

        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItemMapper.insert(orderItem);
        }

        Optional.ofNullable(rabbitTemplate).ifPresent(template -> {
            try {
                template.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_DELAY_ROUTING_KEY, order.getId());
                log.info("订单超时取消消息已发送，订单ID: {}", order.getId());
            } catch (Exception e) {
                log.warn("RabbitMQ不可用，跳过发送订单超时消息，订单ID: {}", order.getId());
            }
        });

        return orderNo;
    }

    @Override
    public Page<OrderListVO> getOrderList(OrderQueryDTO orderQueryDTO) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Page<Orders> page = new Page<>(orderQueryDTO.getPageNum(), orderQueryDTO.getPageSize());
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, user.getId());
        if (orderQueryDTO.getOrderStatus() != null) {
            wrapper.eq(Orders::getOrderStatus, orderQueryDTO.getOrderStatus());
        }
        if (orderQueryDTO.getOrderNo() != null) {
            wrapper.like(Orders::getOrderNo, orderQueryDTO.getOrderNo());
        }
        wrapper.orderByDesc(Orders::getCreateTime);
        this.page(page, wrapper);

        List<Long> orderIds = page.getRecords().stream().map(Orders::getId).collect(Collectors.toList());
        Map<Long, List<OrderItem>> orderItemMap = new HashMap<>();
        Map<Long, String> goodsImageMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<OrderItem> allItems = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                            .in(OrderItem::getOrderId, orderIds));
            orderItemMap = allItems.stream().collect(Collectors.groupingBy(OrderItem::getOrderId));

            // 收集所有商品ID，从商品表获取图片
            Set<Long> goodsIds = allItems.stream().map(OrderItem::getGoodsId)
                    .filter(id -> id != null).collect(Collectors.toSet());
            if (!goodsIds.isEmpty()) {
                List<Goods> goodsList = goodsMapper.selectBatchIds(goodsIds);
                for (Goods g : goodsList) {
                    String img = g.getImage();
                    // 主图为空则尝试取images字段的第1张
                    if ((img == null || img.isEmpty()) && g.getImages() != null && !g.getImages().isEmpty()) {
                        String[] imgs = g.getImages().split(",");
                        if (imgs.length > 0 && !imgs[0].isEmpty()) {
                            img = imgs[0].trim();
                        }
                    }
                    if (img != null && !img.isEmpty()) {
                        goodsImageMap.put(g.getId(), img);
                    }
                }
            }
        }

        Page<OrderListVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<OrderListVO> voList = new ArrayList<>();
        for (Orders order : page.getRecords()) {
            OrderListVO vo = new OrderListVO();
            BeanUtils.copyProperties(order, vo);
            vo.setOrderStatusDesc(getOrderStatusDesc(order.getOrderStatus()));

            List<OrderItem> items = orderItemMap.getOrDefault(order.getId(), new ArrayList<>());
            vo.setGoodsCount(items.stream().mapToInt(OrderItem::getGoodsQuantity).sum());

            // 按商品ID合并，同商品数量累加
            Map<Long, OrderListVO.OrderGoodsVO> mergedMap = new LinkedHashMap<>();
            for (OrderItem item : items) {
                Long gid = item.getGoodsId();
                OrderListVO.OrderGoodsVO existing = mergedMap.get(gid);
                if (existing != null) {
                    existing.setGoodsQuantity(existing.getGoodsQuantity() + item.getGoodsQuantity());
                } else {
                    OrderListVO.OrderGoodsVO goodsVO = new OrderListVO.OrderGoodsVO();
                    goodsVO.setGoodsId(gid);
                    goodsVO.setGoodsName(item.getGoodsName());
                    String image = item.getGoodsImage();
                    if (image == null || image.isEmpty()) {
                        image = goodsImageMap.get(gid);
                    }
                    goodsVO.setGoodsImage(image);
                    goodsVO.setGoodsPrice(item.getGoodsPrice());
                    goodsVO.setGoodsQuantity(item.getGoodsQuantity());
                    mergedMap.put(gid, goodsVO);
                }
            }
            vo.setGoodsList(new ArrayList<>(mergedMap.values()));
            voList.add(vo);
        }
        result.setRecords(voList);
        return result;
    }

    @Override
    public OrderVO getOrderDetail(Long orderId) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Orders order = this.getById(orderId);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }

        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setOrderStatusDesc(getOrderStatusDesc(order.getOrderStatus()));
        vo.setPayTypeDesc(getPayTypeDesc(order.getPayType()));

        List<OrderItem> orderItems = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));

        // 从商品表获取图片，用于补全订单项中缺失的图片
        Set<Long> goodsIds = orderItems.stream().map(OrderItem::getGoodsId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Map<Long, String> goodsImageMap = new HashMap<>();
        if (!goodsIds.isEmpty()) {
            List<Goods> goodsList = goodsMapper.selectBatchIds(goodsIds);
            for (Goods g : goodsList) {
                String img = g.getImage();
                if ((img == null || img.isEmpty()) && g.getImages() != null && !g.getImages().isEmpty()) {
                    String[] imgs = g.getImages().split(",");
                    if (imgs.length > 0 && !imgs[0].isEmpty()) {
                        img = imgs[0].trim();
                    }
                }
                if (img != null && !img.isEmpty()) {
                    goodsImageMap.put(g.getId(), img);
                }
            }
        }

        List<OrderVO.OrderItemVO> itemVOList = new ArrayList<>();
        for (OrderItem item : orderItems) {
            OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            if (itemVO.getGoodsImage() == null || itemVO.getGoodsImage().isEmpty()) {
                itemVO.setGoodsImage(goodsImageMap.get(item.getGoodsId()));
            }
            itemVOList.add(itemVO);
        }
        vo.setOrderItems(itemVOList);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String cancelReason) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Orders order = this.getById(orderId);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }

        if (order.getOrderStatus() != 0) {
            throw new BizException(ResultCode.ORDER_CANNOT_CANCEL);
        }

        order.setOrderStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelReason);
        this.updateById(order);

        restoreStock(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void timeoutCancel(Long orderId) {
        Orders order = this.getById(orderId);
        if (order == null || order.getOrderStatus() != 0) {
            return;
        }

        order.setOrderStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason("订单超时未支付，自动取消");
        this.updateById(order);

        restoreStock(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String paySuccess(Long orderId) {
        Orders order = this.getById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }
        if (order.getOrderStatus() != 0) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setOrderStatus(1);
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);

        if (order.getCouponId() != null) {
            userCouponMapper.update(null, new LambdaUpdateWrapper<UserCoupon>()
                    .eq(UserCoupon::getId, order.getCouponId())
                    .set(UserCoupon::getStatus, 1)
                    .set(UserCoupon::getUsedTime, LocalDateTime.now())
                    .set(UserCoupon::getOrderId, order.getId()));
        }

        return "支付成功（支付宝沙箱模拟）";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long orderId) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Orders order = this.getById(orderId);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }
        if (order.getOrderStatus() != 2) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setOrderStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyAftersale(AftersaleDTO aftersaleDTO) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        Orders order = this.getById(aftersaleDTO.getOrderId());
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }
        if (order.getOrderStatus() != 3) {
            throw new BizException("订单状态不支持售后申请");
        }

        OrderItem orderItem = orderItemMapper.selectById(aftersaleDTO.getOrderItemId());
        if (orderItem == null || !orderItem.getOrderId().equals(order.getId())) {
            throw new BizException("订单项不存在");
        }

        long count = orderAftersaleMapper.selectCount(new LambdaQueryWrapper<OrderAftersale>()
                .eq(OrderAftersale::getOrderItemId, aftersaleDTO.getOrderItemId())
                .ne(OrderAftersale::getAftersaleStatus, 4));
        if (count > 0) {
            throw new BizException("该商品已申请售后，请勿重复申请");
        }

        String aftersaleNo = "AS" + IdUtil.getSnowflakeNextIdStr();
        OrderAftersale aftersale = new OrderAftersale();
        aftersale.setAftersaleNo(aftersaleNo);
        aftersale.setOrderId(order.getId());
        aftersale.setOrderNo(order.getOrderNo());
        aftersale.setUserId(user.getId());
        aftersale.setOrderItemId(orderItem.getId());
        aftersale.setGoodsId(orderItem.getGoodsId());
        aftersale.setGoodsName(orderItem.getGoodsName());
        aftersale.setGoodsImage(orderItem.getGoodsImage());
        aftersale.setAftersaleType(aftersaleDTO.getAftersaleType());
        aftersale.setAftersaleReason(aftersaleDTO.getAftersaleReason());
        aftersale.setAftersaleDescription(aftersaleDTO.getAftersaleDescription());
        if (aftersaleDTO.getAftersaleImages() != null && !aftersaleDTO.getAftersaleImages().isEmpty()) {
            aftersale.setAftersaleImages(String.join(",", aftersaleDTO.getAftersaleImages()));
        }
        aftersale.setRefundAmount(aftersaleDTO.getRefundAmount());
        aftersale.setAftersaleStatus(0);
        orderAftersaleMapper.insert(aftersale);

        order.setOrderStatus(5);
        this.updateById(order);

        return aftersale.getId();
    }

    @Override
    public Page<OrderListVO> getAdminOrderList(OrderQueryDTO orderQueryDTO) {
        Page<Orders> page = new Page<>(orderQueryDTO.getPageNum(), orderQueryDTO.getPageSize());
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        if (orderQueryDTO.getOrderStatus() != null) {
            wrapper.eq(Orders::getOrderStatus, orderQueryDTO.getOrderStatus());
        }
        if (orderQueryDTO.getOrderNo() != null) {
            wrapper.like(Orders::getOrderNo, orderQueryDTO.getOrderNo());
        }
        if (orderQueryDTO.getReceiverName() != null) {
            wrapper.like(Orders::getReceiverName, orderQueryDTO.getReceiverName());
        }
        if (orderQueryDTO.getReceiverPhone() != null) {
            wrapper.like(Orders::getReceiverPhone, orderQueryDTO.getReceiverPhone());
        }
        wrapper.orderByDesc(Orders::getCreateTime);
        this.page(page, wrapper);

        List<Long> orderIds = page.getRecords().stream().map(Orders::getId).collect(Collectors.toList());
        Map<Long, List<OrderItem>> orderItemMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            orderItemMap = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                            .in(OrderItem::getOrderId, orderIds))
                    .stream().collect(Collectors.groupingBy(OrderItem::getOrderId));
        }

        Page<OrderListVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<OrderListVO> voList = new ArrayList<>();
        for (Orders order : page.getRecords()) {
            OrderListVO vo = new OrderListVO();
            BeanUtils.copyProperties(order, vo);
            vo.setOrderStatusDesc(getOrderStatusDesc(order.getOrderStatus()));

            List<OrderItem> items = orderItemMap.getOrDefault(order.getId(), new ArrayList<>());
            vo.setGoodsCount(items.stream().mapToInt(OrderItem::getGoodsQuantity).sum());

            List<OrderListVO.OrderGoodsVO> goodsVOList = new ArrayList<>();
            for (int i = 0; i < Math.min(2, items.size()); i++) {
                OrderItem item = items.get(i);
                OrderListVO.OrderGoodsVO goodsVO = new OrderListVO.OrderGoodsVO();
                BeanUtils.copyProperties(item, goodsVO);
                goodsVOList.add(goodsVO);
            }
            vo.setGoodsList(goodsVOList);
            voList.add(vo);
        }
        result.setRecords(voList);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(Long orderId, Integer orderStatus) {
        Orders order = this.getById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }

        if (orderStatus == 1 && order.getOrderStatus() == 0) {
            order.setOrderStatus(1);
            order.setPayTime(LocalDateTime.now());
        } else if (orderStatus == 2 && order.getOrderStatus() == 1) {
            order.setOrderStatus(2);
            order.setDeliveryTime(LocalDateTime.now());
        } else if (orderStatus == 3 && order.getOrderStatus() == 2) {
            order.setOrderStatus(3);
            order.setReceiveTime(LocalDateTime.now());
        } else if (orderStatus == 4 && (order.getOrderStatus() == 0 || order.getOrderStatus() == 1)) {
            order.setOrderStatus(4);
            order.setCancelTime(LocalDateTime.now());
            order.setCancelReason("后台取消订单");
            if (order.getOrderStatus() == 1) {
                restoreStock(orderId);
            }
        } else {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        this.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delivery(Long orderId, String logisticsCompany, String trackingNo) {
        Orders order = this.getById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_EXIST);
        }
        if (order.getOrderStatus() != 1) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setOrderStatus(2);
        order.setDeliveryTime(LocalDateTime.now());
        order.setLogisticsCompany(logisticsCompany);
        order.setLogisticsNo(trackingNo);
        order.setTrackingNo(trackingNo);
        this.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAftersale(Long aftersaleId, Integer status, String handleRemark) {
        OrderAftersale aftersale = orderAftersaleMapper.selectById(aftersaleId);
        if (aftersale == null) {
            throw new BizException("售后申请不存在");
        }
        if (aftersale.getAftersaleStatus() != 0) {
            throw new BizException("售后申请已处理");
        }

        aftersale.setAftersaleStatus(status);
        aftersale.setHandleRemark(handleRemark);
        aftersale.setHandleTime(LocalDateTime.now());
        if (status == 1) {
            aftersale.setRefundTime(LocalDateTime.now());
        }
        orderAftersaleMapper.updateById(aftersale);

        if (status == 1 || status == 2 || status == 3) {
            Orders order = this.getById(aftersale.getOrderId());
            if (order != null) {
                long count = orderAftersaleMapper.selectCount(new LambdaQueryWrapper<OrderAftersale>()
                        .eq(OrderAftersale::getOrderId, order.getId())
                        .eq(OrderAftersale::getAftersaleStatus, 0));
                if (count == 0) {
                    order.setOrderStatus(3);
                    this.updateById(order);
                }
            }
        }
    }

    private void restoreStock(Long orderId) {
        List<OrderItem> orderItems = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : orderItems) {
            goodsMapper.update(null, new LambdaUpdateWrapper<Goods>()
                    .eq(Goods::getId, item.getGoodsId())
                    .setSql("stock = stock + " + item.getGoodsQuantity())
                    .setSql("sales = sales - " + item.getGoodsQuantity()));
        }
    }

    private User getCurrentUser() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return null;
        }
        User user = new User();
        user.setId(userId);
        user.setUsername((String) request.getAttribute("username"));
        return user;
    }

    private String getOrderStatusDesc(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待支付";
            case 1: return "待发货";
            case 2: return "待收货";
            case 3: return "已完成";
            case 4: return "已取消";
            case 5: return "售后中";
            default: return "";
        }
    }

    private String getPayTypeDesc(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "支付宝";
            case 2: return "微信支付";
            case 3: return "余额支付";
            default: return "";
        }
    }
}
