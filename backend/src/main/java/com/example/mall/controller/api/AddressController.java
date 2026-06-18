package com.example.mall.controller.api;

import com.example.mall.common.Result;
import com.example.mall.dto.AddressDTO;
import com.example.mall.service.AddressService;
import com.example.mall.vo.AddressVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "前台-地址接口")
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @ApiOperation("地址列表")
    @GetMapping("/list")
    public Result<List<AddressVO>> getAddressList() {
        List<AddressVO> list = addressService.getAddressList();
        return Result.success(list);
    }

    @ApiOperation("地址详情")
    @GetMapping("/detail/{id}")
    public Result<AddressVO> getAddressDetail(@ApiParam(value = "地址ID", required = true) @PathVariable Long id) {
        AddressVO addressVO = addressService.getAddressDetail(id);
        return Result.success(addressVO);
    }

    @ApiOperation("新增地址")
    @PostMapping("/add")
    public Result<Void> addAddress(@Validated @RequestBody AddressDTO addressDTO) {
        addressService.addAddress(addressDTO);
        return Result.success();
    }

    @ApiOperation("修改地址")
    @PutMapping("/update")
    public Result<Void> updateAddress(@Validated @RequestBody AddressDTO addressDTO) {
        addressService.updateAddress(addressDTO);
        return Result.success();
    }

    @ApiOperation("删除地址")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteAddress(@ApiParam(value = "地址ID", required = true) @PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.success();
    }

    @ApiOperation("设置默认地址")
    @PostMapping("/default/{id}")
    public Result<Void> setDefaultAddress(@ApiParam(value = "地址ID", required = true) @PathVariable Long id) {
        addressService.setDefaultAddress(id);
        return Result.success();
    }
}
