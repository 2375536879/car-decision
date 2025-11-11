package com.szz.cardecision.service;

import com.szz.cardecision.entity.Consultation;
import com.szz.cardecision.entity.User;

public interface LLMProvider {
    String name();
    String generateAdvice(User user, Consultation consultation);
}