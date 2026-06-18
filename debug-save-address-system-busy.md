# Debug Session: save-address-system-busy

## Status: [OPEN]

## Bug Description
保存收货地址时前端报错：`保存地址失败: Error: 系统繁忙，请稍后重试`
- 错误位置：`Order.vue:218`（实际为 line 651 的 `saveAddress` 函数）
- 错误来源：后端 `GlobalExceptionHandler.handleException(Exception)` 通用异常兜底处理

## Call Chain
```
Frontend Order.vue::saveAddress()
  → addAddress({name, phone, province, city, district, detail, isDefault})
    → POST /api/address/add
      → AddressController.addAddress(@Validated @RequestBody AddressDTO)
        → AddressServiceImpl.addAddress()
          → BeanUtils.copyProperties(DTO → Entity)
          → this.save(address)  ← 异常可能发生点
```

## Hypotheses

### H1: 数据库表 `user_address` 不存在或字段缺失
**可能性：高** — MyBatis-Plus 的 `save()` 操作如果表不存在或列不匹配，会抛出 SQL 异常，被通用异常处理器捕获返回"系统繁忙"。

### H2: `region` 级联选择器数据不完整导致空值传入
**可能性：中** — 前端 `addressForm.region[0/1/2]` 如果用户未完整选择三级地区，会传入 `undefined`。但 DTO 有 `@NotBlank` 校验，应被参数校验拦截而非进入通用异常。

### H3: BeanUtils.copyProperties 类型转换异常
**可能性：低** — DTO 和 Entity 字段类型基本一致（String / Integer），不太可能出现转换问题。

### H4: 数据库连接问题或事务回滚异常
**可能性：中** — 配置了 Redis/RabbitMQ 但 autoconfigure 中排除了 Redis，连接失败可能导致启动时已存在问题。

## Evidence Collection
- [ ] 检查数据库表 `user_address` 是否存在及结构是否正确
- [ ] 检查后端日志中的具体异常堆栈
- [ ] 插桩收集运行时请求数据

## Timeline
| Time | Action | Status |
|------|--------|--------|
| - | 初始化调试会话 | Done |
| - | 静态代码分析 | Done |
| - | 收集运行时证据 | Pending |
| - | 定位根因 & 修复 | Pending |
| - | 清理 | Pending |
