package in.negi.orderservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.negi.orderservice.models.Order;
import in.negi.orderservice.models.dto.OrderRequest;
import in.negi.orderservice.service.OrderService;

@RestController
@RequestMapping("/api/order/")
public class OrderController {
    
    private final OrderService orderService;
    public OrderController(OrderService orderService){
        this.orderService=orderService;
    }

    @PostMapping("placeOrder")
    public ResponseEntity<Order> placeOrder(@RequestBody OrderRequest request){
        return ResponseEntity.ok(orderService.placeOrder(request));
    }
}
