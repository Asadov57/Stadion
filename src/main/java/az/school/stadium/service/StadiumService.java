package az.school.stadium.service;

import az.school.stadium.dto.request.StadiumStatusUpdateRequest;
import az.school.stadium.dto.response.StadiumSummaryResponse;

public interface StadiumService {

    StadiumSummaryResponse getStadiumSummary();

    StadiumSummaryResponse updateStadiumStatus(StadiumStatusUpdateRequest request);
}
