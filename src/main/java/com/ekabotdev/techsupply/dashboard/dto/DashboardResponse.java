package com.ekabotdev.techsupply.dashboard.dto;

import java.util.List;

public record DashboardResponse(
        long totalProducts,
        long totalCategories,
        long totalInventoryUnits,
        long lowStockProducts,
        long outOfStockProducts,
        List<RecentStockMovement> recentStockMovements
) {
}
