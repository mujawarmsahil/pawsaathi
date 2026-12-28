package in.pawsaathi.service;

import in.pawsaathi.model.CreateReviewRequest;
import in.pawsaathi.model.ReviewResponse;

import java.util.List;

public interface ReviewService {
    List<ReviewResponse> publicReviews(long caretakerId);

    List<ReviewResponse> allReviews();

    ReviewResponse create(long customerId, CreateReviewRequest request);
}
