package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.DashboardExtendedResponse;
import com.diplom.diplom.entity.User;

public interface DashboardService {

    DashboardExtendedResponse getDashboardData(User user);
}