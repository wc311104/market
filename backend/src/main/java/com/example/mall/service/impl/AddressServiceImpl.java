package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.BizException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.AddressDTO;
import com.example.mall.entity.User;
import com.example.mall.entity.UserAddress;
import com.example.mall.mapper.UserAddressMapper;
import com.example.mall.service.AddressService;
import com.example.mall.vo.AddressVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements AddressService {

    @Override
    public List<AddressVO> getAddressList() {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        // #region debug-point addr-list-1
        log.info("[DEBUG-ADDR-LIST] 查询地址列表, userId={}", user.getId());
        // #endregion

        List<UserAddress> addressList = this.list(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, user.getId())
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));

        // #region debug-point addr-list-2
        log.info("[DEBUG-ADDR-LIST] 查询结果数量: {}", addressList.size());
        for (UserAddress addr : addressList) {
            log.info("[DEBUG-ADDR-LIST] 地址记录: id={}, name={}, phone={}, province={}, deleted={}",
                addr.getId(), addr.getName(), addr.getPhone(), addr.getProvince(), addr.getDeleted());
        }
        // #endregion

        List<AddressVO> voList = new ArrayList<>();
        for (UserAddress address : addressList) {
            AddressVO vo = new AddressVO();
            BeanUtils.copyProperties(address, vo);
            vo.setConsignee(address.getName());
            vo.setFullAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
            voList.add(vo);
        }

        // #region debug-point addr-list-3
        log.info("[DEBUG-ADDR-LIST] 返回VO数量: {}", voList.size());
        // #endregion
        return voList;
    }

    @Override
    public AddressVO getAddressDetail(Long id) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        UserAddress address = this.getById(id);
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BizException("地址不存在");
        }

        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        vo.setConsignee(address.getName());
        vo.setFullAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(AddressDTO addressDTO) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        if (addressDTO.getIsDefault() == 1) {
            this.update(new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, user.getId())
                    .eq(UserAddress::getIsDefault, 1)
                    .set(UserAddress::getIsDefault, 0));
        }

        // #region debug-point addr-save-1
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(addressDTO, address);
        address.setUserId(user.getId());
        log.info("[DEBUG-ADDR] 准备保存地址, userId={}, data={}", user.getId(), address);
        try {
            this.save(address);
            log.info("[DEBUG-ADDR] 地址保存成功, id={}", address.getId());
        } catch (Exception e) {
            log.error("[DEBUG-ADDR] 地址保存失败! entity={}, 异常详情: ", address, e);
            throw e;
        }
        // #endregion
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(AddressDTO addressDTO) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        UserAddress address = this.getById(addressDTO.getId());
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BizException("地址不存在");
        }

        if (addressDTO.getIsDefault() == 1 && address.getIsDefault() != 1) {
            this.update(new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, user.getId())
                    .eq(UserAddress::getIsDefault, 1)
                    .set(UserAddress::getIsDefault, 0));
        }

        BeanUtils.copyProperties(addressDTO, address);
        this.updateById(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long id) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        UserAddress address = this.getById(id);
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BizException("地址不存在");
        }

        this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long id) {
        User user = getCurrentUser();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }

        UserAddress address = this.getById(id);
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BizException("地址不存在");
        }

        this.update(new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, user.getId())
                .eq(UserAddress::getIsDefault, 1)
                .set(UserAddress::getIsDefault, 0));

        this.update(new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getId, id)
                .set(UserAddress::getIsDefault, 1));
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
        return user;
    }
}
