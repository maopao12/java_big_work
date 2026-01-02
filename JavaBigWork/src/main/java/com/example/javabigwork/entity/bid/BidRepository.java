package com.example.javabigwork.entity.bid;

import com.example.javabigwork.entity.givePrice.GivePrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface BidRepository extends JpaRepository<Bid, Integer> {
    @Query("select b from Bid b where " +
            "(:bidNameKey is null or :bidNameKey = '' or b.bidName like %:bidNameKey%) and " +
            "(:clientNameKey is null or :clientNameKey = '' or b.client.name like %:clientNameKey%) and " +
            "(:stateKey is null or :stateKey = '' or b.state like %:stateKey%)")
    public Page findBidPage(String bidNameKey,String clientNameKey,String stateKey, Pageable pageable);

}
