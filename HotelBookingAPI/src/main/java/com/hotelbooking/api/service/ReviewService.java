package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.ReviewRequest;
import com.hotelbooking.api.dto.ReviewResponse;
import com.hotelbooking.api.security.AppUserPrincipal;
import java.util.List;

public interface ReviewService {
    List<ReviewResponse> list(Long hotelId);
    List<ReviewResponse> listByUser(Long userId);
    ReviewResponse create(AppUserPrincipal user, ReviewRequest request);
}
