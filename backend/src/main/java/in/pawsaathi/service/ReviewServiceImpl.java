package in.pawsaathi.service;

import in.pawsaathi.exception.ConflictException;
import in.pawsaathi.exception.NotFoundException;
import in.pawsaathi.model.CreateReviewRequest;
import in.pawsaathi.model.ReviewResponse;
import in.pawsaathi.entity.AuditLog;
import in.pawsaathi.entity.BookingStatus;
import in.pawsaathi.entity.Review;
import in.pawsaathi.repository.AuditLogRepository;
import in.pawsaathi.repository.BookingRepository;
import in.pawsaathi.repository.ReviewRepository;
import in.pawsaathi.repository.UserRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviews;
    private final BookingRepository bookings;
    private final UserRepository users;
    private final AuditLogRepository auditLogs;

    public ReviewServiceImpl(
            ReviewRepository reviews,
            BookingRepository bookings,
            UserRepository users,
            AuditLogRepository auditLogs) {
        this.reviews = reviews;
        this.bookings = bookings;
        this.users = users;
        this.auditLogs = auditLogs;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> publicReviews(long caretakerId) {
        return reviews.findByCaretakerIdOrderByCreatedAtDesc(caretakerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> allReviews() {
        return reviews.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ReviewResponse create(long customerId, CreateReviewRequest request) {
        var booking =
                bookings.findById(request.bookingId())
                        .filter(candidate -> candidate.getCustomer().getId().equals(customerId))
                        .filter(candidate -> candidate.getStatus() == BookingStatus.COMPLETED)
                        .orElseThrow(
                                () ->
                                        new ConflictException(
                                                "Reviews are available after your completed"
                                                    + " booking."));
        if (reviews.existsByBookingId(booking.getId())) {
            throw new ConflictException("You have already reviewed this booking.");
        }
        var customer =
                users.findById(customerId)
                        .orElseThrow(() -> new NotFoundException("Customer account not found."));
        Review review;
        try {
            review =
                    reviews.saveAndFlush(
                            new Review(
                                    booking,
                                    customer,
                                    booking.getCaretaker(),
                                    request.rating(),
                                    clean(request.comment())));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("You have already reviewed this booking.");
        }
        auditLogs.save(new AuditLog(customer, "REVIEW_SUBMITTED", "REVIEW", review.getId()));
        return toResponse(review);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getBooking().getId(),
                review.getCaretaker().getId(),
                review.getBooking().getPet().getId(),
                review.getBooking().getPet().getName(),
                review.getAuthor().getName(),
                review.getCaretaker().getName(),
                review.getCreatedAt());
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
