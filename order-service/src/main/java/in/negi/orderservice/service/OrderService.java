package in.negi.orderservice.service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import in.negi.orderservice.config.WebClientConfig;
import in.negi.orderservice.models.Order;
import in.negi.orderservice.models.OrderLineItems;
import in.negi.orderservice.models.dto.OrderLineItemsDto;
import in.negi.orderservice.models.dto.OrderRequest;
import in.negi.orderservice.models.dto.externaldto.InventoryResponse;
import in.negi.orderservice.repository.OrderRepository;


@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final WebClient webClient;

    public OrderService(OrderRepository orderRepository,WebClient webClient){
        this.orderRepository=orderRepository;
        this.webClient=webClient;
    }

    public Order placeOrder(OrderRequest orderRequest){

        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItems()
                    .stream()
                    .map(this::mapToDto).toList();
        order.setOrderLineItem(orderLineItems);

        //get skuCode from orderLineItems
        List<String> skuCodes = order.getOrderLineItem()
                                .stream()
                                .map(OrderLineItems::getSkuCode)
                                .toList();

        // call inventory service and place order if order item in stocks
        InventoryResponse[] inventoryResponses = webClient.get()
                .uri("http://localhost:8085/api/inventory/",
                    uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build()
                )
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block();
            
        boolean allProductInStock = inventoryResponses != null
                && inventoryResponses.length > 0
                && Arrays.stream(inventoryResponses)
                        .allMatch(InventoryResponse::getIsInStock);

        if (allProductInStock)
        return orderRepository.save(order);
        else{
            throw new IllegalArgumentException("Product is not in stock, try sometime later...");
        }
    }

    private OrderLineItems mapToDto(OrderLineItemsDto orderLineItemsDto){
        OrderLineItems orderLineItems = new OrderLineItems();
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());

        return orderLineItems;
    }

}
