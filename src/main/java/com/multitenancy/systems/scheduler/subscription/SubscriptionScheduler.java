package com.multitenancy.systems.scheduler.subscription;

import com.multitenancy.systems.services.subscription.SubscriptionServices;
import com.multitenancy.systems.util.format.DefaultResponseFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@EnableScheduling
@Component
public class SubscriptionScheduler {

    private final SubscriptionServices subscriptionServices;
    private static final Logger log = LoggerFactory.getLogger(SubscriptionScheduler.class);

    public SubscriptionScheduler (SubscriptionServices subscriptionServices) {
        this.subscriptionServices = subscriptionServices;
    }

    @Scheduled(cron = "0 * * * * *")
    public void updateExpiredSubscription() {
        DefaultResponseFormat defaultResponseFormat = new DefaultResponseFormat();
        try {
            long startTime = System.currentTimeMillis();
            subscriptionServices.updateExpiredDate();
            defaultResponseFormat.setSuccess(true);
            log.info(String.format("isSuccess= %b - Success trigger updateExpiredSubscription Scheduler : %d", defaultResponseFormat.getSuccess(), System.currentTimeMillis() - startTime));
        } catch (Exception e) {
            defaultResponseFormat.setSuccess(false);
            log.error(String.format("isSuccess= %b - Error trigger updateExpiredSubscription Scheduler: %s", defaultResponseFormat.getSuccess(), e.toString()));
        }
    }
}
