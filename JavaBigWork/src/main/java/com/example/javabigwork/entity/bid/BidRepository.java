package com.example.javabigwork.entity.bid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BidRepository extends JpaRepository<Bid, Integer> {


    @Query("select b from Bid b where b.bidName like %:bidName% and b.client.name like %:clientName% and b.state like %:state%")
    Page<Bid> findBidPage(@Param("bidName") String bidName,
                          @Param("clientName") String clientName,
                          @Param("state") String state,
                          Pageable pageable);
}