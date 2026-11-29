package com.ekabotdev.techsupply.dashboard.service;

import com.ekabotdev.techsupply.dashboard.dto.DashboardResponse;
import com.ekabotdev.techsupply.dashboard.dto.RecentStockMovement;
import com.ekabotdev.techsupply.dashboard.repository.DashboardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;

public DashboardResponse getOverview() {

    long totalCategories = dashboardRepository.countActiveCategories();
    long totalProducts =  dashboardRepository.countActiveProducts();
    long totalInventoryUnits = dashboardRepository.getTotalInventoryUnits();
    long lowStockProducts = dashboardRepository.countLowStockProducts();
    long outOfStockProducts = dashboardRepository.countOutOfStockProducts();
    List<RecentStockMovement>  recentStockMovements= dashboardRepository.getRecentStockMovements();

    return new DashboardResponse(
          totalProducts,
            totalCategories,
            totalInventoryUnits,
            lowStockProducts,
            outOfStockProducts,
            recentStockMovements

    );
   }
}
