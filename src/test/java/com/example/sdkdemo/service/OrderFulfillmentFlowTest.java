package com.example.sdkdemo.service;

import com.example.sdkdemo.controller.OrderController;
import com.example.sdkdemo.dto.ApiResponse;
import com.example.sdkdemo.model.Department;
import com.example.sdkdemo.model.Order;
import com.example.sdkdemo.model.OrderItem;
import com.example.sdkdemo.model.Product;
import com.example.sdkdemo.repository.DepartmentRepository;
import com.example.sdkdemo.repository.OrderRepository;
import com.example.sdkdemo.repository.ProductRepository;
import com.example.sdkdemo.repository.ProjectRepository;
import com.example.sdkdemo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderFulfillmentFlowTest {

    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProductRepository productRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private PricingService pricingService;
    @Mock private BillingService billingService;
    @Mock private AuditService auditService;
    @Mock private NotificationService notificationService;

    private OrderController orderController;

    @BeforeEach
    void setUp() {
        InventoryService inventoryService = new InventoryService(productRepository);
        DepartmentService departmentService = new DepartmentService(
                departmentRepository, projectRepository, auditService);
        OrderService orderService = new OrderService(
                orderRepository,
                userRepository,
                inventoryService,
                pricingService,
                billingService,
                departmentService,
                auditService,
                notificationService);
        orderController = new OrderController(orderService);
    }

    @Test
    void fulfillOrder_handlesNullRegionNonTerminatingBudgetNullWarehouseAndFullReserve() {
        Product product = Product.builder()
                .id(1L)
                .sku("SKU-100")
                .name("Enterprise Widget")
                .unitPrice(new BigDecimal("100.00"))
                .stockQuantity(10)
                .reservedQuantity(10)
                .warehouseCode(null)
                .active(true)
                .build();

        Department department = Department.builder()
                .id(3L)
                .name("Engineering")
                .costCenterCode("CC-ENG")
                .annualBudget(new BigDecimal("180000.00"))
                .spentBudget(new BigDecimal("10000.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .orderNumber("ORD-TEST-1")
                .userId(1L)
                .departmentId(3L)
                .status("PENDING")
                .totalAmount(new BigDecimal("200.00"))
                .shippingRegion(null)
                .build();

        OrderItem item = OrderItem.builder()
                .id(1L)
                .order(order)
                .productId(1L)
                .sku("SKU-100")
                .productName("Enterprise Widget")
                .quantity(2)
                .unitPrice(new BigDecimal("100.00"))
                .lineTotal(new BigDecimal("200.00"))
                .build();
        order.setItems(List.of(item));

        when(orderRepository.findByOrderNumber("ORD-TEST-1")).thenReturn(Optional.of(order));
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(department));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        lenient().when(departmentRepository.save(any(Department.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        lenient().when(productRepository.save(any(Product.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        lenient().when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ApiResponse<Map<String, Object>>> response =
                orderController.fulfillOrder("ORD-TEST-1", null);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertNotNull(response.getBody().getData());
    }
}
