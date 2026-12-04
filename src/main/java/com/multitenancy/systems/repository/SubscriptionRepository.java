package com.multitenancy.systems.repository;

import com.multitenancy.systems.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String>, JpaSpecificationExecutor<Subscription> {
    @Query(
            value = """
                UPDATE public.subscription
                SET
                    status = 'EXPIRED',
                    updated_date = current_timestamp
                WHERE
                    next_payment < current_timestamp
                    AND status <> 'EXPIRED'
            """
            , nativeQuery = true
    )
    @Modifying
    @Transactional
    void updateExpired();
}
