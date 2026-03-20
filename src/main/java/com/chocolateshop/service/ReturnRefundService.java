package com.chocolateshop.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.ReturnRefundRequest;
import com.chocolateshop.dto.response.ReturnRefundResponse;

public interface ReturnRefundService {
    ReturnRefundResponse createReturnRequest(ReturnRefundRequest request);
    ReturnRefundResponse getByOrderCode(String orderCode);
    List<ReturnRefundResponse> getAllReturnRequests();
    ReturnRefundResponse uploadRefundProof(Integer refundId, MultipartFile file);
    ReturnRefundResponse markRefundCompleted(Integer refundId);
    ReturnRefundResponse markRefundProcessing(Integer refundId);
}
