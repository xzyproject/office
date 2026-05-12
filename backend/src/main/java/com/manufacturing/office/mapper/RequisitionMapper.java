package com.manufacturing.office.mapper;

import com.manufacturing.office.entity.Requisition;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface RequisitionMapper {
  int insert(Requisition r);

  Requisition findById(@Param("id") long id);

  Map<String, Object> detailHeader(@Param("id") long id);

  List<Map<String, Object>> listForUser(@Param("userId") long userId, @Param("role") String role,
                                        @Param("status") String status, @Param("keyword") String keyword);

  int updateToPending(@Param("id") long id);

  int updateToApproved(@Param("id") long id, @Param("approverId") long approverId,
                       @Param("approvedAt") LocalDateTime approvedAt, @Param("approveNote") String approveNote);

  int updateToRejected(@Param("id") long id, @Param("approverId") long approverId,
                       @Param("approvedAt") LocalDateTime approvedAt, @Param("approveNote") String approveNote);

  int updateToFulfilled(@Param("id") long id, @Param("fulfilledBy") long fulfilledBy,
                        @Param("fulfilledAt") LocalDateTime fulfilledAt);
}
