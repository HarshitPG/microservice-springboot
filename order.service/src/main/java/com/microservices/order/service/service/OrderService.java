package com.microservices.order.service.service;

import com.microservices.order.service.client.InventoryClient;
import com.microservices.order.service.dto.OrderRequest;
import com.microservices.order.service.event.OrderPlacedEvent;
import com.microservices.order.service.model.Order;
import com.microservices.order.service.repository.OrderRepository;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

      public void placeOrder(OrderRequest orderRequest){
          Logger log = LoggerFactory.getLogger(InventoryClient.class);

          var isProductInStock = inventoryClient.isInStock(orderRequest.skuCode(),orderRequest.quantity());
          if(isProductInStock){
              //map OrderRequest to Order object
              Order order = new Order();
              order.setOrderNumber(UUID.randomUUID().toString());
              order.setPrice(orderRequest.price());
              order.setSkuCode(orderRequest.skuCode());
              order.setQuantity(orderRequest.quantity());
              orderRepository.save(order);

              //Send the message to kafka Topic
              OrderPlacedEvent orderPlacedEvent = OrderPlacedEvent.newBuilder()
                      .setOrderNumber(order.getOrderNumber())
                      .setEmail(orderRequest.userDetails().email())
                      .setFirstName(orderRequest.userDetails().firstName())
                      .setLastName(orderRequest.userDetails().lastName())
                      .build();

              log.info("Start - Sending OrderPlacedEvent {} to Kafka topic order-placed",orderPlacedEvent);
              kafkaTemplate.send("order-placed",orderPlacedEvent);
              log.info("End - Sending OrderPlacedEvent {} to Kafka topic order-placed",orderPlacedEvent);
          }else{
              throw new RuntimeException("Product with code "+ orderRequest.skuCode()+" not in stock");
          }
    }
}
