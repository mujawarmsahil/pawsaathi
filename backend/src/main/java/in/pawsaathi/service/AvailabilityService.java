package in.pawsaathi.service;

import in.pawsaathi.model.AvailabilitySlotRequest;
import in.pawsaathi.model.AvailabilitySlotResponse;

import java.time.LocalDate;
import java.util.List;

public interface AvailabilityService {
    List<AvailabilitySlotResponse> listRecurring(long caretakerId);

    int replaceRecurring(long caretakerId, List<AvailabilitySlotRequest> slots);

    List<LocalDate> listBlockedDates(long caretakerId);

    void blockDate(long caretakerId, LocalDate date);

    void unblockDate(long caretakerId, LocalDate date);
}
