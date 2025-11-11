package com.szz.cardecision.mapper;

import com.szz.cardecision.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FeedbackMapper {
    int insert(Feedback feedback);
    List<Feedback> findByConsultationId(@Param("consultationId") Long consultationId);
}