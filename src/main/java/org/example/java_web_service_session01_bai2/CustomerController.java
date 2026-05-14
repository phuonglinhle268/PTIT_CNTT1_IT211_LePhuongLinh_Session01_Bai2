package org.example.java_web_service_session01_bai2;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Customer {
        private Long id;
        private String name;
        private String email;

        public Customer() {
        }

        public Customer(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // POST - Tạo mới khách hàng
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {

        customer.setId(nextId.getAndIncrement());

        customers.add(customer);

        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    // PUT - Cập nhật khách hàng đã tồn tại
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable Long id,
            @RequestBody Customer customerDetails) {

        Optional<Customer> existingCustomer = customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (existingCustomer.isPresent()) {

            Customer customer = existingCustomer.get();

            customer.setName(customerDetails.getName());
            customer.setEmail(customerDetails.getEmail());

            return new ResponseEntity<>(customer, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {

        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}

//PHÂN TÍCH
//1. So sánh
// HTTP PUT
// Mục đích: cập nhập
// URL: chứa ID của tài nguyên
// Gửi nhiều lần kết quả vẫn như 1
// Idempotent: có

// HTTP POST
// Mục đích: tạo mới tài nguyên
// URL: thường không chứa ID
// Gửi nhiều lần có thể tạo nhiều dữ liệu mới
// Idempotent: không

//2. Khái niệm Idempotent
//Một HTTP method được gọi là idempotent khi:
//Gửi cùng một request nhiều lần sẽ tạo ra cùng một kết quả cuối cùng.

//POST không idempotent
//Bấm bao nhiêu lần có thể tạo thêm bấy nhiêu tài nguyên mới
//Vì POST dùng để tạo mới
//=> Dễ gây trùng dữ liệu.

//PUT là idempotent
//Ví dụ khi cập nhập dựa trên ID
//Gửi 1 lần hay 10 lần ID vẫn chỉ thuộc về 1 đối tượng
//Dữ liệu cuối cùng giống nhau
//=> Không tạo bản ghi mới.

//3. Vì sao code hiện tại dễ gây trùng dữ liệu?
//Hiện tại:
//@PostMapping
//public ResponseEntity<Customer> createOrUpdateCustomer(...)

//API dùng POST cho cả: tạo mới và cập nhật

//Đoạn:
//        else {
//        customers.add(customer);
//    return new ResponseEntity<>(customer, HttpStatus.CREATED);
//        }

//Khi client gửi:
//        {
//        "id": 5,
//        "name": "A",
//        "email": "a@gmail.com"
//        }
//
//nhưng hệ thống không tìm thấy ID = 5:
// existingCustomer.isPresent() == false
//
//thì chương trình lại tạo mới customer

//=> Dữ liệu trùng lặp
//Có thể tồn tại nhiều customer cùng email
//Người dùng bấm update nhiều lần dễ tạo dữ liệu rác
//Vi phạm nguyên tắc RESTful API