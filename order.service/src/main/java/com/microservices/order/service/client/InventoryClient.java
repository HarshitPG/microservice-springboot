package com.microservices.order.service.client;


import groovy.util.logging.Slf4j;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PutExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//@FeignClient(value = "inventory",url="${inventory.url}")
@Slf4j
public interface InventoryClient {
    //@RequestMapping(method = RequestMethod.GET,value = "/api/inventory")
    Logger log = LoggerFactory.getLogger(InventoryClient.class);
    
    @GetExchange("/api/inventory")
    @CircuitBreaker(name="inventory",fallbackMethod = "fallbackMethod")
    @Retry(name="inventory")
    boolean isInStock(@RequestParam String code,@RequestParam Integer quantity);

    @PutExchange("/api/inventory/reduce")
    @CircuitBreaker(name="inventory",fallbackMethod = "fallbackReduceMethod")
    @Retry(name="inventory")
    boolean reduceInventory(@RequestParam String code, @RequestParam Integer quantity);

    default boolean fallbackMethod(String code,Integer quantity,Throwable throwable){
        log.info("Cannot get inventory for code {},failure reason:{}",code,throwable.getMessage());
        return false;
    }
    
    default boolean fallbackReduceMethod(String code,Integer quantity,Throwable throwable){
        log.error("Cannot reduce inventory for code {}, quantity {}, failure reason:{}",code,quantity,throwable.getMessage());
        return false;
    }
}
