package com.ecommerce.om.services;

import com.ecommerce.om.common.results.SuccessDataResult;
import com.ecommerce.om.dtos.create.CreateOrderRequestDto;
import com.ecommerce.om.dtos.other.ResponseDto;
import com.ecommerce.om.dtos.update.UpdateOrderRequestDto;
import com.ecommerce.om.models.Order;
import com.ecommerce.om.repositories.OrderRepository;
import com.ecommerce.om.utils.mappers.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest
class OrderServiceTest {
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;

    private Order order;

    @BeforeEach
    void createOrder() {
        orderRepository.deleteAll();
        CreateOrderRequestDto request = new CreateOrderRequestDto();
        request.setProductIds(Arrays.asList("1", "2"));
        request.setOrderTotalPrice(25.5);
        assertTrue(orderService.createOrder(request).isSuccess());
        order = orderRepository.findAll().get(0);
    }

    @Test
    void storesProductIdsInOneFormatOnCreateAndUpdate() {
        assertEquals("1,2", order.getProductIds());
        assertTrue(update(order.getId()).isSuccess());
        assertEquals("3,4", orderRepository.findAll().get(0).getProductIds());
    }

    @Test
    void requestsEachProductOfAnUpdatedOrder() {
        update(order.getId());
        assertProductsRequested("3", "4");
    }

    @Test
    void readsOrdersSavedInTheOlderBracketedFormat() {
        order.setProductIds("[5, 6]");
        orderRepository.save(order);
        assertProductsRequested("5", "6");
    }

    @Test
    void updatingAnUnknownOrderReportsAnError() {
        assertFalse(update(-1).isSuccess());
    }

    @Test
    void softDeletedOrderIsKeptButNoLongerServed() {
        orderService.softDeleteOrderById(String.valueOf(order.getId()));
        assertEquals('0', orderRepository.findAll().get(0).getStatus());
        assertFalse(orderService.getOrderById(String.valueOf(order.getId())).isSuccess());
    }

    private com.ecommerce.om.common.results.Result update(long id) {
        UpdateOrderRequestDto request = new UpdateOrderRequestDto();
        request.setProductIds(Arrays.asList("3", "4"));
        return orderService.updateOrder(String.valueOf(id), request);
    }

    private void assertProductsRequested(String... ids) {
        RestTemplate client = (RestTemplate) ReflectionTestUtils.getField(OrderMapper.class, "restTemplate");
        MockRestServiceServer pim = MockRestServiceServer.bindTo(client).build();
        for (String id : ids) {
            pim.expect(requestTo("http://localhost:8081/product/" + id))
                    .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        }
        ResponseDto response = (ResponseDto) ((SuccessDataResult<?>)
                orderService.getOrder(order.getId(), new ResponseDto())).getMessage();
        pim.verify();
        assertEquals(ids.length, response.getProductDto().size());
    }
}
