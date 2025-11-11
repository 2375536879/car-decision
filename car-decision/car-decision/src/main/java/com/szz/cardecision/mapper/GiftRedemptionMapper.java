package com.szz.cardecision.mapper;

import com.szz.cardecision.entity.GiftRedemption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GiftRedemptionMapper {
    int insert(GiftRedemption redemption);
    List<GiftRedemption> findByUserId(@Param("userId") Long userId);
}