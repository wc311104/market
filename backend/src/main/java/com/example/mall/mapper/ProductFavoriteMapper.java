package com.example.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mall.entity.ProductFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductFavoriteMapper extends BaseMapper<ProductFavorite> {

    /**
     * 恢复已删除的收藏记录（绕过 @TableLogic）
     */
    @Update("UPDATE product_favorite SET deleted = 0, product_name = #{productName}, product_image = #{productImage} WHERE user_id = #{userId} AND product_id = #{productId} AND deleted = 1")
    int restoreDeleted(@Param("userId") Long userId, @Param("productId") Long productId, @Param("productName") String productName, @Param("productImage") String productImage);
}
