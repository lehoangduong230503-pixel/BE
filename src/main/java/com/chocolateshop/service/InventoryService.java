package com.chocolateshop.service;

import java.util.List;

import com.chocolateshop.dto.request.InventoryBatchRequest;
import com.chocolateshop.dto.response.InventoryBatchResponse;

public interface InventoryService {
    InventoryBatchResponse createBatch(InventoryBatchRequest request);
    List<InventoryBatchResponse> getBatchesByProduct(Integer productId);
    List<InventoryBatchResponse> getExpiringSoonBatches();
    List<InventoryBatchResponse> getAllBatches();
    void discardBatch(Integer batchId);
}
