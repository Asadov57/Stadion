package az.school.stadium.service;

import az.school.stadium.dto.request.BlockStudentRequest;
import az.school.stadium.dto.response.BlockedStudentResponse;

import java.util.List;

public interface BlocklistService {

    BlockedStudentResponse blockStudent(BlockStudentRequest request);

    void unblockStudent(Long id);

    List<BlockedStudentResponse> getAllBlockedStudents();
}
